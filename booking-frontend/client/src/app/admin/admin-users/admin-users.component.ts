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
  promotingUsername: string | null = null;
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
    if (profile.role === 'ROLE_ADMIN' || this.promotingUsername) {
      return;
    }

    this.errorMessage = '';
    this.infoMessage = '';
    this.promotingUsername = profile.username;
    this.profileService.promoteToAdmin(profile.username).subscribe({
      next: updatedProfile => {
        this.profiles = this.profiles.map(candidate =>
          candidate.username === updatedProfile.username ? updatedProfile : candidate);
        this.infoMessage = `${updatedProfile.username} is now an admin.`;
        this.promotingUsername = null;
        this.changeDetector.markForCheck();
      },
      error: error => {
        this.errorMessage = apiErrorMessage(error, 'Unable to assign the admin role.');
        this.promotingUsername = null;
        this.changeDetector.markForCheck();
      }
    });
  }
}
