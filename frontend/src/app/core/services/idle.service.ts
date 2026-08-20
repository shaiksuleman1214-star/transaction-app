import { Injectable, NgZone, inject } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import { AuthService } from '../services/auth.service';

const IDLE_TIMEOUT_MS = 30 * 60 * 1000;
const WARNING_BEFORE_MS = 60 * 1000;

@Injectable({ providedIn: 'root' })
export class IdleService {
  private readonly authService = inject(AuthService);
  private readonly snackBar = inject(MatSnackBar);
  private readonly zone = inject(NgZone);

  private idleTimer?: ReturnType<typeof setTimeout>;
  private warningTimer?: ReturnType<typeof setTimeout>;
  private started = false;

  startMonitoring(): void {
    if (this.started || !this.authService.isAuthenticated()) {
      return;
    }
    this.started = true;
    this.resetTimer();
    this.zone.runOutsideAngular(() => {
      ['click', 'mousemove', 'keydown', 'scroll', 'touchstart'].forEach((event) =>
        window.addEventListener(event, this.onActivity, { passive: true })
      );
    });
  }

  stopMonitoring(): void {
    this.started = false;
    this.clearTimers();
    ['click', 'mousemove', 'keydown', 'scroll', 'touchstart'].forEach((event) =>
      window.removeEventListener(event, this.onActivity)
    );
  }

  private onActivity = (): void => {
    if (this.authService.isAuthenticated()) {
      this.resetTimer();
    }
  };

  private resetTimer(): void {
    this.clearTimers();
    this.warningTimer = setTimeout(() => this.showWarning(), IDLE_TIMEOUT_MS - WARNING_BEFORE_MS);
    this.idleTimer = setTimeout(() => this.logoutDueToInactivity(), IDLE_TIMEOUT_MS);
  }

  private clearTimers(): void {
    if (this.idleTimer) {
      clearTimeout(this.idleTimer);
    }
    if (this.warningTimer) {
      clearTimeout(this.warningTimer);
    }
  }

  private showWarning(): void {
    this.zone.run(() => {
      this.snackBar.open('Session will expire in 1 minute due to inactivity', 'Stay Logged In', {
        duration: WARNING_BEFORE_MS
      }).onAction().subscribe(() => this.resetTimer());
    });
  }

  private logoutDueToInactivity(): void {
    this.zone.run(() => {
      this.snackBar.open('Session expired due to inactivity', 'Close', { duration: 4000 });
      this.authService.logout();
      this.stopMonitoring();
    });
  }
}
