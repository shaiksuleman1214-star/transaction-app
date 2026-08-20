import { HttpRequest, HttpResponse } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { authInterceptor } from './auth.interceptor';
import { AuthService } from '../services/auth.service';

describe('authInterceptor', () => {
  it('adds bearer token for protected requests', (done) => {
    TestBed.configureTestingModule({
      providers: [{ provide: AuthService, useValue: { getToken: () => 'jwt-token' } }]
    });

    const request = new HttpRequest('GET', 'http://localhost:8080/api/transactions');
    const next = jest.fn((req: HttpRequest<unknown>) => {
      expect(req.headers.get('Authorization')).toBe('Bearer jwt-token');
      return of(new HttpResponse({ status: 200 }));
    });

    TestBed.runInInjectionContext(() => {
      authInterceptor(request, next).subscribe({
        next: () => {
          expect(next).toHaveBeenCalled();
          done();
        }
      });
    });
  });

  it('skips authorization header for login requests', (done) => {
    TestBed.configureTestingModule({
      providers: [{ provide: AuthService, useValue: { getToken: () => 'jwt-token' } }]
    });

    const request = new HttpRequest('POST', 'http://localhost:8080/api/auth/login', {});
    const next = jest.fn((req: HttpRequest<unknown>) => {
      expect(req.headers.has('Authorization')).toBe(false);
      return of(new HttpResponse({ status: 200 }));
    });

    TestBed.runInInjectionContext(() => {
      authInterceptor(request, next).subscribe({
        next: () => done()
      });
    });
  });
});
