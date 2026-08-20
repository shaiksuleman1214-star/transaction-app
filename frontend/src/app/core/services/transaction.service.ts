import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { PageResponse, Transaction, TransactionFilters, TransactionRequest } from '../models/transaction.model';

@Injectable({ providedIn: 'root' })
export class TransactionService {
  private readonly apiUrl = 'http://localhost:8080/api/transactions';

  constructor(private http: HttpClient) {}

  getTransactions(
    page = 0,
    size = 10,
    sort = 'timestamp,desc',
    search = '',
    filters: TransactionFilters = {}
  ): Observable<PageResponse<Transaction>> {
    let params = new HttpParams()
      .set('page', page)
      .set('size', size)
      .set('sort', sort);

    if (search.trim()) {
      params = params.set('search', search.trim());
    }

    if (filters.status) {
      params = params.set('status', filters.status);
    }

    if (filters.transactionType) {
      params = params.set('transactionType', filters.transactionType);
    }

    if (filters.fromDate) {
      params = params.set('fromDate', filters.fromDate);
    }

    if (filters.toDate) {
      params = params.set('toDate', filters.toDate);
    }

    return this.http.get<PageResponse<Transaction>>(this.apiUrl, { params });
  }

  getTransaction(transactionId: string): Observable<Transaction> {
    return this.http.get<Transaction>(`${this.apiUrl}/${transactionId}`);
  }

  createTransaction(request: TransactionRequest): Observable<Transaction> {
    return this.http.post<Transaction>(this.apiUrl, request);
  }

  updateTransaction(transactionId: string, request: TransactionRequest): Observable<Transaction> {
    return this.http.put<Transaction>(`${this.apiUrl}/${transactionId}`, request);
  }

  updateComments(transactionId: string, comment: string): Observable<Transaction> {
    return this.http.patch<Transaction>(`${this.apiUrl}/${transactionId}/comments`, { comment });
  }

  deleteTransaction(transactionId: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${transactionId}`);
  }
}
