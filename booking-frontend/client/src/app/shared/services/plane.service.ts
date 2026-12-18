import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Plane, PlaneRequest } from '../models/plane.model';
import { PageableResponse } from "../models/pageable-response.model";
import { fetchAllPages } from '../utils/pagination';

@Injectable({ providedIn: 'root' })
export class PlaneService {
  private readonly http = inject(HttpClient);

  public findAll(offset = 0, size = 25): Observable<PageableResponse<Plane>> {
    const params = new HttpParams().set('offset', offset).set('size', size);
    return this.http.get<PageableResponse<Plane>>(`${environment.apiUrl}/planes`, { params });
  }

  public findAllItems(): Observable<Plane[]> {
    return fetchAllPages((offset, size) => this.findAll(offset, size));
  }

  public save(plane: PlaneRequest): Observable<Plane> {
    return this.http.post<Plane>(`${environment.apiUrl}/planes`, plane);
  }
}
