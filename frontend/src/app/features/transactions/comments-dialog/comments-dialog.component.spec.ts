import { TestBed } from '@angular/core/testing';
import { MatDialogRef, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { CommentsDialogComponent } from './comments-dialog.component';

describe('CommentsDialogComponent', () => {
  let dialogRef: { close: jest.Mock };

  beforeEach(async () => {
    dialogRef = { close: jest.fn() };

    await TestBed.configureTestingModule({
      imports: [CommentsDialogComponent, NoopAnimationsModule],
      providers: [
        { provide: MatDialogRef, useValue: dialogRef },
        {
          provide: MAT_DIALOG_DATA,
          useValue: {
            transaction: {
              transactionId: 'TXN-1',
              timestamp: '2026-04-01T10:00:00',
              accountId: 'ACC-1',
              status: 'SUCCESS',
              transactionType: 'DEBIT',
              amount: 10,
              currencyCode: 'USD',
              merchantName: 'Store',
              comments: ['existing']
            }
          }
        }
      ]
    }).compileComponents();
  });

  it('does not close when comment is empty', () => {
    const fixture = TestBed.createComponent(CommentsDialogComponent);
    fixture.detectChanges();

    fixture.componentInstance.save();

    expect(dialogRef.close).not.toHaveBeenCalled();
  });

  it('closes with trimmed comment on save', () => {
    const fixture = TestBed.createComponent(CommentsDialogComponent);
    fixture.detectChanges();
    fixture.componentInstance.form.setValue({ comment: '  new note  ' });

    fixture.componentInstance.save();

    expect(dialogRef.close).toHaveBeenCalledWith('new note');
  });

  it('closes without value on cancel', () => {
    const fixture = TestBed.createComponent(CommentsDialogComponent);
    fixture.componentInstance.cancel();
    expect(dialogRef.close).toHaveBeenCalledWith();
  });
});
