import { ChangeDetectorRef, Component, inject, OnInit } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { Location, PassengerSeat, Trip, TripSearchRequest } from '../../shared/models/trip.model';
import { LocationService } from '../../shared/services/location.service';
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
  private readonly formBuilder = inject(FormBuilder);
  private readonly changeDetectorRef = inject(ChangeDetectorRef);
  locations: Location[] = [];
  results: Trip[] = [];
  errorMessage = '';
  infoMessage = '';
  loadingLocations = true;
  searching = false;
  bookingSeat: string | null = null;
  detailsTrip: Trip | null = null;
  pendingBooking: { trip: Trip; seat: PassengerSeat; replacesExistingSeat: boolean } | null = null;
  private currentRequest: TripSearchRequest | null = null;

  readonly searchForm = this.formBuilder.nonNullable.group({
    departureLocationId: ['', Validators.required],
    arrivalLocationId: ['', Validators.required],
    departureDate: ['', Validators.required],
    returningDate: [''],
    isOneway: [true],
    tripClass: ['ECONOMY' as 'ECONOMY' | 'BUSINESS', Validators.required]
  });

  ngOnInit(): void {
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
    if (this.searchForm.controls.isOneway.value) {
      returnControl.clearValidators();
      returnControl.setValue('');
      returnControl.disable();
    } else {
      returnControl.setValidators(Validators.required);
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

    if (!form.isOneway && form.returningDate <= form.departureDate) {
      this.errorMessage = 'Return departure date must be after the outbound departure date.';
      return;
    }

    const departureRange = localDateRangeInZoneToIso(form.departureDate, departureLocation.timezone);
    const arrivalRange = form.isOneway
      ? departureRange
      : localDateRangeInZoneToIso(form.returningDate, arrivalLocation.timezone);
    const request: TripSearchRequest = {
      countryOfDeparture: departureLocation.country,
      cityOfDeparture: departureLocation.city,
      departureTimestamp: departureRange.start,
      departureTimestampEndExclusive: departureRange.endExclusive,
      countryOfArrival: arrivalLocation.country,
      cityOfArrival: arrivalLocation.city,
      arrivalTimestamp: arrivalRange.start,
      arrivalTimestampEndExclusive: arrivalRange.endExclusive,
      isOneway: form.isOneway,
      tripClass: form.tripClass
    };

    this.currentRequest = request;
    this.infoMessage = '';
    this.loadResults(request);
  }

  bookSeat(trip: Trip, seat: PassengerSeat): void {
    const username = this.tokenStorage.getUsername();
    if (!username || !seat.isAvailable || this.bookingSeat) {
      return;
    }

    this.pendingBooking = {
      trip,
      seat,
      replacesExistingSeat: trip.passengers.some(passenger =>
        passenger.assignedProfileUsername === username)
    };
  }

  confirmSeatBooking(): void {
    const pendingBooking = this.pendingBooking;
    const username = this.tokenStorage.getUsername();
    if (!pendingBooking || !username || this.bookingSeat) {
      return;
    }

    this.errorMessage = '';
    this.infoMessage = '';
    this.bookingSeat = `${pendingBooking.trip.id}-${pendingBooking.seat.column}${pendingBooking.seat.row}`;
    this.pendingBooking = null;
    this.tripService.bookForProfile({
      tripId: pendingBooking.trip.id,
      profileId: username,
      column: pendingBooking.seat.column,
      row: pendingBooking.seat.row
    }).subscribe({
      next: () => {
        this.bookingSeat = null;
        this.infoMessage = `Seat ${pendingBooking.seat.column}${pendingBooking.seat.row} booked successfully.`;
        this.detailsTrip = null;
        if (this.currentRequest) {
          this.loadResults(this.currentRequest);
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

  private loadResults(request: TripSearchRequest): void {
    this.errorMessage = '';
    this.searching = true;
    this.results = [];
    this.tripService.getSpecified(request).subscribe({
      next: response => {
        this.results = response.ONEWAY ?? response.BI_DIRECTIONAL ?? [];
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
