import {Injectable} from '@angular/core';
import {HttpClient} from "@angular/common/http";
import {Observable} from "rxjs";
import {Profile} from "../models/profile.model";

@Injectable()
export class ProfileService {

  private static API_URL = "http://localhost:8080";
  private static SERVICE_URL: string = ProfileService.API_URL + "/profiles";

  constructor(private http: HttpClient) {
  }

  public save(profile: Profile): Observable<Profile> {
    return this.http.post<Profile>(ProfileService.SERVICE_URL + "/registration", profile)
  }
}
