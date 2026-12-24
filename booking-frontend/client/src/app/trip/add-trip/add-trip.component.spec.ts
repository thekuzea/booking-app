import { provideZonelessChangeDetection } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { Subject } from 'rxjs';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { Location } from '../../shared/models/trip.model';
import { Plane } from '../../shared/models/plane.model';
import { LocationService } from '../../shared/services/location.service';
import { PlaneService } from '../../shared/services/plane.service';
import { TripService } from '../../shared/services/trip.service';
import { AddTripComponent } from './add-trip.component';

describe('AddTripComponent', () => {
  let locations: Subject<Location[]>;
  let planes: Subject<Plane[]>;
  let overlapResponse: Subject<boolean>;
  let findLocations: ReturnType<typeof vi.fn>;
  let saveTrip: ReturnType<typeof vi.fn>;
  let fixture: ComponentFixture<AddTripComponent>;

  beforeEach(() => {
    locations = new Subject<Location[]>();
    planes = new Subject<Plane[]>();
    overlapResponse = new Subject<boolean>();
    findLocations = vi.fn(() => locations.asObservable());
    saveTrip = vi.fn();
    TestBed.configureTestingModule({
      declarations: [AddTripComponent],
      imports: [CommonModule, ReactiveFormsModule, RouterModule.forRoot([])],
      providers: [
        provideZonelessChangeDetection(),
        { provide: LocationService, useValue: { findAllItems: findLocations } },
        { provide: PlaneService, useValue: { findAllItems: () => planes.asObservable() } },
        {
          provide: TripService,
          useValue: { hasOverlappingTrip: () => overlapResponse.asObservable(), save: saveTrip }
        }
      ]
    });

    fixture = TestBed.createComponent(AddTripComponent);
    fixture.autoDetectChanges();
  });

  afterEach(() => TestBed.resetTestingModule());

  it('renders locations when the asynchronous response arrives', async () => {
    expect(fixture.nativeElement.textContent).toContain('Loading locations and planes...');
    expect(findLocations).toHaveBeenCalledWith('city', 'asc');

    locations.next([{ id: 'location-1', city: 'City A', country: 'Country A', timezone: 'UTC' }]);
    locations.complete();
    planes.next([{ id: 'plane-1', name: 'Plane A', numberOfRows: 10, numberOfColumns: 6 }]);
    planes.complete();
    await fixture.whenStable();

    const locationSelects = fixture.nativeElement.querySelectorAll('select');
    expect(locationSelects[0].options.length).toBe(2);
    expect(locationSelects[1].options.length).toBe(2);
    const planeSelect = fixture.nativeElement.querySelector('#planeId');
    expect(planeSelect.options[1].textContent).toContain('60 seats');
    expect(fixture.nativeElement.textContent).not.toContain('Loading locations and planes...');
  });

  it('rejects a trip when the backend reports an overlap for the selected plane', async () => {
    locations.next([
      { id: 'location-1', city: 'City A', country: 'Country A', timezone: 'UTC' },
      { id: 'location-2', city: 'City B', country: 'Country B', timezone: 'UTC' }
    ]);
    locations.complete();
    planes.next([{ id: 'plane-1', name: 'Plane A', numberOfRows: 10, numberOfColumns: 6 }]);
    planes.complete();
    await fixture.whenStable();

    fixture.componentInstance.tripForm.setValue({
      departureLocationId: 'location-1',
      arrivalLocationId: 'location-2',
      departureTimestamp: '2026-01-10T14:30',
      arrivalTimestamp: '2026-01-10T15:30',
      tripClass: 'ECONOMY',
      planeId: 'plane-1'
    });

    fixture.componentInstance.submit();
    expect(fixture.nativeElement.querySelector('[role="alert"]')).toBeNull();
    overlapResponse.next(true);
    await fixture.whenStable();

    expect(fixture.componentInstance.errorMessage).toContain('already assigned');
    expect(fixture.nativeElement.querySelector('[role="alert"]').textContent).toContain('already assigned');
    expect(saveTrip).not.toHaveBeenCalled();
  });
});
