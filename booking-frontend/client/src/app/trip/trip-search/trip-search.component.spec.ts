import { provideZonelessChangeDetection } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule } from '@angular/forms';
import { MatNativeDateModule } from '@angular/material/core';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { of, Subject } from 'rxjs';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { PageableResponse } from '../../shared/models/pageable-response.model';
import { Location, Trip, TripBookingRequest } from '../../shared/models/trip.model';
import { LocationService } from '../../shared/services/location.service';
import { ProfileService } from '../../shared/services/profile.service';
import { TokenStorage } from '../../shared/services/token.storage';
import { TripService } from '../../shared/services/trip.service';
import { TripSearchComponent } from './trip-search.component';

describe('TripSearchComponent', () => {
  let locations: Subject<Location[]>;
  let bookingResponse: Subject<void>;
  let bookingRequests: TripBookingRequest[];
  let findLocations: ReturnType<typeof vi.fn>;
  let searchTrips: ReturnType<typeof vi.fn>;
  let fixture: ComponentFixture<TripSearchComponent>;

  beforeEach(() => {
    locations = new Subject<Location[]>();
    bookingResponse = new Subject<void>();
    bookingRequests = [];
    findLocations = vi.fn(() => locations.asObservable());
    searchTrips = vi.fn(() => of({ offset: 0, size: 25, totalItems: 0, content: [] }));
    TestBed.configureTestingModule({
      declarations: [TripSearchComponent],
      imports: [
        CommonModule,
        ReactiveFormsModule,
        MatDatepickerModule,
        MatNativeDateModule,
        MatFormFieldModule,
        MatInputModule
      ],
      providers: [
        provideZonelessChangeDetection(),
        { provide: LocationService, useValue: { findAllItems: findLocations } },
        { provide: TokenStorage, useValue: { getUsername: () => 'traveler', isAdmin: () => false } },
        { provide: ProfileService, useValue: { search: () => of([]) } },
        {
          provide: TripService,
          useValue: {
            bookForProfile: (booking: TripBookingRequest) => {
              bookingRequests.push(booking);
              return bookingResponse.asObservable();
            },
            getSpecified: searchTrips
          }
        }
      ]
    });

    fixture = TestBed.createComponent(TripSearchComponent);
    fixture.autoDetectChanges();
  });

  afterEach(() => TestBed.resetTestingModule());

  it('requires journey type and locations but leaves dates and class optional', () => {
    const form = fixture.componentInstance.searchForm;
    form.patchValue({ departureLocationId: 'location-1', arrivalLocationId: 'location-2' });

    expect(form.controls.departureDate.valid).toBe(true);
    expect(form.controls.returningDate.errors).toBeNull();
    expect(form.controls.returningDate.disabled).toBe(true);
    expect(form.controls.tripClass.valid).toBe(true);
    expect(form.controls.isOneway.valid).toBe(false);

    form.controls.isOneway.setValue(true);
    expect(form.controls.isOneway.valid).toBe(true);
    expect(form.valid).toBe(true);
  });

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

  it('searches all trips within the selected departure date', async () => {
    locations.next([
      { id: 'location-1', city: 'City A', country: 'Country A', timezone: 'America/New_York' },
      { id: 'location-2', city: 'City B', country: 'Country B', timezone: 'Asia/Tokyo' }
    ]);
    fixture.componentInstance.searchForm.patchValue({
      departureLocationId: 'location-1',
      arrivalLocationId: 'location-2',
      departureDate: new Date(2026, 2, 8),
      isOneway: true,
      tripClass: 'ECONOMY'
    });

    fixture.componentInstance.submit();

    expect(searchTrips).toHaveBeenCalledWith({
      countryOfDeparture: 'Country A',
      cityOfDeparture: 'City A',
      departureTimestamp: '2026-03-08T05:00:00.000Z',
      departureTimestampEndExclusive: '2026-03-09T04:00:00.000Z',
      countryOfArrival: 'Country B',
      cityOfArrival: 'City B',
      isOneway: true,
      tripClass: 'ECONOMY'
    }, 0, 25);
  });

  it('submits a search with only journey type and locations', () => {
    locations.next([
      { id: 'location-1', city: 'City A', country: 'Country A', timezone: 'UTC' },
      { id: 'location-2', city: 'City B', country: 'Country B', timezone: 'UTC' }
    ]);
    fixture.componentInstance.searchForm.patchValue({
      departureLocationId: 'location-1',
      arrivalLocationId: 'location-2',
      isOneway: true
    });

    fixture.componentInstance.submit();

    expect(searchTrips).toHaveBeenCalledWith({
      countryOfDeparture: 'Country A',
      cityOfDeparture: 'City A',
      countryOfArrival: 'Country B',
      cityOfArrival: 'City B',
      isOneway: true
    }, 0, 25);
  });

  it('loads the next page of pageable search results', () => {
    searchTrips.mockReturnValue(of({ offset: 0, size: 25, totalItems: 26, content: [] }));
    locations.next([
      { id: 'location-1', city: 'City A', country: 'Country A', timezone: 'UTC' },
      { id: 'location-2', city: 'City B', country: 'Country B', timezone: 'UTC' }
    ]);
    fixture.componentInstance.searchForm.patchValue({
      departureLocationId: 'location-1',
      arrivalLocationId: 'location-2',
      isOneway: true
    });

    fixture.componentInstance.submit();
    fixture.componentInstance.nextPage();

    expect(searchTrips).toHaveBeenNthCalledWith(1, expect.any(Object), 0, 25);
    expect(searchTrips).toHaveBeenNthCalledWith(2, expect.any(Object), 1, 25);
  });

  it('renders results when the asynchronous search response arrives', async () => {
    const response = new Subject<PageableResponse<Trip>>();
    searchTrips.mockReturnValue(response.asObservable());
    locations.next([
      { id: 'location-1', city: 'City A', country: 'Country A', timezone: 'UTC' },
      { id: 'location-2', city: 'City B', country: 'Country B', timezone: 'UTC' }
    ]);
    fixture.componentInstance.searchForm.patchValue({
      departureLocationId: 'location-1',
      arrivalLocationId: 'location-2',
      departureDate: new Date(2026, 0, 15),
      isOneway: true,
      tripClass: 'ECONOMY'
    });

    fixture.componentInstance.submit();
    expect(fixture.nativeElement.textContent).not.toContain('City A, Country A to City B, Country B');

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
    expect(fixture.nativeElement.textContent).toContain('Available seats: 0');
  });

  it('shows the available seat count before opening seats in plane order', async () => {
    const trip: Trip = {
      id: 'trip-1',
      countryOfDeparture: 'Country A',
      cityOfDeparture: 'City A',
      departureTimestamp: '2026-01-15T05:30:00.000Z',
      countryOfArrival: 'Country B',
      cityOfArrival: 'City B',
      arrivalTimestamp: '2026-01-15T08:30:00.000Z',
      passengers: [
        { column: 'B', row: 2, isAvailable: true },
        { column: 'C', row: 1, isAvailable: false },
        { column: 'A', row: 1, isAvailable: true }
      ],
      plane: { id: 'plane-1', name: 'Plane A', numberOfRows: 10, numberOfColumns: 6 }
    };
    searchTrips.mockReturnValue(of({ offset: 0, size: 25, totalItems: 1, content: [trip] }));
    locations.next([
      { id: 'location-1', city: 'City A', country: 'Country A', timezone: 'UTC' },
      { id: 'location-2', city: 'City B', country: 'Country B', timezone: 'UTC' }
    ]);
    fixture.componentInstance.searchForm.patchValue({
      departureLocationId: 'location-1',
      arrivalLocationId: 'location-2',
      departureDate: new Date(2026, 0, 15),
      isOneway: true,
      tripClass: 'ECONOMY'
    });
    fixture.componentInstance.submit();
    fixture.detectChanges();
    await fixture.whenStable();

    expect(fixture.nativeElement.textContent).toContain('Available seats: 2');
    expect(fixture.nativeElement.querySelector('.seat-grid')).toBeNull();
    expect(fixture.nativeElement.textContent).not.toContain('A1');

    const detailsButton = fixture.nativeElement.querySelector('article button') as HTMLButtonElement;
    detailsButton.click();
    await fixture.whenStable();

    const seatButtons = Array.from(fixture.nativeElement.querySelectorAll('.seat-grid button')) as HTMLButtonElement[];
    expect(seatButtons.map(button => button.textContent.trim())).toEqual(['A1', 'C1', 'B2']);
    expect(seatButtons[1].disabled).toBe(true);
    const seatGrid = fixture.nativeElement.querySelector('.seat-grid') as HTMLElement;
    expect(seatGrid.style.gridTemplateRows).toBe('repeat(6, 2.75rem)');
    expect(seatGrid.style.gridAutoColumns).toBe('2.75rem');
  });
});
