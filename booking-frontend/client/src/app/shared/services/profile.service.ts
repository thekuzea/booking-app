import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Profile, ProfileRegistration } from '../models/profile.model';

@Injectable({ providedIn: 'root' })
export class ProfileService {
  private readonly http = inject(HttpClient);

  public save(profile: ProfileRegistration): Observable<Profile> {
    return this.http.post<Profile>(`${environment.apiUrl}/profiles/registration`, profile);
  }
}
