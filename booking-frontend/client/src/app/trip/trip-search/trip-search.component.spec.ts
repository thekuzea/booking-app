import { provideZonelessChangeDetection } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule } from '@angular/forms';
import { Subject } from 'rxjs';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { Location, Trip, TripBookingRequest } from '../../shared/models/trip.model';
import { LocationService } from '../../shared/services/location.service';
import { TokenStorage } from '../../shared/services/token.storage';
import { TripService } from '../../shared/services/trip.service';
import { TripSearchComponent } from './trip-search.component';

describe('TripSearchComponent', () => {
  let locations: Subject<Location[]>;
  let bookingResponse: Subject<void>;
  let bookingRequests: TripBookingRequest[];
  let findLocations: ReturnType<typeof vi.fn>;
  let fixture: ComponentFixture<TripSearchComponent>;

  beforeEach(() => {
    locations = new Subject<Location[]>();
    bookingResponse = new Subject<void>();
    bookingRequests = [];
    findLocations = vi.fn(() => locations.asObservable());
    TestBed.configureTestingModule({
      declarations: [TripSearchComponent],
      imports: [CommonModule, ReactiveFormsModule],
      providers: [
        provideZonelessChangeDetection(),
        { provide: LocationService, useValue: { findAllItems: findLocations } },
        { provide: TokenStorage, useValue: { getUsername: () => 'traveler' } },
        {
          provide: TripService,
          useValue: {
            bookForProfile: (booking: TripBookingRequest) => {
              bookingRequests.push(booking);
              return bookingResponse.asObservable();
            }
          }
        }
      ]
    });

    fixture = TestBed.createComponent(TripSearchComponent);
    fixture.autoDetectChanges();
  });

  afterEach(() => TestBed.resetTestingModule());

  it('renders locations when the asynchronous response arrives', async () => {
    expect(fixture.nativeElement.textContent).toContain('Loading locations...');
    expect(findLocations).toHaveBeenCalledWith('city', 'asc');

    locations.next([{ id: 'location-1', city: 'City A', country: 'Country A', timezone: 'UTC' }]);
    locations.complete();
    await fixture.whenStable();

    const locationSelects = fixture.nativeElement.querySelectorAll('select');
    expect(locationSelects[0].options.length).toBe(2);
    expect(locationSelects[1].options.length).toBe(2);
    expect(fixture.nativeElement.textContent).not.toContain('Loading locations...');
  });

  it('requires confirmation before booking and lets the user cancel', async () => {
    const trip: Trip = {
      id: 'trip-1',
      countryOfDeparture: 'Country A',
      cityOfDeparture: 'City A',
      departureTimestamp: '2026-01-15T05:30:00.000Z',
      countryOfArrival: 'Country B',
      cityOfArrival: 'City B',
      arrivalTimestamp: '2026-01-15T08:30:00.000Z',
      passengers: [
        { column: 'A', row: 1, isAvailable: false, assignedProfileUsername: 'traveler' },
        { column: 'B', row: 1, isAvailable: true }
      ],
      plane: null
    };
    fixture.componentInstance.results = [trip];
    fixture.componentInstance.bookSeat(trip, trip.passengers[1]);

    expect(bookingRequests).toHaveLength(0);
    expect(fixture.componentInstance.pendingBooking?.replacesExistingSeat).toBe(true);

    fixture.componentInstance.cancelSeatBooking();
    expect(fixture.componentInstance.pendingBooking).toBeNull();
    expect(bookingRequests).toHaveLength(0);

    fixture.componentInstance.bookSeat(trip, trip.passengers[1]);
    fixture.componentInstance.confirmSeatBooking();

    expect(bookingRequests).toEqual([{
      tripId: 'trip-1',
      profileId: 'traveler',
      column: 'B',
      row: 1
    }]);
  });
});
