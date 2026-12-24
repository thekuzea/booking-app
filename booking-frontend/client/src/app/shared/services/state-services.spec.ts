import { TestBed } from '@angular/core/testing';
import { firstValueFrom } from 'rxjs';
import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { DataService } from './data.service';
import { TokenStorage } from './token.storage';

describe('TokenStorage', () => {
  beforeEach(() => window.sessionStorage.clear());
  afterEach(() => window.sessionStorage.clear());

  it('stores and removes authentication data', () => {
    const storage = TestBed.inject(TokenStorage);
    expect(storage.isAuthenticated()).toBe(false);
    storage.saveToken('token-1', 'traveler');
    expect(storage.getToken()).toBe('token-1');
    expect(storage.getUsername()).toBe('traveler');
    expect(storage.isAuthenticated()).toBe(true);
    storage.signOut();
    expect(storage.getToken()).toBeNull();
    expect(storage.getUsername()).toBeNull();
  });
});

describe('DataService', () => {
  it('publishes the latest trip request', async () => {
    const service = TestBed.inject(DataService);
    const trip = {
      countryOfDeparture: 'A',
      cityOfDeparture: 'City A',
      departureTimestamp: '2026-01-15T05:30:00Z',
      countryOfArrival: 'B',
      cityOfArrival: 'City B',
      arrivalTimestamp: '2026-01-15T08:30:00Z',
      isOneway: true,
      tripClass: 'ECONOMY' as const
    };
    service.changeValue(trip);
    expect(await firstValueFrom(service.currentValue)).toEqual(trip);
  });
});
