import { Component, OnInit, ViewChild, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { debounceTime, distinctUntilChanged, Subject } from 'rxjs';
import { MatTableModule } from '@angular/material/table';
import { MatPaginator, MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatSort, MatSortModule, Sort } from '@angular/material/sort';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSelectModule } from '@angular/material/select';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatNativeDateModule } from '@angular/material/core';
import { AuthService } from '../../core/services/auth.service';
import { Transaction, TransactionFilters, TransactionStatus, TransactionType } from '../../core/models/transaction.model';
import { TransactionService } from '../../core/services/transaction.service';
import { TransactionDialogComponent } from './transaction-dialog/transaction-dialog.component';
import { CommentsDialogComponent } from './comments-dialog/comments-dialog.component';

@Component({
  selector: 'app-transactions',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatTableModule,
    MatPaginatorModule,
    MatSortModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule,
    MatDialogModule,
    MatSnackBarModule,
    MatProgressSpinnerModule,
    MatSelectModule,
    MatDatepickerModule,
    MatNativeDateModule
  ],
  templateUrl: './transactions.component.html',
  styleUrl: './transactions.component.scss'
})
export class TransactionsComponent implements OnInit {
  readonly authService = inject(AuthService);
  private readonly fb = inject(FormBuilder);
  private readonly transactionService = inject(TransactionService);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);

  readonly statuses: TransactionStatus[] = ['PENDING', 'SUCCESS', 'FAILED', 'REVERSED'];
  readonly transactionTypes: TransactionType[] = ['DEBIT', 'CREDIT', 'REFUND', 'TRANSFER'];
  displayedColumns = ['transactionId', 'timestamp', 'accountId', 'status', 'transactionType', 'amount', 'currencyCode', 'merchantName', 'comments', 'actions'];
  transactions: Transaction[] = [];
  totalElements = 0;
  pageSize = 10;
  pageIndex = 0;
  sortField = 'timestamp';
  sortDirection: 'asc' | 'desc' = 'desc';
  searchTerm = '';
  loading = false;

  filtersForm = this.fb.group({
    status: ['' as TransactionStatus | ''],
    transactionType: ['' as TransactionType | ''],
    fromDate: [null as Date | null],
    toDate: [null as Date | null]
  });

  private searchSubject = new Subject<string>();

  @ViewChild(MatPaginator) paginator!: MatPaginator;
  @ViewChild(MatSort) sort!: MatSort;

  ngOnInit(): void {
    this.loadTransactions();
    this.searchSubject.pipe(debounceTime(300), distinctUntilChanged()).subscribe((term) => {
      this.searchTerm = term;
      this.pageIndex = 0;
      this.loadTransactions();
    });
  }

  onSearch(event: Event): void {
    const value = (event.target as HTMLInputElement).value;
    this.searchSubject.next(value);
  }

  clearSearch(input: HTMLInputElement): void {
    input.value = '';
    this.searchSubject.next('');
  }

  applyFilters(): void {
    const fromDate = this.filtersForm.value.fromDate;
    const toDate = this.filtersForm.value.toDate;

    if (fromDate && toDate && fromDate > toDate) {
      this.showError('From date must be less than or equal to to date');
      return;
    }

    this.pageIndex = 0;
    this.loadTransactions();
  }

  resetFilters(): void {
    this.filtersForm.reset({
      status: '',
      transactionType: '',
      fromDate: null,
      toDate: null
    });
    this.pageIndex = 0;
    this.loadTransactions();
  }

  onPageChange(event: PageEvent): void {
    this.pageIndex = event.pageIndex;
    this.pageSize = event.pageSize;
    this.loadTransactions();
  }

  onSortChange(sort: Sort): void {
    this.sortField = sort.active;
    this.sortDirection = (sort.direction || 'desc') as 'asc' | 'desc';
    this.loadTransactions();
  }

  openCreateDialog(): void {
    const ref = this.dialog.open(TransactionDialogComponent, {
      width: '520px',
      data: {}
    });

    ref.afterClosed().subscribe((result) => {
      if (result) {
        this.transactionService.createTransaction(result).subscribe({
          next: () => {
            this.snackBar.open('Transaction created successfully', 'Close', { duration: 3000 });
            this.loadTransactions();
          },
          error: (err) => this.showError(err.error?.message ?? 'Failed to create transaction')
        });
      }
    });
  }

  openEditDialog(transaction: Transaction): void {
    const ref = this.dialog.open(TransactionDialogComponent, {
      width: '640px',
      data: { transaction }
    });

    ref.afterClosed().subscribe((result) => {
      if (result) {
        this.transactionService.updateTransaction(transaction.transactionId, result).subscribe({
          next: () => {
            this.snackBar.open('Transaction updated successfully', 'Close', { duration: 3000 });
            this.loadTransactions();
          },
          error: (err) => this.showError(err.error?.message ?? 'Failed to update transaction')
        });
      }
    });
  }

  openCommentsDialog(transaction: Transaction): void {
    const ref = this.dialog.open(CommentsDialogComponent, {
      width: '480px',
      data: { transaction }
    });

    ref.afterClosed().subscribe((comment) => {
      if (comment !== undefined && comment !== null) {
        this.transactionService.updateComments(transaction.transactionId, comment).subscribe({
          next: () => {
            this.snackBar.open('Comment added successfully', 'Close', { duration: 3000 });
            this.loadTransactions();
          },
          error: (err) => this.showError(err.error?.message ?? 'Failed to add comment')
        });
      }
    });
  }

  deleteTransaction(transaction: Transaction): void {
    if (!confirm(`Delete transaction ${transaction.transactionId}?`)) {
      return;
    }

    this.transactionService.deleteTransaction(transaction.transactionId).subscribe({
      next: () => {
        this.snackBar.open('Transaction deleted successfully', 'Close', { duration: 3000 });
        this.loadTransactions();
      },
      error: () => this.showError('Failed to delete transaction')
    });
  }

  private loadTransactions(): void {
    this.loading = true;
    const sort = `${this.sortField},${this.sortDirection}`;
    this.transactionService.getTransactions(this.pageIndex, this.pageSize, sort, this.searchTerm, this.buildFilters()).subscribe({
      next: (page) => {
        this.transactions = page.content;
        this.totalElements = page.totalElements;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.showError('Failed to load transactions');
      }
    });
  }

  formatComments(comments?: string[]): string {
    return comments?.length ? comments.join(' | ') : '-';
  }

  private buildFilters(): TransactionFilters {
    const value = this.filtersForm.getRawValue();
    return {
      status: value.status || undefined,
      transactionType: value.transactionType || undefined,
      fromDate: value.fromDate ? this.formatDate(value.fromDate) : undefined,
      toDate: value.toDate ? this.formatDate(value.toDate) : undefined
    };
  }

  private formatDate(date: Date): string {
    const year = date.getFullYear();
    const month = `${date.getMonth() + 1}`.padStart(2, '0');
    const day = `${date.getDate()}`.padStart(2, '0');
    return `${year}-${month}-${day}`;
  }

  private showError(message: string): void {
    this.snackBar.open(message, 'Close', { duration: 4000 });
  }

  isAdmin(): boolean {
    return this.authService.currentUser()?.role === 'ADMIN';
  }
}
