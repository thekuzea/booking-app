import { provideZonelessChangeDetection } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { Subject } from 'rxjs';
import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { Location } from '../../shared/models/trip.model';
import { Plane } from '../../shared/models/plane.model';
import { LocationService } from '../../shared/services/location.service';
import { PlaneService } from '../../shared/services/plane.service';
import { TripService } from '../../shared/services/trip.service';
import { AddTripComponent } from './add-trip.component';

describe('AddTripComponent', () => {
  let locations: Subject<Location[]>;
  let planes: Subject<Plane[]>;
  let fixture: ComponentFixture<AddTripComponent>;

  beforeEach(() => {
    locations = new Subject<Location[]>();
    planes = new Subject<Plane[]>();
    TestBed.configureTestingModule({
      declarations: [AddTripComponent],
      imports: [CommonModule, ReactiveFormsModule, RouterModule.forRoot([])],
      providers: [
        provideZonelessChangeDetection(),
        { provide: LocationService, useValue: { findAllItems: () => locations.asObservable() } },
        { provide: PlaneService, useValue: { findAllItems: () => planes.asObservable() } },
        { provide: TripService, useValue: {} }
      ]
    });

    fixture = TestBed.createComponent(AddTripComponent);
    fixture.autoDetectChanges();
  });

  afterEach(() => TestBed.resetTestingModule());

  it('renders locations when the asynchronous response arrives', async () => {
    expect(fixture.nativeElement.textContent).toContain('Loading locations and planes...');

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
});
