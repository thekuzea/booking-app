import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import {
  Trip,
  TripBookingRequest,
  TripRequest,
  TripSearchRequest
} from '../models/trip.model';
import { PageableResponse } from "../models/pageable-response.model";

@Injectable({ providedIn: 'root' })
export class TripService {
  private readonly http = inject(HttpClient);

  public findAll(offset = 0, size = 25): Observable<PageableResponse<Trip>> {
    const params = new HttpParams().set('offset', offset).set('size', size);
    return this.http.get<PageableResponse<Trip>>(`${environment.apiUrl}/trips`, { params });
  }

  public getSpecified(trip: TripSearchRequest, offset = 0, size = 25): Observable<PageableResponse<Trip>> {
    const params = new HttpParams().set('offset', offset).set('size', size);
    return this.http.post<PageableResponse<Trip>>(`${environment.apiUrl}/trips/specified`, trip, { params });
  }

  public hasOverlappingTrip(trip: TripRequest): Observable<boolean> {
    return this.http.post<boolean>(`${environment.apiUrl}/trips/overlap`, trip);
  }

  public save(trip: TripRequest): Observable<Trip> {
    return this.http.post<Trip>(`${environment.apiUrl}/trips`, trip);
  }

  public update(id: string, trip: TripRequest): Observable<Trip> {
    return this.http.put<Trip>(`${environment.apiUrl}/trips/${encodeURIComponent(id)}`, trip);
  }

  public bookForProfile(booking: TripBookingRequest): Observable<void> {
    return this.http.post<void>(`${environment.apiUrl}/trips/book-for-profile`, booking);
  }
}
