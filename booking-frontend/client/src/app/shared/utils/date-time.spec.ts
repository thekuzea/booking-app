import { describe, expect, it } from 'vitest';
import { localDateRangeInZoneToIso, localDateTimeInZoneToIso } from './date-time';

describe('localDateTimeInZoneToIso', () => {
  it('converts the selected location time to a UTC timestamp', () => {
    expect(localDateTimeInZoneToIso('2026-01-15T12:30', 'Asia/Jakarta'))
      .toBe('2026-01-15T05:30:00.000Z');
  });

  describe('localDateRangeInZoneToIso', () => {
    it('creates an exclusive end at the next local midnight across daylight-saving changes', () => {
      expect(localDateRangeInZoneToIso('2026-03-08', 'America/New_York')).toEqual({
        start: '2026-03-08T05:00:00.000Z',
        endExclusive: '2026-03-09T04:00:00.000Z'
      });
    });
  });

  it('accounts for daylight saving time in the selected location', () => {
    expect(localDateTimeInZoneToIso('2026-07-15T12:30', 'America/New_York'))
      .toBe('2026-07-15T16:30:00.000Z');
  });
});
