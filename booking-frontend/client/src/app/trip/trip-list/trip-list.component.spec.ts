import { provideZonelessChangeDetection } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { Subject } from 'rxjs';
import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { PageableResponse } from '../../shared/models/pageable-response.model';
import { Trip, TripBookingRequest } from '../../shared/models/trip.model';
import { TokenStorage } from '../../shared/services/token.storage';
import { TripService } from '../../shared/services/trip.service';
import { TripListComponent } from './trip-list.component';

describe('TripListComponent', () => {
  let response: Subject<PageableResponse<Trip>>;
  let bookingResponse: Subject<void>;
  let bookingRequests: TripBookingRequest[];
  let fixture: ComponentFixture<TripListComponent>;

  beforeEach(() => {
    response = new Subject<PageableResponse<Trip>>();
    bookingResponse = new Subject<void>();
    bookingRequests = [];
    TestBed.configureTestingModule({
      declarations: [TripListComponent],
      imports: [CommonModule, RouterModule.forRoot([])],
      providers: [
        provideZonelessChangeDetection(),
        {
          provide: TripService,
          useValue: {
            findAll: () => response.asObservable(),
            bookForProfile: (booking: TripBookingRequest) => {
              bookingRequests.push(booking);
              return bookingResponse.asObservable();
            }
          }
        },
        { provide: TokenStorage, useValue: { getUsername: () => 'traveler' } }
      ]
    });

    fixture = TestBed.createComponent(TripListComponent);
    fixture.autoDetectChanges();
  });

  afterEach(() => TestBed.resetTestingModule());

  it('updates the page when trip data arrives asynchronously', async () => {
    expect(fixture.nativeElement.textContent).toContain('Loading trips...');

    response.next({
      offset: 0,
      size: 25,
      totalItems: 1,
      content: [{
        id: 'trip-1',
        countryOfDeparture: 'Country A',
        cityOfDeparture: 'City A',
        departureTimestamp: '2026-01-15T05:30:00.000Z',
        countryOfArrival: 'Country B',
        cityOfArrival: 'City B',
        arrivalTimestamp: '2026-01-15T08:30:00.000Z',
        passengers: [],
        plane: null
      }]
    });
    await fixture.whenStable();

    expect(fixture.nativeElement.textContent).toContain('City A, Country A to City B, Country B');
    expect(fixture.nativeElement.textContent).not.toContain('Loading trips...');
  });

  it('shows only the available seat count until Details opens seats in plane order', async () => {
    response.next({
      offset: 0,
      size: 25,
      totalItems: 1,
      content: [{
        id: 'trip-1',
        countryOfDeparture: 'Country A',
        cityOfDeparture: 'City A',
        departureTimestamp: '2026-01-15T05:30:00.000Z',
        countryOfArrival: 'Country B',
        cityOfArrival: 'City B',
        arrivalTimestamp: '2026-01-15T08:30:00.000Z',
        passengers: [
          { column: 'D', row: 2, isAvailable: true },
          { column: 'B', row: 1, isAvailable: true },
          { column: 'A', row: 1, isAvailable: true },
          { column: 'C', row: 1, isAvailable: false },
          { column: 'A', row: 2, isAvailable: true }
        ],
        plane: { id: 'plane-1', name: 'Plane A', numberOfRows: 10, numberOfColumns: 6 }
      }]
    });
    await fixture.whenStable();

    expect(fixture.nativeElement.textContent).toContain('Available seats: 4');
    expect(fixture.nativeElement.textContent).not.toContain('A1');

    const detailsButton = fixture.nativeElement.querySelector('article button') as HTMLButtonElement;
    detailsButton.click();
    await fixture.whenStable();

    const seatButtons = Array.from(fixture.nativeElement.querySelectorAll('.seat-grid button')) as HTMLButtonElement[];
    expect(seatButtons.map(button => button.textContent.trim())).toEqual(['A1', 'B1', 'C1', 'A2', 'D2']);
    expect(seatButtons[2].disabled).toBe(true);
    expect(seatButtons[2].getAttribute('aria-label')).toBe('Seat C1 unavailable');

    const seatGrid = fixture.nativeElement.querySelector('.seat-grid') as HTMLElement;
    expect(seatGrid.style.gridTemplateColumns).toBe('repeat(6, minmax(3rem, 1fr))');

    const trip = fixture.componentInstance.detailsTrip!;
    expect(fixture.componentInstance.seatGridColumnCount({
      ...trip,
      plane: { ...trip.plane!, numberOfColumns: 2 }
    })).toBe(2);
    expect(fixture.componentInstance.seatGridColumnCount({
      ...trip,
      plane: null
    })).toBe(4);

    seatButtons[0].click();
    await fixture.whenStable();
    expect(bookingRequests).toHaveLength(0);
    expect(fixture.nativeElement.textContent).toContain('Confirm seat booking');
    const confirmation = fixture.nativeElement.querySelector('[aria-label="Confirm seat booking"]') as HTMLButtonElement;
    confirmation.click();
    expect(bookingRequests).toEqual([{
      tripId: 'trip-1',
      profileId: 'traveler',
      column: 'A',
      row: 1
    }]);
    bookingResponse.next();
    const updatedTrip: Trip = {
      ...trip,
      passengers: trip.passengers.map(seat =>
        seat.column === 'A' && seat.row === 1
          ? { ...seat, isAvailable: false, assignedProfileUsername: 'traveler' }
          : seat
      )
    };
    response.next({ offset: 0, size: 25, totalItems: 1, content: [updatedTrip] });
    await fixture.whenStable();

    expect(fixture.nativeElement.querySelector('[role="dialog"]')).toBeNull();
    expect(fixture.nativeElement.textContent).toContain('Seat A1 booked successfully.');
  });
});
