import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { Transaction } from '../../../core/models/transaction.model';

export interface CommentsDialogData {
  transaction: Transaction;
}

@Component({
  selector: 'app-comments-dialog',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule
  ],
  templateUrl: './comments-dialog.component.html'
})
export class CommentsDialogComponent {
  private readonly fb = inject(FormBuilder);
  private readonly dialogRef = inject(MatDialogRef<CommentsDialogComponent>);
  readonly data = inject<CommentsDialogData>(MAT_DIALOG_DATA);

  form = this.fb.nonNullable.group({
    comment: ['', [Validators.required, Validators.maxLength(500)]]
  });

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.dialogRef.close(this.form.getRawValue().comment.trim());
  }

  cancel(): void {
    this.dialogRef.close();
  }
}
