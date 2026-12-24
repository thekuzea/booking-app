import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { TripService } from './trip.service';

describe('TripService', () => {
  let service: TripService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [TripService, provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(TripService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('requests trips using the backend page parameters', () => {
    service.findAll(2, 10).subscribe();

    const request = http.expectOne(
      request => request.url === 'http://localhost:8080/trips' &&
        request.params.get('offset') === '2' &&
        request.params.get('size') === '10'
    );
    expect(request.request.method).toBe('GET');
    request.flush({ offset: 2, size: 10, totalItems: 0, content: [] });
  });

  it('checks whether a plane is already assigned during the requested trip time', () => {
    const trip = {
      countryOfDeparture: 'Country A',
      cityOfDeparture: 'City A',
      departureTimestamp: '2026-01-15T05:30:00.000Z',
      countryOfArrival: 'Country B',
      cityOfArrival: 'City B',
      arrivalTimestamp: '2026-01-15T08:30:00.000Z',
      isOneway: true,
      tripClass: 'ECONOMY' as const,
      planeId: 'plane-1'
    };

    service.hasOverlappingTrip(trip).subscribe(overlap => expect(overlap).toBe(true));

    const request = http.expectOne('http://localhost:8080/trips/overlap');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual(trip);
    request.flush(true);
  });

  it('books one selected seat using the profile username', () => {
    const booking = {
      tripId: 'trip-1',
      profileId: 'traveler',
      column: 'B',
      row: 4
    };

    service.bookForProfile(booking).subscribe();

    const request = http.expectOne('http://localhost:8080/trips/book-for-profile');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual(booking);
    request.flush(null, { status: 202, statusText: 'Accepted' });
  });

  it('updates a trip using its id and the current trip request contract', () => {
    const trip = {
      countryOfDeparture: 'Country A',
      cityOfDeparture: 'City A',
      departureTimestamp: '2026-01-15T05:30:00.000Z',
      countryOfArrival: 'Country B',
      cityOfArrival: 'City B',
      arrivalTimestamp: '2026-01-15T08:30:00.000Z',
      isOneway: true,
      tripClass: 'ECONOMY' as const,
      planeId: 'plane-1'
    };

    service.update('trip-1', trip).subscribe();

    const request = http.expectOne('http://localhost:8080/trips/trip-1');
    expect(request.request.method).toBe('PUT');
    expect(request.request.body).toEqual(trip);
    request.flush({ id: 'trip-1' });
  });
});
