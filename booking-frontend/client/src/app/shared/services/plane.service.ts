import {Plane} from "../models/plane.model";
import {HttpClient} from "@angular/common/http";
import {Injectable} from "@angular/core";
import {Observable} from "rxjs";

@Injectable()
export class PlaneService {

  private static API_URL = "http://localhost:8080";
  private static SERVICE_URL: string = PlaneService.API_URL + "/planes/";

  constructor(private http: HttpClient) {
  }

  public findAll(): Observable<Plane[]> {
    return this.http.get<Plane[]>(PlaneService.SERVICE_URL);
  }

  public save(plane: Plane): Observable<Plane> {
    return this.http.post<Plane>(PlaneService.SERVICE_URL, plane)
  }
}
