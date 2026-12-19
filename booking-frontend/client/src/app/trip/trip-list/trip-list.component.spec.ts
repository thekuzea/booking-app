import { provideZonelessChangeDetection } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { Subject } from 'rxjs';
import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { PageableResponse } from '../../shared/models/pageable-response.model';
import { Trip } from '../../shared/models/trip.model';
import { TokenStorage } from '../../shared/services/token.storage';
import { TripService } from '../../shared/services/trip.service';
import { TripListComponent } from './trip-list.component';

describe('TripListComponent', () => {
  let response: Subject<PageableResponse<Trip>>;
  let fixture: ComponentFixture<TripListComponent>;

  beforeEach(() => {
    response = new Subject<PageableResponse<Trip>>();
    TestBed.configureTestingModule({
      declarations: [TripListComponent],
      imports: [CommonModule, RouterModule.forRoot([])],
      providers: [
        provideZonelessChangeDetection(),
        { provide: TripService, useValue: { findAll: () => response.asObservable() } },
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
});
