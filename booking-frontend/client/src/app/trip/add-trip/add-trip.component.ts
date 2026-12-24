import { ChangeDetectorRef, Component, inject, OnInit } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { EMPTY, forkJoin } from 'rxjs';
import { finalize, switchMap } from 'rxjs/operators';
import { Plane } from '../../shared/models/plane.model';
import { Location, TripRequest } from '../../shared/models/trip.model';
import { LocationService } from '../../shared/services/location.service';
import { PlaneService } from '../../shared/services/plane.service';
import { TripService } from '../../shared/services/trip.service';
import { apiErrorMessage } from '../../shared/utils/api-error';
import { localDateTimeInZoneToIso } from '../../shared/utils/date-time';

@Component({
  standalone: false,
  selector: 'app-add-trip',
  templateUrl: './add-trip.component.html',
  styleUrls: ['./add-trip.component.css']
})
export class AddTripComponent implements OnInit {
  private readonly tripService = inject(TripService);
  private readonly planeService = inject(PlaneService);
  private readonly locationService = inject(LocationService);
  private readonly router = inject(Router);
  private readonly formBuilder = inject(FormBuilder);
  private readonly changeDetectorRef = inject(ChangeDetectorRef);
  locations: Location[] = [];
  planes: Plane[] = [];
  errorMessage = '';
  loading = true;
  submitting = false;

  readonly tripForm = this.formBuilder.nonNullable.group({
    departureLocationId: ['', Validators.required],
    arrivalLocationId: ['', Validators.required],
    departureTimestamp: ['', Validators.required],
    arrivalTimestamp: ['', Validators.required],
    tripClass: ['ECONOMY' as 'ECONOMY' | 'BUSINESS', Validators.required],
    planeId: ['', Validators.required]
  });

  ngOnInit(): void {
    forkJoin({
      locations: this.locationService.findAllItems('city', 'asc'),
      planes: this.planeService.findAllItems()
    }).subscribe({
      next: ({ locations, planes }) => {
        this.locations = locations;
        this.planes = planes;
        this.loading = false;
        if (!this.locations.length) {
          this.errorMessage = 'No locations are available. Load locations before creating a trip.';
        } else if (!this.planes.length) {
          this.errorMessage = 'Add a plane before creating a trip.';
        }
        this.changeDetectorRef.markForCheck();
      },
      error: error => {
        this.errorMessage = apiErrorMessage(error, 'Unable to load locations and planes.');
        this.loading = false;
        this.changeDetectorRef.markForCheck();
      }
    });
  }

  getSeatCount(plane: Plane): number {
    return plane.numberOfRows * plane.numberOfColumns;
  }

  submit(): void {
    if (this.tripForm.invalid || this.submitting) {
      this.tripForm.markAllAsTouched();
      return;
    }

    const form = this.tripForm.getRawValue();
    const departureLocation = this.locations.find(location => location.id === form.departureLocationId);
    const arrivalLocation = this.locations.find(location => location.id === form.arrivalLocationId);
    if (!departureLocation || !arrivalLocation) {
      this.errorMessage = 'Choose valid departure and arrival locations.';
      return;
    }
    if (departureLocation.id === arrivalLocation.id) {
      this.errorMessage = 'Departure and arrival locations must be different.';
      return;
    }

    const departureTimestamp = localDateTimeInZoneToIso(
      form.departureTimestamp, departureLocation.timezone
    );
    const arrivalTimestamp = localDateTimeInZoneToIso(form.arrivalTimestamp, arrivalLocation.timezone);
    if (Date.parse(arrivalTimestamp) <= Date.parse(departureTimestamp)) {
      this.errorMessage = 'Arrival time must be after departure time.';
      return;
    }
    const request: TripRequest = {
      countryOfDeparture: departureLocation.country,
      cityOfDeparture: departureLocation.city,
      departureTimestamp,
      countryOfArrival: arrivalLocation.country,
      cityOfArrival: arrivalLocation.city,
      arrivalTimestamp,
      isOneway: true,
      tripClass: form.tripClass,
      planeId: form.planeId
    };

    this.errorMessage = '';
    this.submitting = true;
    this.tripService.hasOverlappingTrip(request).pipe(
      switchMap(hasOverlap => {
        if (hasOverlap) {
          this.errorMessage = 'This plane is already assigned to another trip during the selected time.';
          this.changeDetectorRef.markForCheck();
          return EMPTY;
        }
        return this.tripService.save(request);
      }),
      finalize(() => {
        this.submitting = false;
        this.changeDetectorRef.markForCheck();
      })
    ).subscribe({
      next: () => {
        void this.router.navigate(['/trip-list']);
      },
      error: error => {
        this.errorMessage = apiErrorMessage(error, 'Unable to create this trip.');
        this.changeDetectorRef.markForCheck();
      }
    });
  }
}
