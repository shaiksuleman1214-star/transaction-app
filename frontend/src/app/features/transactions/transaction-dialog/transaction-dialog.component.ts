import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatNativeDateModule } from '@angular/material/core';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { Transaction, TransactionRequest, TransactionStatus, TransactionType } from '../../../core/models/transaction.model';

export interface TransactionDialogData {
  transaction?: Transaction;
}

@Component({
  selector: 'app-transaction-dialog',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatDatepickerModule,
    MatNativeDateModule,
    MatSelectModule,
    MatButtonModule
  ],
  templateUrl: './transaction-dialog.component.html'
})
export class TransactionDialogComponent {
  private readonly fb = inject(FormBuilder);
  private readonly dialogRef = inject(MatDialogRef<TransactionDialogComponent>);
  readonly data = inject<TransactionDialogData>(MAT_DIALOG_DATA);

  readonly isEdit = !!this.data.transaction;
  readonly statuses: TransactionStatus[] = ['PENDING', 'SUCCESS', 'FAILED', 'REVERSED'];
  readonly transactionTypes: TransactionType[] = ['DEBIT', 'CREDIT', 'REFUND', 'TRANSFER'];

  form = this.fb.nonNullable.group({
    transactionId: [
      { value: this.data.transaction?.transactionId ?? '', disabled: this.isEdit },
      [Validators.required, Validators.maxLength(50)]
    ],
    transactionDate: [this.parseDate(this.data.transaction?.timestamp) ?? new Date(), Validators.required],
    transactionTime: [this.parseTime(this.data.transaction?.timestamp), Validators.required],
    accountId: [this.data.transaction?.accountId ?? '', [Validators.required, Validators.maxLength(50)]],
    status: [this.data.transaction?.status ?? ('PENDING' as TransactionStatus), Validators.required],
    transactionType: [this.data.transaction?.transactionType ?? ('DEBIT' as TransactionType), Validators.required],
    amount: [this.data.transaction?.amount ?? 0, [Validators.required, Validators.min(0.01)]],
    currencyCode: [this.data.transaction?.currencyCode ?? '', [Validators.required, Validators.pattern(/^[A-Z]{3}$/)]],
    merchantName: [this.data.transaction?.merchantName ?? '', [Validators.required, Validators.maxLength(150)]],
    comment: ['', [Validators.maxLength(500)]]
  });

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const value = this.form.getRawValue();
    const request: TransactionRequest = {
      transactionId: value.transactionId,
      timestamp: this.combineDateAndTime(value.transactionDate, value.transactionTime),
      accountId: value.accountId,
      status: value.status,
      transactionType: value.transactionType,
      amount: Number(value.amount),
      currencyCode: value.currencyCode.toUpperCase(),
      merchantName: value.merchantName,
      comment: value.comment.trim() || undefined
    };

    this.dialogRef.close(request);
  }

  cancel(): void {
    this.dialogRef.close();
  }

  private parseDate(timestamp?: string): Date | null {
    return timestamp ? new Date(timestamp) : null;
  }

  private parseTime(timestamp?: string): string {
    if (!timestamp) {
      const now = new Date();
      return `${`${now.getHours()}`.padStart(2, '0')}:${`${now.getMinutes()}`.padStart(2, '0')}`;
    }

    const date = new Date(timestamp);
    return `${`${date.getHours()}`.padStart(2, '0')}:${`${date.getMinutes()}`.padStart(2, '0')}`;
  }

  private combineDateAndTime(date: Date, time: string): string {
    const [hours, minutes] = time.split(':').map(Number);
    const merged = new Date(date);
    merged.setHours(hours, minutes, 0, 0);
    return `${merged.getFullYear()}-${`${merged.getMonth() + 1}`.padStart(2, '0')}-${`${merged.getDate()}`.padStart(2, '0')}T${`${merged.getHours()}`.padStart(2, '0')}:${`${merged.getMinutes()}`.padStart(2, '0')}:00`;
  }
}
