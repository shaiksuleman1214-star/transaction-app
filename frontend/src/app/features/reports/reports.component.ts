import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { MatTableModule } from '@angular/material/table';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatNativeDateModule } from '@angular/material/core';
import { MatCardModule } from '@angular/material/card';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { ReportSummary, Transaction, TransactionStatus } from '../../core/models/transaction.model';
import { ReportFilters, ReportService } from '../../core/services/report.service';

@Component({
  selector: 'app-reports',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatTableModule,
    MatPaginatorModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatIconModule,
    MatDatepickerModule,
    MatNativeDateModule,
    MatCardModule,
    MatSnackBarModule,
    MatProgressSpinnerModule
  ],
  templateUrl: './reports.component.html',
  styleUrl: './reports.component.scss'
})
export class ReportsComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly reportService = inject(ReportService);
  private readonly snackBar = inject(MatSnackBar);

  readonly statuses: TransactionStatus[] = ['PENDING', 'SUCCESS', 'FAILED', 'REVERSED'];
  displayedColumns = ['transactionId', 'timestamp', 'accountId', 'status', 'transactionType', 'amount', 'currencyCode', 'merchantName', 'comments'];
  transactions: Transaction[] = [];
  summary: ReportSummary | null = null;
  totalElements = 0;
  pageSize = 10;
  pageIndex = 0;
  loading = false;

  form = this.fb.group({
    fromDate: [this.startOfMonth()],
    toDate: [new Date()],
    status: ['']
  });

  ngOnInit(): void {
    this.loadReport();
  }

  applyFilters(): void {
    const from = this.form.value.fromDate;
    const to = this.form.value.toDate;
    if (from && to && from > to) {
      this.snackBar.open('From date must be less than or equal to to date', 'Close', { duration: 4000 });
      return;
    }
    this.pageIndex = 0;
    this.loadReport();
  }

  onPageChange(event: PageEvent): void {
    this.pageIndex = event.pageIndex;
    this.pageSize = event.pageSize;
    this.loadReport();
  }

  exportExcel(): void {
    this.reportService.exportExcel(this.buildFilters()).subscribe({
      next: (blob) => this.downloadFile(blob, 'transaction-report.xlsx'),
      error: () => this.showError('Failed to export Excel')
    });
  }

  exportPdf(): void {
    this.reportService.exportPdf(this.buildFilters()).subscribe({
      next: (blob) => this.downloadFile(blob, 'transaction-report.pdf'),
      error: () => this.showError('Failed to export PDF')
    });
  }

  statusEntries(): [string, number][] {
    if (!this.summary?.recordsByStatus) {
      return [];
    }
    return Object.entries(this.summary.recordsByStatus);
  }

  currencyEntries(): [string, number][] {
    if (!this.summary?.recordsByCurrencyCode) {
      return [];
    }
    return Object.entries(this.summary.recordsByCurrencyCode);
  }

  formatComments(comments?: string[]): string {
    return comments?.length ? comments.join(' | ') : '-';
  }

  private loadReport(): void {
    this.loading = true;
    const filters = this.buildFilters();

    this.reportService.getSummary(filters).subscribe({
      next: (summary) => (this.summary = summary),
      error: () => this.showError('Failed to load summary')
    });

    this.reportService.getReport(filters, this.pageIndex, this.pageSize).subscribe({
      next: (page) => {
        this.transactions = page.content;
        this.totalElements = page.totalElements;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.showError('Failed to load report');
      }
    });
  }

  private buildFilters(): ReportFilters {
    const value = this.form.getRawValue();
    return {
      fromDate: value.fromDate ? this.formatDate(value.fromDate) : undefined,
      toDate: value.toDate ? this.formatDate(value.toDate) : undefined,
      status: value.status || undefined
    };
  }

  private formatDate(date: Date): string {
    const year = date.getFullYear();
    const month = `${date.getMonth() + 1}`.padStart(2, '0');
    const day = `${date.getDate()}`.padStart(2, '0');
    return `${year}-${month}-${day}`;
  }

  private startOfMonth(): Date {
    const now = new Date();
    return new Date(now.getFullYear(), now.getMonth(), 1);
  }

  private downloadFile(blob: Blob, filename: string): void {
    const url = window.URL.createObjectURL(blob);
    const anchor = document.createElement('a');
    anchor.href = url;
    anchor.download = filename;
    anchor.click();
    window.URL.revokeObjectURL(url);
  }

  private showError(message: string): void {
    this.snackBar.open(message, 'Close', { duration: 4000 });
  }
}
