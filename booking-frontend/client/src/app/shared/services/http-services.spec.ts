import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { AuthenticationService } from './authentication.service';
import { LocationService } from './location.service';
import { PlaneService } from './plane.service';
import { ProfileService } from './profile.service';

describe('frontend HTTP services', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        AuthenticationService,
        LocationService,
        PlaneService,
        ProfileService,
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    });
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('authenticates with username and password', () => {
    TestBed.inject(AuthenticationService).attemptAuth('traveler', 'secret').subscribe();
    const request = http.expectOne('http://localhost:8080/tokens/generate-token');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ username: 'traveler', password: 'secret' });
    request.flush({ token: 'token-1' });
  });

  it('registers a profile', () => {
    const profile = {
      username: 'traveler',
      firstName: 'Taylor',
      lastName: 'Traveler',
      email: 'taylor@example.com',
      password: 'secret',
      confirmPassword: 'secret',
      phoneNumber: '+1234567890'
    };
    TestBed.inject(ProfileService).save(profile).subscribe();
    const request = http.expectOne('http://localhost:8080/profiles/registration');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual(profile);
    request.flush({ ...profile, role: 'USER' });
  });

  it('searches profiles, promotes one to admin and removes the admin role', () => {
    const service = TestBed.inject(ProfileService);
    service.search('ada').subscribe();
    const searchRequest = http.expectOne(
      'http://localhost:8080/profiles/search?query=ada'
    );
    expect(searchRequest.request.method).toBe('GET');
    searchRequest.flush([]);

    service.promoteToAdmin('user/one').subscribe();
    const promoteRequest = http.expectOne(
      'http://localhost:8080/profiles/user%2Fone/admin'
    );
    expect(promoteRequest.request.method).toBe('PUT');
    promoteRequest.flush({
      username: 'user/one',
      firstName: 'Ada',
      lastName: 'Lovelace',
      role: 'ROLE_ADMIN'
    });

    service.removeAdminRights('user/one').subscribe();
    const removeAdminRequest = http.expectOne(
      'http://localhost:8080/profiles/user%2Fone/admin'
    );
    expect(removeAdminRequest.request.method).toBe('DELETE');
    removeAdminRequest.flush({
      username: 'user/one',
      firstName: 'Ada',
      lastName: 'Lovelace',
      role: 'ROLE_USER'
    });
  });

  it('loads locations with page parameters', () => {
    TestBed.inject(LocationService).findAll(2, 20).subscribe();
    const request = http.expectOne(
      item => item.url === 'http://localhost:8080/locations' &&
        item.params.get('offset') === '2' &&
        item.params.get('size') === '20' &&
        item.params.get('sortField') === 'city' &&
        item.params.get('sortOrder') === 'asc'
    );
    expect(request.request.method).toBe('GET');
    request.flush({ offset: 2, size: 20, totalItems: 0, content: [] });
  });

  it('loads all location pages', () => {
    let result: unknown[] = [];
    TestBed.inject(LocationService).findAllItems().subscribe(items => result = items);
    const first = http.expectOne(
      item => item.url === 'http://localhost:8080/locations' &&
        item.params.get('offset') === '0' &&
        item.params.get('sortField') === 'city' &&
        item.params.get('sortOrder') === 'asc'
    );
    first.flush({
      offset: 0,
      size: 100,
      totalItems: 101,
      content: [{ id: 'location-1', country: 'A', city: 'A', timezone: 'UTC' }]
    });
    const second = http.expectOne(
      item => item.url === 'http://localhost:8080/locations' &&
        item.params.get('offset') === '1' &&
        item.params.get('sortField') === 'city' &&
        item.params.get('sortOrder') === 'asc'
    );
    second.flush({
      offset: 1,
      size: 100,
      totalItems: 101,
      content: [{ id: 'location-2', country: 'B', city: 'B', timezone: 'UTC' }]
    });
    expect(result).toHaveLength(2);
  });

  it('loads and saves planes', () => {
    const planeService = TestBed.inject(PlaneService);
    planeService.findAll(3, 5).subscribe();
    const findRequest = http.expectOne(
      item => item.url === 'http://localhost:8080/planes' &&
        item.params.get('offset') === '3' &&
        item.params.get('size') === '5'
    );
    expect(findRequest.request.method).toBe('GET');
    findRequest.flush({ offset: 3, size: 5, totalItems: 0, content: [] });

    planeService.save({ name: 'Plane A', numberOfRows: 10, numberOfColumns: 6 }).subscribe();
    const saveRequest = http.expectOne('http://localhost:8080/planes');
    expect(saveRequest.request.method).toBe('POST');
    expect(saveRequest.request.body).toEqual({
      name: 'Plane A',
      numberOfRows: 10,
      numberOfColumns: 6
    });
    saveRequest.flush({ id: 'plane-1', name: 'Plane A', numberOfRows: 10, numberOfColumns: 6 });
  });
});
