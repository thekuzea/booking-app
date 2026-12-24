import { TestBed } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { Subject } from 'rxjs';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { AuthenticationService, AuthTokenResponse } from '../shared/services/authentication.service';
import { ProfileService } from '../shared/services/profile.service';
import { TokenStorage } from '../shared/services/token.storage';
import { LoginComponent } from './login/login.component';
import { RegistrationComponent } from './registration/registration.component';

describe('authentication components', () => {
  let authResponse: Subject<AuthTokenResponse>;
  let profileResponse: Subject<unknown>;
  let auth: { attemptAuth: ReturnType<typeof vi.fn> };
  let profile: { save: ReturnType<typeof vi.fn> };
  let token: { saveToken: ReturnType<typeof vi.fn> };
  let router: { navigate: ReturnType<typeof vi.fn> };

  beforeEach(() => {
    authResponse = new Subject<AuthTokenResponse>();
    profileResponse = new Subject<unknown>();
    auth = { attemptAuth: vi.fn(() => authResponse.asObservable()) };
    profile = { save: vi.fn(() => profileResponse.asObservable()) };
    token = { saveToken: vi.fn() };
    router = { navigate: vi.fn(() => Promise.resolve(true)) };
    TestBed.configureTestingModule({
      imports: [ReactiveFormsModule],
      providers: [
        { provide: AuthenticationService, useValue: auth },
        { provide: ProfileService, useValue: profile },
        { provide: TokenStorage, useValue: token },
        { provide: Router, useValue: router }
      ]
    });
  });

  afterEach(() => TestBed.resetTestingModule());

  it('does not submit an invalid login', () => {
    const component = TestBed.runInInjectionContext(() => new LoginComponent());
    component.submit();
    expect(auth.attemptAuth).not.toHaveBeenCalled();
    expect(component.loginForm.controls.username.touched).toBe(true);
  });

  it('stores a login token and navigates on success', () => {
    const component = TestBed.runInInjectionContext(() => new LoginComponent());
    component.loginForm.setValue({ username: 'traveler', password: 'secret' });
    component.submit();
    authResponse.next({ token: 'token-1' });
    expect(token.saveToken).toHaveBeenCalledWith('token-1', 'traveler');
    expect(component.submitting).toBe(false);
    expect(router.navigate).toHaveBeenCalledWith(['/trip-search']);
  });

  it('shows an API error on login failure', () => {
    const component = TestBed.runInInjectionContext(() => new LoginComponent());
    component.loginForm.setValue({ username: 'traveler', password: 'bad' });
    component.submit();
    authResponse.error({ error: { details: 'Invalid credentials' } });
    expect(component.errorMessage).toBe('Invalid credentials');
    expect(component.submitting).toBe(false);
  });

  it('rejects mismatched registration passwords', () => {
    const component = TestBed.runInInjectionContext(() => new RegistrationComponent());
    component.registrationForm.setValue({
      username: 'traveler',
      firstName: 'Taylor',
      lastName: 'Traveler',
      email: 'taylor@example.com',
      password: 'secret',
      confirmPassword: 'different',
      phoneNumber: '+1234567890'
    });
    component.submit();
    expect(profile.save).not.toHaveBeenCalled();
    expect(component.registrationForm.hasError('passwordMismatch')).toBe(true);
  });

  it('registers a valid profile and navigates to login', () => {
    const component = TestBed.runInInjectionContext(() => new RegistrationComponent());
    component.registrationForm.setValue({
      username: 'traveler',
      firstName: 'Taylor',
      lastName: 'Traveler',
      email: 'taylor@example.com',
      password: 'secret',
      confirmPassword: 'secret',
      phoneNumber: '+1234567890'
    });
    component.submit();
    profileResponse.next({});
    expect(profile.save).toHaveBeenCalled();
    expect(router.navigate).toHaveBeenCalledWith(['/login']);
  });

  it('shows a registration error', () => {
    const component = TestBed.runInInjectionContext(() => new RegistrationComponent());
    component.registrationForm.setValue({
      username: 'traveler',
      firstName: 'Taylor',
      lastName: 'Traveler',
      email: 'taylor@example.com',
      password: 'secret',
      confirmPassword: 'secret',
      phoneNumber: '+1234567890'
    });
    component.submit();
    profileResponse.error({ error: { description: 'Username already exists' } });
    expect(component.errorMessage).toBe('Username already exists');
  });
});
