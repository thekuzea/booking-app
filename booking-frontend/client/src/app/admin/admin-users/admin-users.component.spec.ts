import { provideZonelessChangeDetection } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule } from '@angular/forms';
import { of, Subject } from 'rxjs';
import { afterEach, describe, expect, it, vi } from 'vitest';
import { ProfileSummary } from '../../shared/models/profile.model';
import { ProfileService } from '../../shared/services/profile.service';
import { AdminUsersComponent } from './admin-users.component';

describe('AdminUsersComponent', () => {
  let fixture: ComponentFixture<AdminUsersComponent>;
  let search: ReturnType<typeof vi.fn>;
  let promoteToAdmin: ReturnType<typeof vi.fn>;
  let removeAdminRights: ReturnType<typeof vi.fn>;

  afterEach(() => {
    vi.useRealTimers();
    TestBed.resetTestingModule();
  });

  it('debounces profile search and updates the selected user role', async () => {
    const user: ProfileSummary = {
      username: 'traveler',
      firstName: 'Taylor',
      lastName: 'Traveler',
      role: 'ROLE_USER'
    };
    const promotionResponse = new Subject<ProfileSummary>();
    const demotionResponse = new Subject<ProfileSummary>();
    search = vi.fn(() => of([user]));
    promoteToAdmin = vi.fn(() => promotionResponse);
    removeAdminRights = vi.fn(() => demotionResponse);
    TestBed.configureTestingModule({
      declarations: [AdminUsersComponent],
      imports: [CommonModule, ReactiveFormsModule],
      providers: [
        provideZonelessChangeDetection(),
        { provide: ProfileService, useValue: { search, promoteToAdmin, removeAdminRights } }
      ]
    });
    fixture = TestBed.createComponent(AdminUsersComponent);
    fixture.detectChanges();

    vi.useFakeTimers();
    fixture.componentInstance.searchControl.setValue('traveler');
    await vi.advanceTimersByTimeAsync(1999);
    expect(search).not.toHaveBeenCalled();
    await vi.advanceTimersByTimeAsync(1);
    expect(search).toHaveBeenCalledWith('traveler');
    expect(fixture.componentInstance.profiles).toEqual([user]);
    vi.useRealTimers();
    fixture.detectChanges();

    fixture.nativeElement.querySelector('button').click();
    expect(promoteToAdmin).toHaveBeenCalledWith('traveler');
    promotionResponse.next({ ...user, role: 'ROLE_ADMIN' });
    await fixture.whenStable();
    expect(fixture.componentInstance.profiles[0].role).toBe('ROLE_ADMIN');
    expect(fixture.componentInstance.infoMessage).toContain('traveler is now an admin');
    expect(fixture.nativeElement.textContent).toContain('ROLE_ADMIN');
    expect(fixture.nativeElement.textContent).toContain('traveler is now an admin');
    expect(fixture.nativeElement.textContent).toContain('Remove admin');

    fixture.nativeElement.querySelector('button').click();
    expect(removeAdminRights).toHaveBeenCalledWith('traveler');
    demotionResponse.next({ ...user, role: 'ROLE_USER' });
    await fixture.whenStable();
    expect(fixture.componentInstance.profiles[0].role).toBe('ROLE_USER');
    expect(fixture.componentInstance.infoMessage).toContain('traveler is no longer an admin');
    expect(fixture.nativeElement.textContent).toContain('ROLE_USER');
    expect(fixture.nativeElement.textContent).toContain('traveler is no longer an admin');
    expect(fixture.nativeElement.textContent).toContain('Make admin');
  });
});
