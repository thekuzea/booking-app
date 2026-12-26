import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Profile, ProfileRegistration, ProfileSummary } from '../models/profile.model';

@Injectable({ providedIn: 'root' })
export class ProfileService {
  private readonly http = inject(HttpClient);

  public save(profile: ProfileRegistration): Observable<Profile> {
    return this.http.post<Profile>(`${environment.apiUrl}/profiles/registration`, profile);
  }

  public search(query: string): Observable<ProfileSummary[]> {
    const params = new HttpParams().set('query', query);
    return this.http.get<ProfileSummary[]>(`${environment.apiUrl}/profiles/search`, { params });
  }

  public promoteToAdmin(username: string): Observable<ProfileSummary> {
    return this.http.put<ProfileSummary>(
      `${environment.apiUrl}/profiles/${encodeURIComponent(username)}/admin`, {}
    );
  }

  public removeAdminRights(username: string): Observable<ProfileSummary> {
    return this.http.delete<ProfileSummary>(
      `${environment.apiUrl}/profiles/${encodeURIComponent(username)}/admin`
    );
  }
}
