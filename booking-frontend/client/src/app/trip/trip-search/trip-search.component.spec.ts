import { provideZonelessChangeDetection } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule } from '@angular/forms';
import { Subject } from 'rxjs';
import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { Location } from '../../shared/models/trip.model';
import { LocationService } from '../../shared/services/location.service';
import { TokenStorage } from '../../shared/services/token.storage';
import { TripService } from '../../shared/services/trip.service';
import { TripSearchComponent } from './trip-search.component';

describe('TripSearchComponent', () => {
  let locations: Subject<Location[]>;
  let fixture: ComponentFixture<TripSearchComponent>;

  beforeEach(() => {
    locations = new Subject<Location[]>();
    TestBed.configureTestingModule({
      declarations: [TripSearchComponent],
      imports: [CommonModule, ReactiveFormsModule],
      providers: [
        provideZonelessChangeDetection(),
        { provide: LocationService, useValue: { findAllItems: () => locations.asObservable() } },
        { provide: TokenStorage, useValue: { getUsername: () => 'traveler' } },
        { provide: TripService, useValue: {} }
      ]
    });

    fixture = TestBed.createComponent(TripSearchComponent);
    fixture.autoDetectChanges();
  });

  afterEach(() => TestBed.resetTestingModule());

  it('renders locations when the asynchronous response arrives', async () => {
    expect(fixture.nativeElement.textContent).toContain('Loading locations...');

    locations.next([{ id: 'location-1', city: 'City A', country: 'Country A', timezone: 'UTC' }]);
    locations.complete();
    await fixture.whenStable();

    const locationSelects = fixture.nativeElement.querySelectorAll('select');
    expect(locationSelects[0].options.length).toBe(2);
    expect(locationSelects[1].options.length).toBe(2);
    expect(fixture.nativeElement.textContent).not.toContain('Loading locations...');
  });
});
