import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { TransactionService } from './transaction.service';
import { TransactionRequest } from '../models/transaction.model';

describe('TransactionService', () => {
  let service: TransactionService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [TransactionService]
    });
    service = TestBed.inject(TransactionService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('gets transactions with filters', () => {
    service.getTransactions(0, 10, 'timestamp,desc', 'Amazon', {
      status: 'SUCCESS',
      transactionType: 'DEBIT',
      fromDate: '2026-04-01',
      toDate: '2026-04-30'
    }).subscribe();

    const req = httpMock.expectOne((request) => request.url === 'http://localhost:8080/api/transactions');
    expect(req.request.params.get('search')).toBe('Amazon');
    expect(req.request.params.get('status')).toBe('SUCCESS');
    expect(req.request.params.get('transactionType')).toBe('DEBIT');
    expect(req.request.params.get('fromDate')).toBe('2026-04-01');
    expect(req.request.params.get('toDate')).toBe('2026-04-30');
    req.flush({ content: [], totalElements: 0, totalPages: 0, size: 10, number: 0 });
  });

  it('creates, updates, comments, and deletes transactions', () => {
    const request: TransactionRequest = {
      transactionId: 'TXN-1',
      timestamp: '2026-04-01T10:00:00',
      accountId: 'ACC-1',
      status: 'SUCCESS',
      transactionType: 'DEBIT',
      amount: 10,
      currencyCode: 'USD',
      merchantName: 'Store',
      comment: 'note'
    };

    service.createTransaction(request).subscribe();
    httpMock.expectOne('http://localhost:8080/api/transactions').flush({ ...request, comments: ['note'] });

    service.updateTransaction('TXN-1', request).subscribe();
    httpMock.expectOne('http://localhost:8080/api/transactions/TXN-1').flush({ ...request, comments: ['note'] });

    service.updateComments('TXN-1', 'extra').subscribe();
    const commentReq = httpMock.expectOne('http://localhost:8080/api/transactions/TXN-1/comments');
    expect(commentReq.request.method).toBe('PATCH');
    expect(commentReq.request.body).toEqual({ comment: 'extra' });
    commentReq.flush({ ...request, comments: ['note', 'extra'] });

    service.deleteTransaction('TXN-1').subscribe();
    const deleteReq = httpMock.expectOne('http://localhost:8080/api/transactions/TXN-1');
    expect(deleteReq.request.method).toBe('DELETE');
    deleteReq.flush(null);
  });

  it('gets a single transaction', () => {
    service.getTransaction('TXN-1').subscribe((txn) => {
      expect(txn.transactionId).toBe('TXN-1');
    });

    httpMock.expectOne('http://localhost:8080/api/transactions/TXN-1').flush({
      transactionId: 'TXN-1',
      timestamp: '2026-04-01T10:00:00',
      accountId: 'ACC-1',
      status: 'SUCCESS',
      transactionType: 'DEBIT',
      amount: 10,
      currencyCode: 'USD',
      merchantName: 'Store',
      comments: []
    });
  });
});
