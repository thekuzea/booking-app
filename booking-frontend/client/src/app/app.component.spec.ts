import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { AppComponent } from './app.component';
import { WelcomeComponent } from './main/welcome/welcome.component';
import { TokenStorage } from './shared/services/token.storage';

describe('application shell', () => {
  let tokenStorage: {
    isAuthenticated: ReturnType<typeof vi.fn>;
    isAdmin: ReturnType<typeof vi.fn>;
    signOut: ReturnType<typeof vi.fn>;
  };
  let router: { navigate: ReturnType<typeof vi.fn> };

  beforeEach(() => {
    tokenStorage = {
      isAuthenticated: vi.fn(() => true),
      isAdmin: vi.fn(() => false),
      signOut: vi.fn()
    };
    router = { navigate: vi.fn(() => Promise.resolve(true)) };
    TestBed.configureTestingModule({
      providers: [
        { provide: TokenStorage, useValue: tokenStorage },
        { provide: Router, useValue: router }
      ]
    });
  });

  afterEach(() => TestBed.resetTestingModule());

  it('reports authentication and signs out', () => {
    const component = TestBed.runInInjectionContext(() => new AppComponent());
    expect(component.isAuthenticated).toBe(true);
    component.logOut();
    expect(tokenStorage.signOut).toHaveBeenCalled();
    expect(router.navigate).toHaveBeenCalledWith(['/login']);
  });

  it('reports authentication on the welcome screen', () => {
    const component = TestBed.runInInjectionContext(() => new WelcomeComponent());
    expect(component.isAuthenticated).toBe(true);
  });
});
