import { TestBed } from '@angular/core/testing';
import { MatDialogRef, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { TransactionDialogComponent } from './transaction-dialog.component';

describe('TransactionDialogComponent', () => {
  let dialogRef: { close: jest.Mock };

  beforeEach(async () => {
    dialogRef = { close: jest.fn() };

    await TestBed.configureTestingModule({
      imports: [TransactionDialogComponent, NoopAnimationsModule],
      providers: [
        { provide: MatDialogRef, useValue: dialogRef },
        { provide: MAT_DIALOG_DATA, useValue: {} }
      ]
    }).compileComponents();
  });

  it('creates in add mode by default', () => {
    const fixture = TestBed.createComponent(TransactionDialogComponent);
    expect(fixture.componentInstance.isEdit).toBe(false);
  });

  it('disables transaction ID in edit mode while preserving its value', () => {
    const data = TestBed.inject(MAT_DIALOG_DATA) as { transaction?: { transactionId: string } };
    data.transaction = { transactionId: 'TXN-EDIT' };

    const fixture = TestBed.createComponent(TransactionDialogComponent);

    expect(fixture.componentInstance.form.controls.transactionId.disabled).toBe(true);
    expect(fixture.componentInstance.form.getRawValue().transactionId).toBe('TXN-EDIT');
  });

  it('does not save invalid form', () => {
    const fixture = TestBed.createComponent(TransactionDialogComponent);
    fixture.detectChanges();

    fixture.componentInstance.save();

    expect(dialogRef.close).not.toHaveBeenCalled();
  });

  it('closes with request payload when valid', () => {
    const fixture = TestBed.createComponent(TransactionDialogComponent);
    fixture.detectChanges();

    fixture.componentInstance.form.patchValue({
      transactionId: 'TXN-9',
      accountId: 'ACC-9',
      status: 'PENDING',
      transactionType: 'CREDIT',
      amount: 25.5,
      currencyCode: 'USD',
      merchantName: 'Shop',
      comment: '  hello  ',
      transactionDate: new Date(2026, 3, 1),
      transactionTime: '10:15'
    });

    fixture.componentInstance.save();

    expect(dialogRef.close).toHaveBeenCalledWith(
      expect.objectContaining({
        transactionId: 'TXN-9',
        accountId: 'ACC-9',
        currencyCode: 'USD',
        comment: 'hello',
        timestamp: '2026-04-01T10:15:00'
      })
    );
  });

  it('cancels dialog', () => {
    const fixture = TestBed.createComponent(TransactionDialogComponent);
    fixture.componentInstance.cancel();
    expect(dialogRef.close).toHaveBeenCalledWith();
  });
});
