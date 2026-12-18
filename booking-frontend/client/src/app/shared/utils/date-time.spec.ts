import { describe, expect, it } from 'vitest';
import { localDateTimeInZoneToIso } from './date-time';

describe('localDateTimeInZoneToIso', () => {
  it('converts the selected location time to a UTC timestamp', () => {
    expect(localDateTimeInZoneToIso('2026-01-15T12:30', 'Asia/Jakarta'))
      .toBe('2026-01-15T05:30:00.000Z');
  });

  it('accounts for daylight saving time in the selected location', () => {
    expect(localDateTimeInZoneToIso('2026-07-15T12:30', 'America/New_York'))
      .toBe('2026-07-15T16:30:00.000Z');
  });
});
