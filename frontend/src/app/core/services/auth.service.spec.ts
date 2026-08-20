import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { Router } from '@angular/router';
import { AuthService } from './auth.service';

describe('AuthService', () => {
  let service: AuthService;
  let httpMock: HttpTestingController;
  let router: { navigate: jest.Mock };

  beforeEach(() => {
    localStorage.clear();
    router = { navigate: jest.fn() };

    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [
        AuthService,
        { provide: Router, useValue: router }
      ]
    });

    service = TestBed.inject(AuthService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
    localStorage.clear();
  });

  it('stores token and user on login', () => {
    service.login({ username: 'admin', password: 'admin123', rememberMe: true }).subscribe();

    const req = httpMock.expectOne('http://localhost:8080/api/auth/login');
    expect(req.request.method).toBe('POST');
    req.flush({ token: 'jwt', username: 'admin', role: 'ADMIN', expiresIn: 1800000 });

    expect(localStorage.getItem('auth_token')).toBe('jwt');
    expect(localStorage.getItem('remember_username')).toBe('admin');
    expect(service.currentUser()?.username).toBe('admin');
    expect(service.isAuthenticated()).toBe(true);
  });

  it('clears session on logout', () => {
    localStorage.setItem('auth_token', 'jwt');
    localStorage.setItem('auth_username', 'admin');
    localStorage.setItem('auth_role', 'ADMIN');

    service.logout();

    const req = httpMock.expectOne('http://localhost:8080/api/auth/logout');
    req.flush({});

    expect(service.getToken()).toBeNull();
    expect(service.currentUser()).toBeNull();
    expect(router.navigate).toHaveBeenCalledWith(['/login']);
  });

  it('returns remembered username', () => {
    localStorage.setItem('remember_username', 'user');
    expect(service.getRememberedUsername()).toBe('user');
  });
});
