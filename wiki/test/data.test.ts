import { describe, expect, it } from 'vitest';
import { commands, usageBlock, usagesFor } from '../src/data/commands';
import { adminPermission, describeFoods } from '../src/data/plugin';
import { PASCHA_YEARS, isoDate, nextPascha, pascha } from '../src/data/pascha';
import { dateRange } from '../src/kit';

describe('pascha (port of OrthodoxCalendar.pascha)', () => {
  it.each([
    [2024, '2024-05-05'],
    [2025, '2025-04-20'],
    [2026, '2026-04-12'],
    [2027, '2027-05-02'],
    [2028, '2028-04-16'],
  ])('%i -> %s', (year, expected) => {
    expect(isoDate(pascha(year))).toBe(expected);
  });

  it('covers the documented range', () => {
    expect(PASCHA_YEARS).toEqual({ from: 1900, to: 2099 });
  });

  it('picks the next Pascha on or after a date', () => {
    expect(isoDate(nextPascha(new Date(Date.UTC(2026, 11, 2))))).toBe('2027-05-02');
    expect(isoDate(nextPascha(new Date(Date.UTC(2026, 3, 12))))).toBe('2026-04-12');
    expect(isoDate(nextPascha(new Date(Date.UTC(2026, 3, 13))))).toBe('2027-05-02');
  });

  it('formats date ranges', () => {
    const d = (m: number, day: number) => new Date(Date.UTC(2027, m - 1, day));
    expect(dateRange(d(2, 21), d(2, 27))).toBe('21–27 Feb');
    expect(dateRange(d(3, 15), d(4, 23))).toBe('15 Mar – 23 Apr');
    expect(dateRange(d(4, 24), d(4, 24))).toBe('24 Apr');
  });
});

describe('commands', () => {
  it('have unique names', () => {
    expect(new Set(commands.map((c) => c.name)).size).toBe(commands.length);
  });

  it('list what the admin permission allows', () => {
    expect(usagesFor(adminPermission)).toEqual(['/virtue set <player> <score>', '/oc reload', '/oc version', '/oc priest', '/oc priest remove']);
  });

  it('align usage lines', () => {
    expect(usageBlock('virtue').split('\n')[0]).toBe('/virtue                       your own score');
  });
});

describe('describeFoods', () => {
  it('merges raw and cooked pairs', () => {
    expect(describeFoods(['COD', 'COOKED_COD', 'SALMON', 'COOKED_SALMON', 'PUFFERFISH'])).toBe('Raw and cooked cod and salmon, pufferfish');
    expect(describeFoods(['MILK_BUCKET', 'PUMPKIN_PIE'])).toBe('Milk bucket, pumpkin pie');
  });
});
