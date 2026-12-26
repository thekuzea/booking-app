import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router, UrlTree } from '@angular/router';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { authInterceptor } from '../../app.interceptor';
import { adminGuard } from './admin.guard';
import { authGuard } from './auth.guard';
import { TokenStorage } from './token.storage';

describe('authentication guard', () => {
  afterEach(() => TestBed.resetTestingModule());

  it('allows authenticated users', () => {
    TestBed.configureTestingModule({
      providers: [
        { provide: TokenStorage, useValue: { isAuthenticated: () => true } },
        { provide: Router, useValue: { createUrlTree: vi.fn() } }
      ]
    });
    expect(TestBed.runInInjectionContext(() => authGuard(null as never, null as never))).toBe(true);
  });

  it('redirects unauthenticated users to login', () => {
    const loginTree = {} as UrlTree;
    const createUrlTree = vi.fn(() => loginTree);
    TestBed.configureTestingModule({
      providers: [
        { provide: TokenStorage, useValue: { isAuthenticated: () => false } },
        { provide: Router, useValue: { createUrlTree } }
      ]
    });
    expect(TestBed.runInInjectionContext(() => authGuard(null as never, null as never))).toBe(loginTree);
    expect(createUrlTree).toHaveBeenCalledWith(['/login']);
  });
});

describe('admin guard', () => {
  afterEach(() => TestBed.resetTestingModule());

  it('allows authenticated admins', () => {
    TestBed.configureTestingModule({
      providers: [
        { provide: TokenStorage, useValue: { isAuthenticated: () => true, isAdmin: () => true } },
        { provide: Router, useValue: { createUrlTree: vi.fn() } }
      ]
    });

    expect(TestBed.runInInjectionContext(() => adminGuard(null as never, null as never))).toBe(true);
  });

  it('redirects authenticated users without the admin role', () => {
    const tripSearchTree = {} as UrlTree;
    const createUrlTree = vi.fn(() => tripSearchTree);
    TestBed.configureTestingModule({
      providers: [
        { provide: TokenStorage, useValue: { isAuthenticated: () => true, isAdmin: () => false } },
        { provide: Router, useValue: { createUrlTree } }
      ]
    });

    expect(TestBed.runInInjectionContext(() => adminGuard(null as never, null as never))).toBe(tripSearchTree);
    expect(createUrlTree).toHaveBeenCalledWith(['/trip-search']);
  });
});

describe('authInterceptor', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
        {
          provide: TokenStorage,
          useValue: { getToken: () => 'token-1' }
        },
        { provide: Router, useValue: { navigate: vi.fn() } }
      ]
    });
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    http.verify();
    TestBed.resetTestingModule();
  });

  it('adds bearer authorization to requests', () => {
    TestBed.inject(HttpClient).get('/protected').subscribe();
    const request = http.expectOne('/protected');
    expect(request.request.headers.get('Authorization')).toBe('Bearer token-1');
    request.flush({});
  });

  it('does not redirect login-token requests on unauthorized responses', () => {
    const router = TestBed.inject(Router);
    TestBed.inject(HttpClient).get('/tokens/generate-token').subscribe({
      error: () => undefined
    });
    const request = http.expectOne('/tokens/generate-token');
    request.flush({}, { status: 401, statusText: 'Unauthorized' });
    expect(router.navigate).not.toHaveBeenCalled();
  });
});
