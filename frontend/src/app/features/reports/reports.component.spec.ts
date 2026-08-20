import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { MatSnackBar } from '@angular/material/snack-bar';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { ReportsComponent } from './reports.component';
import { ReportService } from '../../core/services/report.service';

describe('ReportsComponent', () => {
  let reportService: {
    getReport: jest.Mock;
    getSummary: jest.Mock;
    exportExcel: jest.Mock;
    exportPdf: jest.Mock;
  };

  beforeEach(async () => {
    reportService = {
      getReport: jest.fn().mockReturnValue(
        of({ content: [], totalElements: 0, totalPages: 0, size: 10, number: 0 })
      ),
      getSummary: jest.fn().mockReturnValue(
        of({
          totalRecords: 2,
          recordsByStatus: { SUCCESS: 2 },
          recordsByCurrencyCode: { USD: 2 }
        })
      ),
      exportExcel: jest.fn().mockReturnValue(of(new Blob(['xlsx']))),
      exportPdf: jest.fn().mockReturnValue(of(new Blob(['pdf'])))
    };

    await TestBed.configureTestingModule({
      imports: [ReportsComponent, NoopAnimationsModule],
      providers: [
        { provide: ReportService, useValue: reportService },
        { provide: MatSnackBar, useValue: { open: jest.fn() } }
      ]
    }).compileComponents();
  });

  it('loads report and summary on init', () => {
    const fixture = TestBed.createComponent(ReportsComponent);
    fixture.detectChanges();

    expect(reportService.getReport).toHaveBeenCalled();
    expect(reportService.getSummary).toHaveBeenCalled();
    expect(fixture.componentInstance.summary?.totalRecords).toBe(2);
  });

  it('formats comment history', () => {
    const fixture = TestBed.createComponent(ReportsComponent);
    expect(fixture.componentInstance.formatComments(['a', 'b'])).toBe('a | b');
    expect(fixture.componentInstance.formatComments()).toBe('-');
  });

  it('exports excel and pdf', () => {
    const fixture = TestBed.createComponent(ReportsComponent);
    fixture.detectChanges();

    const createObjectURL = jest.fn().mockReturnValue('blob:url');
    const revokeObjectURL = jest.fn();
    Object.defineProperty(window.URL, 'createObjectURL', { configurable: true, value: createObjectURL });
    Object.defineProperty(window.URL, 'revokeObjectURL', { configurable: true, value: revokeObjectURL });
    jest.spyOn(HTMLAnchorElement.prototype, 'click').mockImplementation(() => undefined);

    fixture.componentInstance.exportExcel();
    fixture.componentInstance.exportPdf();

    expect(reportService.exportExcel).toHaveBeenCalled();
    expect(reportService.exportPdf).toHaveBeenCalled();
  });
});
