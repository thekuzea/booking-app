import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';
import { TripRequest } from '../models/trip.model';

@Injectable({ providedIn: 'root' })
export class DataService {
  private readonly value = new BehaviorSubject<TripRequest | null>(null);
  readonly currentValue = this.value.asObservable();

  changeValue(trip: TripRequest): void {
    this.value.next(trip);
  }
}
