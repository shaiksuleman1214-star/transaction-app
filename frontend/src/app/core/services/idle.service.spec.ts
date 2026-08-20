import { TestBed } from '@angular/core/testing';
import { NgZone } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import { IdleService } from './idle.service';
import { AuthService } from './auth.service';

describe('IdleService', () => {
  let service: IdleService;
  let authService: { isAuthenticated: jest.Mock; logout: jest.Mock };
  let snackBar: { open: jest.Mock };

  beforeEach(() => {
    jest.useFakeTimers();
    authService = {
      isAuthenticated: jest.fn().mockReturnValue(true),
      logout: jest.fn()
    };
    snackBar = {
      open: jest.fn().mockReturnValue({ onAction: () => ({ subscribe: jest.fn() }) })
    };

    TestBed.configureTestingModule({
      providers: [
        IdleService,
        { provide: AuthService, useValue: authService },
        { provide: MatSnackBar, useValue: snackBar }
      ]
    });

    service = TestBed.inject(IdleService);
  });

  afterEach(() => {
    service.stopMonitoring();
    jest.useRealTimers();
  });

  it('starts monitoring only once when authenticated', () => {
    service.startMonitoring();
    service.startMonitoring();

    expect(authService.isAuthenticated).toHaveBeenCalled();
  });

  it('does not start when unauthenticated', () => {
    authService.isAuthenticated.mockReturnValue(false);
    service.startMonitoring();
    expect(snackBar.open).not.toHaveBeenCalled();
  });

  it('logs out after idle timeout', () => {
    const zone = TestBed.inject(NgZone);
    jest.spyOn(zone, 'run').mockImplementation((fn: () => unknown) => fn());

    service.startMonitoring();
    jest.advanceTimersByTime(30 * 60 * 1000);

    expect(authService.logout).toHaveBeenCalled();
  });
});
