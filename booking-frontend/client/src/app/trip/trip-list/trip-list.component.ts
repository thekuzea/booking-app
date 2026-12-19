import { ChangeDetectorRef, Component, inject, OnInit } from '@angular/core';
import { PassengerSeat, Trip } from '../../shared/models/trip.model';
import { TokenStorage } from '../../shared/services/token.storage';
import { TripService } from '../../shared/services/trip.service';
import { apiErrorMessage } from '../../shared/utils/api-error';

@Component({
  standalone: false,
  selector: 'app-trip-list',
  templateUrl: './trip-list.component.html',
  styleUrls: ['./trip-list.component.css']
})
export class TripListComponent implements OnInit {
  private readonly tripService = inject(TripService);
  private readonly tokenStorage = inject(TokenStorage);
  private readonly changeDetectorRef = inject(ChangeDetectorRef);
  readonly pageSize = 25;
  trips: Trip[] = [];
  offset = 0;
  totalItems = 0;
  errorMessage = '';
  infoMessage = '';
  loading = false;
  bookingSeat: string | null = null;

  get totalPages(): number {
    return this.totalItems ? Math.ceil(this.totalItems / this.pageSize) : 1;
  }

  ngOnInit(): void {
    this.loadPage();
  }

  loadPage(offset = this.offset): void {
    this.loading = true;
    this.errorMessage = '';
    this.tripService.findAll(offset, this.pageSize).subscribe({
      next: response => {
        this.trips = response.content;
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

  hasAvailableSeats(trip: Trip): boolean {
    return trip.passengers.some(seat => seat.isAvailable);
  }

  bookSeat(trip: Trip, seat: PassengerSeat): void {
    const username = this.tokenStorage.getUsername();
    if (!username || !seat.isAvailable || this.bookingSeat) {
      return;
    }

    this.errorMessage = '';
    this.infoMessage = '';
    this.bookingSeat = `${trip.id}-${seat.column}${seat.row}`;
    this.tripService.bookForProfile({
      tripId: trip.id,
      profileId: username,
      column: seat.column,
      row: seat.row
    }).subscribe({
      next: () => {
        this.bookingSeat = null;
        this.infoMessage = `Seat ${seat.column}${seat.row} booked successfully.`;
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
}
