export type TransactionStatus = 'PENDING' | 'SUCCESS' | 'FAILED' | 'REVERSED';
export type TransactionType = 'DEBIT' | 'CREDIT' | 'REFUND' | 'TRANSFER';

export interface Transaction {
  transactionId: string;
  timestamp: string;
  accountId: string;
  status: TransactionStatus;
  transactionType: TransactionType;
  amount: number;
  currencyCode: string;
  merchantName: string;
  comments: string[];
}

export interface TransactionRequest {
  transactionId: string;
  timestamp: string;
  accountId: string;
  status: TransactionStatus;
  transactionType: TransactionType;
  amount: number;
  currencyCode: string;
  merchantName: string;
  comment?: string;
}

export interface TransactionFilters {
  status?: TransactionStatus;
  transactionType?: TransactionType;
  fromDate?: string;
  toDate?: string;
}

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}

export interface ReportSummary {
  totalRecords: number;
  recordsByStatus: Record<string, number>;
  recordsByCurrencyCode: Record<string, number>;
}
