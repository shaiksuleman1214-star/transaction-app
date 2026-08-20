import { TestBed } from '@angular/core/testing';
import { signal } from '@angular/core';
import { of } from 'rxjs';
import { MatDialog } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { TransactionsComponent } from './transactions.component';
import { AuthService } from '../../core/services/auth.service';
import { TransactionService } from '../../core/services/transaction.service';

describe('TransactionsComponent', () => {
  let transactionService: {
    getTransactions: jest.Mock;
    createTransaction: jest.Mock;
    updateTransaction: jest.Mock;
    updateComments: jest.Mock;
    deleteTransaction: jest.Mock;
  };

  beforeEach(async () => {
    transactionService = {
      getTransactions: jest.fn().mockReturnValue(
        of({
          content: [
            {
              transactionId: 'TXN-1',
              timestamp: '2026-04-01T10:00:00',
              accountId: 'ACC-1',
              status: 'SUCCESS',
              transactionType: 'DEBIT',
              amount: 10,
              currencyCode: 'USD',
              merchantName: 'Store',
              comments: ['a', 'b']
            }
          ],
          totalElements: 1,
          totalPages: 1,
          size: 10,
          number: 0
        })
      ),
      createTransaction: jest.fn(),
      updateTransaction: jest.fn(),
      updateComments: jest.fn(),
      deleteTransaction: jest.fn()
    };

    await TestBed.configureTestingModule({
      imports: [TransactionsComponent, NoopAnimationsModule],
      providers: [
        {
          provide: AuthService,
          useValue: {
            currentUser: signal({ username: 'admin', role: 'ADMIN' })
          }
        },
        { provide: TransactionService, useValue: transactionService },
        { provide: MatDialog, useValue: { open: jest.fn() } },
        { provide: MatSnackBar, useValue: { open: jest.fn() } }
      ]
    }).compileComponents();
  });

  it('loads transactions on init', () => {
    const fixture = TestBed.createComponent(TransactionsComponent);
    fixture.detectChanges();

    expect(transactionService.getTransactions).toHaveBeenCalled();
    expect(fixture.componentInstance.transactions).toHaveLength(1);
    expect(fixture.componentInstance.isAdmin()).toBe(true);
  });

  it('formats comments for display', () => {
    const fixture = TestBed.createComponent(TransactionsComponent);
    expect(fixture.componentInstance.formatComments(['one', 'two'])).toBe('one | two');
    expect(fixture.componentInstance.formatComments([])).toBe('-');
  });

  it('applies filters and reloads', () => {
    const fixture = TestBed.createComponent(TransactionsComponent);
    fixture.detectChanges();
    transactionService.getTransactions.mockClear();

    fixture.componentInstance.filtersForm.setValue({
      status: 'SUCCESS',
      transactionType: 'DEBIT',
      fromDate: new Date(2026, 3, 1),
      toDate: new Date(2026, 3, 30)
    });
    fixture.componentInstance.applyFilters();

    expect(transactionService.getTransactions).toHaveBeenCalled();
    expect(fixture.componentInstance.pageIndex).toBe(0);
  });
});
