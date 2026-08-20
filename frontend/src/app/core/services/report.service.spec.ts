import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { ReportService } from './report.service';

describe('ReportService', () => {
  let service: ReportService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [ReportService]
    });
    service = TestBed.inject(ReportService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  const filters = { fromDate: '2026-04-01', toDate: '2026-04-30', status: 'SUCCESS' };

  it('loads report and summary with filters', () => {
    service.getReport(filters, 1, 5).subscribe();
    const reportReq = httpMock.expectOne((req) => req.url === 'http://localhost:8080/api/reports/transactions');
    expect(reportReq.request.params.get('page')).toBe('1');
    expect(reportReq.request.params.get('status')).toBe('SUCCESS');
    reportReq.flush({ content: [], totalElements: 0, totalPages: 0, size: 5, number: 1 });

    service.getSummary(filters).subscribe();
    const summaryReq = httpMock.expectOne((req) => req.url === 'http://localhost:8080/api/reports/transactions/summary');
    expect(summaryReq.request.params.get('fromDate')).toBe('2026-04-01');
    summaryReq.flush({ totalRecords: 0, recordsByStatus: {}, recordsByCurrencyCode: {} });
  });

  it('exports excel and pdf as blobs', () => {
    service.exportExcel(filters).subscribe((blob) => expect(blob).toBeInstanceOf(Blob));
    const excelReq = httpMock.expectOne((req) => req.url.includes('/export/excel'));
    expect(excelReq.request.responseType).toBe('blob');
    excelReq.flush(new Blob(['xlsx']));

    service.exportPdf({}).subscribe((blob) => expect(blob).toBeInstanceOf(Blob));
    const pdfReq = httpMock.expectOne((req) => req.url.includes('/export/pdf'));
    expect(pdfReq.request.responseType).toBe('blob');
    pdfReq.flush(new Blob(['pdf']));
  });
});
