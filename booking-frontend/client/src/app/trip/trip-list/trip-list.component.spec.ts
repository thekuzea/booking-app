import { provideZonelessChangeDetection } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { of, Subject } from 'rxjs';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { PageableResponse } from '../../shared/models/pageable-response.model';
import { Trip, TripBookingRequest } from '../../shared/models/trip.model';
import { ProfileSummary } from '../../shared/models/profile.model';
import { TokenStorage } from '../../shared/services/token.storage';
import { ProfileService } from '../../shared/services/profile.service';
import { TripService } from '../../shared/services/trip.service';
import { TripListComponent } from './trip-list.component';

describe('TripListComponent', () => {
  let response: Subject<PageableResponse<Trip>>;
  let bookingResponse: Subject<void>;
  let bookingRequests: TripBookingRequest[];
  let searchProfiles: ReturnType<typeof vi.fn>;
  let username: string;
  let adminMode: boolean;
  let fixture: ComponentFixture<TripListComponent>;

  beforeEach(() => {
    response = new Subject<PageableResponse<Trip>>();
    bookingResponse = new Subject<void>();
    bookingRequests = [];
    username = 'traveler';
    adminMode = false;
    searchProfiles = vi.fn(() => of([] as ProfileSummary[]));
    TestBed.configureTestingModule({
      declarations: [TripListComponent],
      imports: [CommonModule, ReactiveFormsModule, RouterModule.forRoot([])],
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
        { provide: TokenStorage, useValue: { getUsername: () => username, isAdmin: () => adminMode } },
        { provide: ProfileService, useValue: { search: searchProfiles } }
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

  it('lets admins choose another user after a two-second debounced search', async () => {
    adminMode = true;
    username = 'admin';
    searchProfiles.mockReturnValue(of([
      { username: 'admin', firstName: 'A', lastName: 'Admin', role: 'ROLE_ADMIN' },
      { username: 'traveler', firstName: 'Taylor', lastName: 'Traveler', role: 'ROLE_USER' }
    ]));
    const trip: Trip = {
      id: 'trip-1',
      countryOfDeparture: 'Country A',
      cityOfDeparture: 'City A',
      departureTimestamp: '2026-01-15T05:30:00.000Z',
      countryOfArrival: 'Country B',
      cityOfArrival: 'City B',
      arrivalTimestamp: '2026-01-15T08:30:00.000Z',
      passengers: [{ column: 'A', row: 1, isAvailable: true }],
      plane: null
    };
    response.next({ offset: 0, size: 25, totalItems: 1, content: [trip] });
    const component = fixture.componentInstance;
    component.bookSeat(trip, trip.passengers[0]);
    vi.useFakeTimers();
    try {
      component.profileSearch.setValue('traveler');
      await vi.advanceTimersByTimeAsync(1999);
      expect(searchProfiles).not.toHaveBeenCalled();
      await vi.advanceTimersByTimeAsync(1);
      expect(searchProfiles).toHaveBeenCalledWith('traveler');
      expect(component.profileMatches.map(profile => profile.username)).toEqual(['traveler']);

      component.selectProfile(component.profileMatches[0]);
      component.confirmSeatBooking();
      expect(bookingRequests).toEqual([{
        tripId: 'trip-1',
        profileId: 'traveler',
        column: 'A',
        row: 1
      }]);
    } finally {
      vi.useRealTimers();
    }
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
    expect(seatGrid.style.gridTemplateRows).toBe('repeat(6, 2.75rem)');
    expect(seatGrid.style.gridAutoColumns).toBe('2.75rem');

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
