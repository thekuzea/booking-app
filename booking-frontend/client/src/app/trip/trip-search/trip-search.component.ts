import { ChangeDetectorRef, Component, DestroyRef, inject, OnInit } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { FormControl } from '@angular/forms';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { catchError, of, switchMap, tap, timer } from 'rxjs';
import { Location, PassengerSeat, Trip, TripSearchRequest } from '../../shared/models/trip.model';
import { ProfileSummary } from '../../shared/models/profile.model';
import { LocationService } from '../../shared/services/location.service';
import { ProfileService } from '../../shared/services/profile.service';
import { TokenStorage } from '../../shared/services/token.storage';
import { TripService } from '../../shared/services/trip.service';
import { apiErrorMessage } from '../../shared/utils/api-error';
import { localDateRangeInZoneToIso } from '../../shared/utils/date-time';
import { availableSeatsCount, seatGridColumnCount, seatsInPlaneOrder } from '../../shared/utils/trip-seats';

@Component({
  standalone: false,
  selector: 'app-trip-search',
  templateUrl: './trip-search.component.html',
  styleUrls: ['./trip-search.component.css']
})
export class TripSearchComponent implements OnInit {
  private readonly tripService = inject(TripService);
  private readonly locationService = inject(LocationService);
  private readonly tokenStorage = inject(TokenStorage);
  private readonly profileService = inject(ProfileService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly formBuilder = inject(FormBuilder);
  private readonly changeDetectorRef = inject(ChangeDetectorRef);
  readonly profileSearch = new FormControl('', { nonNullable: true });
  locations: Location[] = [];
  results: Trip[] = [];
  readonly pageSize = 25;
  offset = 0;
  totalItems = 0;
  errorMessage = '';
  infoMessage = '';
  loadingLocations = true;
  searching = false;
  bookingSeat: string | null = null;
  detailsTrip: Trip | null = null;
  hasSearched = false;
  pendingBooking: { trip: Trip; seat: PassengerSeat; replacesExistingSeat: boolean } | null = null;
  profileMatches: ProfileSummary[] = [];
  selectedProfile: ProfileSummary | null = null;
  searchingProfiles = false;
  profileSearchError = '';
  private currentRequest: TripSearchRequest | null = null;

  get isAdmin(): boolean {
    return this.tokenStorage.isAdmin();
  }

  readonly searchForm = this.formBuilder.nonNullable.group({
    departureLocationId: ['', Validators.required],
    arrivalLocationId: ['', Validators.required],
    departureDate: [null as Date | null],
    returningDate: [null as Date | null],
    isOneway: [null as boolean | null, Validators.required],
    tripClass: ['' as '' | 'ECONOMY' | 'BUSINESS']
  });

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
    this.searchForm.controls.returningDate.disable();
    this.locationService.findAllItems('city', 'asc').subscribe({
      next: locations => {
        this.locations = locations;
        this.loadingLocations = false;
        if (!this.locations.length) {
          this.errorMessage = 'No locations are available for searching.';
        }
        this.changeDetectorRef.markForCheck();
      },
      error: error => {
        this.errorMessage = apiErrorMessage(error, 'Unable to load locations.');
        this.loadingLocations = false;
        this.changeDetectorRef.markForCheck();
      }
    });
  }

  onTripTypeChanged(): void {
    const returnControl = this.searchForm.controls.returningDate;
    if (this.searchForm.controls.isOneway.value === true) {
      returnControl.setValue(null);
      returnControl.disable();
    } else {
      returnControl.enable();
    }
    returnControl.updateValueAndValidity();
  }

  submit(): void {
    if (this.searchForm.invalid || this.searching) {
      this.searchForm.markAllAsTouched();
      return;
    }

    const form = this.searchForm.getRawValue();
    if (form.isOneway === null) {
      return;
    }

    const departureLocation = this.locations.find(location => location.id === form.departureLocationId);
    const arrivalLocation = this.locations.find(location => location.id === form.arrivalLocationId);
    if (!departureLocation || !arrivalLocation) {
      this.errorMessage = 'Choose valid departure and arrival locations.';
      return;
    }
    if (departureLocation.id === arrivalLocation.id) {
      this.errorMessage = 'Departure and arrival locations must be different.';
      return;
    }

    if (!form.isOneway && form.departureDate && form.returningDate
        && form.returningDate <= form.departureDate) {
      this.errorMessage = 'Return departure date must be after the outbound departure date.';
      return;
    }

    const request: TripSearchRequest = {
      countryOfDeparture: departureLocation.country,
      cityOfDeparture: departureLocation.city,
      countryOfArrival: arrivalLocation.country,
      cityOfArrival: arrivalLocation.city,
      isOneway: form.isOneway
    };
    if (form.departureDate) {
      const departureRange = localDateRangeInZoneToIso(
        this.toLocalDateString(form.departureDate), departureLocation.timezone
      );
      request.departureTimestamp = departureRange.start;
      request.departureTimestampEndExclusive = departureRange.endExclusive;
    }
    if (!form.isOneway && form.returningDate) {
      const returnRange = localDateRangeInZoneToIso(
        this.toLocalDateString(form.returningDate), arrivalLocation.timezone
      );
      request.arrivalTimestamp = returnRange.start;
      request.arrivalTimestampEndExclusive = returnRange.endExclusive;
    }
    if (form.tripClass) {
      request.tripClass = form.tripClass;
    }

    this.currentRequest = request;
    this.hasSearched = true;
    this.infoMessage = '';
    this.loadResults(request, 0);
  }

  previousPage(): void {
    if (this.currentRequest && this.offset > 0) {
      this.loadResults(this.currentRequest, this.offset - 1);
    }
  }

  nextPage(): void {
    if (this.currentRequest && (this.offset + 1) * this.pageSize < this.totalItems) {
      this.loadResults(this.currentRequest, this.offset + 1);
    }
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
        if (this.currentRequest) {
          this.loadResults(this.currentRequest, this.offset);
        }
      },
      error: error => {
        this.errorMessage = apiErrorMessage(error, 'Unable to book this seat.');
        this.bookingSeat = null;
      }
    });
  }

  cancelSeatBooking(): void {
    this.pendingBooking = null;
    this.selectedProfile = null;
    this.profileMatches = [];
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

  private toLocalDateString(date: Date): string {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  }

  private loadResults(request: TripSearchRequest, offset: number): void {
    this.errorMessage = '';
    this.searching = true;
    this.results = [];
    this.tripService.getSpecified(request, offset, this.pageSize).subscribe({
      next: response => {
        this.results = response.content;
        this.offset = response.offset;
        this.totalItems = response.totalItems;
        this.searching = false;
        this.changeDetectorRef.markForCheck();
      },
      error: error => {
        this.errorMessage = apiErrorMessage(error, 'No matching trips were found.');
        this.searching = false;
        this.changeDetectorRef.markForCheck();
      }
    });
  }
}
