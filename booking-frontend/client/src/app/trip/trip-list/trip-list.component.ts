import { ChangeDetectorRef, Component, DestroyRef, inject, OnInit } from '@angular/core';
import { FormControl } from '@angular/forms';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { catchError, of, switchMap, tap, timer } from 'rxjs';
import { PassengerSeat, Trip } from '../../shared/models/trip.model';
import { ProfileSummary } from '../../shared/models/profile.model';
import { ProfileService } from '../../shared/services/profile.service';
import { TokenStorage } from '../../shared/services/token.storage';
import { TripService } from '../../shared/services/trip.service';
import { apiErrorMessage } from '../../shared/utils/api-error';
import { availableSeatsCount, seatGridColumnCount, seatsInPlaneOrder } from '../../shared/utils/trip-seats';

@Component({
  standalone: false,
  selector: 'app-trip-list',
  templateUrl: './trip-list.component.html',
  styleUrls: ['./trip-list.component.css']
})
export class TripListComponent implements OnInit {
  private readonly tripService = inject(TripService);
  private readonly tokenStorage = inject(TokenStorage);
  private readonly profileService = inject(ProfileService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly changeDetectorRef = inject(ChangeDetectorRef);
  readonly profileSearch = new FormControl('', { nonNullable: true });
  readonly pageSize = 25;
  trips: Trip[] = [];
  offset = 0;
  totalItems = 0;
  errorMessage = '';
  infoMessage = '';
  loading = false;
  bookingSeat: string | null = null;
  detailsTrip: Trip | null = null;
  pendingBooking: {
    trip: Trip;
    seat: PassengerSeat;
    replacesExistingSeat: boolean;
  } | null = null;
  profileMatches: ProfileSummary[] = [];
  selectedProfile: ProfileSummary | null = null;
  searchingProfiles = false;
  profileSearchError = '';

  get isAdmin(): boolean {
    return this.tokenStorage.isAdmin();
  }

  get totalPages(): number {
    return this.totalItems ? Math.ceil(this.totalItems / this.pageSize) : 1;
  }

  ngOnInit(): void {
    this.profileSearch.valueChanges.pipe(
      tap(() => {
        this.profileMatches = [];
        this.selectedProfile = null;
        this.profileSearchError = '';
        if (this.pendingBooking) {
          this.pendingBooking = { ...this.pendingBooking, replacesExistingSeat: false };
        }
      }),
      switchMap(value => {
        const query = value.trim();
        if (!query || !this.isAdmin) {
          this.searchingProfiles = false;
          return of([]);
        }
        this.searchingProfiles = true;
        return timer(2000).pipe(
          switchMap(() => this.profileService.search(query)),
          catchError(error => {
            this.profileSearchError = apiErrorMessage(error, 'Unable to search profiles.');
            return of([]);
          })
        );
      }),
      takeUntilDestroyed(this.destroyRef)
    ).subscribe(profiles => {
      const username = this.tokenStorage.getUsername();
      this.profileMatches = profiles.filter(profile => profile.username !== username);
      this.searchingProfiles = false;
      this.changeDetectorRef.markForCheck();
    });
    this.loadPage();
  }

  loadPage(offset = this.offset): void {
    this.loading = true;
    this.errorMessage = '';
    this.tripService.findAll(offset, this.pageSize).subscribe({
      next: response => {
        const detailsTripId = this.detailsTrip?.id;
        this.trips = response.content;
        this.detailsTrip = detailsTripId
          ? this.trips.find(trip => trip.id === detailsTripId) ?? null
          : null;
        this.offset = response.offset;
        this.totalItems = response.totalItems;
        this.loading = false;
        this.changeDetectorRef.markForCheck();
      },
      error: error => {
        this.errorMessage = apiErrorMessage(error, 'Unable to load trips.');
        this.loading = false;
        this.changeDetectorRef.markForCheck();
      }
    });
  }

  previousPage(): void {
    if (this.offset > 0) {
      this.loadPage(this.offset - 1);
    }
  }

  nextPage(): void {
    if ((this.offset + 1) * this.pageSize < this.totalItems) {
      this.loadPage(this.offset + 1);
    }
  }

  availableSeatsCount(trip: Trip): number {
    return availableSeatsCount(trip);
  }

  seatGridColumnCount(trip: Trip): number {
    return seatGridColumnCount(trip);
  }

  seatsInPlaneOrder(trip: Trip): PassengerSeat[] {
    return seatsInPlaneOrder(trip);
  }

  closeSeatDetails(): void {
    this.detailsTrip = null;
  }

  bookSeat(trip: Trip, seat: PassengerSeat): void {
    const username = this.tokenStorage.getUsername();
    if (!username || !seat.isAvailable || this.bookingSeat) {
      return;
    }

    this.pendingBooking = {
      trip,
      seat,
      replacesExistingSeat: !this.isAdmin && trip.passengers.some(passenger =>
        passenger.assignedProfileUsername === username)
    };
    this.selectedProfile = null;
    this.profileMatches = [];
    this.profileSearchError = '';
    this.profileSearch.setValue('', { emitEvent: false });
  }

  selectProfile(profile: ProfileSummary): void {
    if (!this.pendingBooking || profile.username === this.tokenStorage.getUsername()) {
      return;
    }

    this.selectedProfile = profile;
    this.pendingBooking = {
      ...this.pendingBooking,
      replacesExistingSeat: this.pendingBooking.trip.passengers.some(passenger =>
        passenger.assignedProfileUsername === profile.username)
    };
    this.profileMatches = [];
    this.profileSearch.setValue(`${profile.firstName} ${profile.lastName} (${profile.username})`, {
      emitEvent: false
    });
  }

  confirmSeatBooking(): void {
    const pendingBooking = this.pendingBooking;
    const username = this.tokenStorage.getUsername();
    const profileId = this.isAdmin ? this.selectedProfile?.username : username;
    if (!pendingBooking || !username || !profileId || this.bookingSeat ||
        (this.isAdmin && profileId === username)) {
      return;
    }

    this.errorMessage = '';
    this.infoMessage = '';
    this.bookingSeat = `${pendingBooking.trip.id}-${pendingBooking.seat.column}${pendingBooking.seat.row}`;
    this.pendingBooking = null;
    this.tripService.bookForProfile({
      tripId: pendingBooking.trip.id,
      profileId,
      column: pendingBooking.seat.column,
      row: pendingBooking.seat.row
    }).subscribe({
      next: () => {
        this.bookingSeat = null;
        this.infoMessage = `Seat ${pendingBooking.seat.column}${pendingBooking.seat.row} booked successfully.`;
        this.detailsTrip = null;
        this.changeDetectorRef.markForCheck();
        this.loadPage();
      },
      error: error => {
        this.errorMessage = apiErrorMessage(error, 'Unable to book this seat.');
        this.bookingSeat = null;
        this.changeDetectorRef.markForCheck();
      }
    });
  }

  cancelSeatBooking(): void {
    this.pendingBooking = null;
    this.selectedProfile = null;
    this.profileMatches = [];
  }
}
