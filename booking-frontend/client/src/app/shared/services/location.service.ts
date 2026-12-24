import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Location } from '../models/trip.model';
import { PageableResponse } from "../models/pageable-response.model";
import { fetchAllPages } from '../utils/pagination';

@Injectable({ providedIn: 'root' })
export class LocationService {
  private readonly http = inject(HttpClient);

  findAll(offset = 0, size = 100, sortField = 'city', sortOrder = 'asc'):
    Observable<PageableResponse<Location>> {
    const params = new HttpParams()
      .set('offset', offset)
      .set('size', size)
      .set('sortField', sortField)
      .set('sortOrder', sortOrder);
    return this.http.get<PageableResponse<Location>>(`${environment.apiUrl}/locations`, { params });
  }

  findAllItems(sortField = 'city', sortOrder = 'asc'): Observable<Location[]> {
    return fetchAllPages((offset, size) => this.findAll(offset, size, sortField, sortOrder));
  }
}
