import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { MatSnackBar } from '@angular/material/snack-bar';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { LoginComponent } from './login.component';
import { AuthService } from '../../core/services/auth.service';
import { IdleService } from '../../core/services/idle.service';

describe('LoginComponent', () => {
  let authService: { login: jest.Mock; getRememberedUsername: jest.Mock };
  let idleService: { startMonitoring: jest.Mock };
  let router: { navigate: jest.Mock };
  let snackBar: { open: jest.Mock };

  beforeEach(async () => {
    authService = {
      login: jest.fn(),
      getRememberedUsername: jest.fn().mockReturnValue('admin')
    };
    idleService = { startMonitoring: jest.fn() };
    router = { navigate: jest.fn() };
    snackBar = { open: jest.fn() };

    await TestBed.configureTestingModule({
      imports: [LoginComponent, NoopAnimationsModule],
      providers: [
        { provide: AuthService, useValue: authService },
        { provide: IdleService, useValue: idleService },
        { provide: Router, useValue: router },
        { provide: MatSnackBar, useValue: snackBar }
      ]
    })
      .overrideProvider(MatSnackBar, { useValue: snackBar })
      .compileComponents();
  });

  it('prefills remembered username on init', () => {
    const fixture = TestBed.createComponent(LoginComponent);
    fixture.detectChanges();

    expect(fixture.componentInstance.form.value.username).toBe('admin');
    expect(fixture.componentInstance.form.value.rememberMe).toBe(true);
  });

  it('does not submit invalid form', () => {
    const fixture = TestBed.createComponent(LoginComponent);
    fixture.detectChanges();
    fixture.componentInstance.form.patchValue({ username: '', password: '' });

    fixture.componentInstance.submit();

    expect(authService.login).not.toHaveBeenCalled();
  });

  it('logs in and navigates on success', () => {
    authService.login.mockReturnValue(of({ token: 'jwt', username: 'admin', role: 'ADMIN', expiresIn: 1 }));
    const fixture = TestBed.createComponent(LoginComponent);
    fixture.detectChanges();
    fixture.componentInstance.form.setValue({
      username: 'admin',
      password: 'admin123',
      rememberMe: false
    });

    fixture.componentInstance.submit();

    expect(authService.login).toHaveBeenCalled();
    expect(idleService.startMonitoring).toHaveBeenCalled();
    expect(router.navigate).toHaveBeenCalledWith(['/transactions']);
  });

  it('shows snackbar on login failure', () => {
    authService.login.mockReturnValue(throwError(() => new Error('unauthorized')));
    const fixture = TestBed.createComponent(LoginComponent);
    fixture.detectChanges();
    fixture.componentInstance.form.setValue({
      username: 'admin',
      password: 'wrongpass',
      rememberMe: false
    });

    fixture.componentInstance.submit();

    expect(snackBar.open).toHaveBeenCalled();
    expect(fixture.componentInstance.loading).toBe(false);
  });
});
