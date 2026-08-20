import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { PageResponse, ReportSummary, Transaction } from '../models/transaction.model';

@Injectable({ providedIn: 'root' })
export class ReportService {
  private readonly apiUrl = 'http://localhost:8080/api/reports/transactions';

  constructor(private http: HttpClient) {}

  getReport(filters: ReportFilters, page = 0, size = 10, sort = 'timestamp,desc'): Observable<PageResponse<Transaction>> {
    const params = this.buildParams(filters)
      .set('page', page)
      .set('size', size)
      .set('sort', sort);

    return this.http.get<PageResponse<Transaction>>(this.apiUrl, { params });
  }

  getSummary(filters: ReportFilters): Observable<ReportSummary> {
    return this.http.get<ReportSummary>(`${this.apiUrl}/summary`, { params: this.buildParams(filters) });
  }

  exportExcel(filters: ReportFilters): Observable<Blob> {
    return this.http.get(`${this.apiUrl}/export/excel`, {
      params: this.buildParams(filters),
      responseType: 'blob'
    });
  }

  exportPdf(filters: ReportFilters): Observable<Blob> {
    return this.http.get(`${this.apiUrl}/export/pdf`, {
      params: this.buildParams(filters),
      responseType: 'blob'
    });
  }

  private buildParams(filters: ReportFilters): HttpParams {
    let params = new HttpParams();
    if (filters.fromDate) {
      params = params.set('fromDate', filters.fromDate);
    }
    if (filters.toDate) {
      params = params.set('toDate', filters.toDate);
    }
    if (filters.status) {
      params = params.set('status', filters.status);
    }
    return params;
  }
}

export interface ReportFilters {
  fromDate?: string;
  toDate?: string;
  status?: string;
}
