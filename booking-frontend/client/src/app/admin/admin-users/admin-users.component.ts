import { ChangeDetectorRef, Component, DestroyRef, inject, OnInit } from '@angular/core';
import { FormControl } from '@angular/forms';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { catchError, distinctUntilChanged, of, switchMap, tap, timer } from 'rxjs';
import { ProfileSummary } from '../../shared/models/profile.model';
import { ProfileService } from '../../shared/services/profile.service';
import { apiErrorMessage } from '../../shared/utils/api-error';

@Component({
  standalone: false,
  selector: 'app-admin-users',
  templateUrl: './admin-users.component.html'
})
export class AdminUsersComponent implements OnInit {
  private readonly profileService = inject(ProfileService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly changeDetector = inject(ChangeDetectorRef);
  readonly searchControl = new FormControl('', { nonNullable: true });
  profiles: ProfileSummary[] = [];
  searching = false;
  updatingUsername: string | null = null;
  errorMessage = '';
  infoMessage = '';

  ngOnInit(): void {
    this.searchControl.valueChanges.pipe(
      distinctUntilChanged(),
      tap(() => {
        this.profiles = [];
        this.errorMessage = '';
      }),
      switchMap(value => {
        const query = value.trim();
        if (!query) {
          this.searching = false;
          return of([]);
        }

        this.searching = true;
        return timer(2000).pipe(
          switchMap(() => this.profileService.search(query)),
          catchError(error => {
            this.errorMessage = apiErrorMessage(error, 'Unable to search profiles.');
            return of([]);
          })
        );
      }),
      takeUntilDestroyed(this.destroyRef)
    ).subscribe(profiles => {
      this.profiles = profiles;
      this.searching = false;
      this.changeDetector.markForCheck();
    });
  }

  promote(profile: ProfileSummary): void {
    this.updateAdminRole(profile, true);
  }

  removeAdmin(profile: ProfileSummary): void {
    this.updateAdminRole(profile, false);
  }

  private updateAdminRole(profile: ProfileSummary, grantAdmin: boolean): void {
    if (this.updatingUsername ||
        (grantAdmin && profile.role === 'ROLE_ADMIN') ||
        (!grantAdmin && profile.role !== 'ROLE_ADMIN')) {
      return;
    }

    this.errorMessage = '';
    this.infoMessage = '';
    this.updatingUsername = profile.username;
    const request = grantAdmin
      ? this.profileService.promoteToAdmin(profile.username)
      : this.profileService.removeAdminRights(profile.username);
    request.subscribe({
      next: updatedProfile => {
        this.profiles = this.profiles.map(candidate =>
          candidate.username === updatedProfile.username ? updatedProfile : candidate);
        this.infoMessage = grantAdmin
          ? `${updatedProfile.username} is now an admin.`
          : `${updatedProfile.username} is no longer an admin.`;
        this.updatingUsername = null;
        this.changeDetector.markForCheck();
      },
      error: error => {
        this.errorMessage = apiErrorMessage(
          error,
          grantAdmin ? 'Unable to assign the admin role.' : 'Unable to remove the admin role.'
        );
        this.updatingUsername = null;
        this.changeDetector.markForCheck();
      }
    });
  }
}
