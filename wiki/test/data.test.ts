import { describe, expect, it } from 'vitest';
import { readFileSync, readdirSync } from 'node:fs';
import { calendar, fastLevel } from '../src/data/calendar';
import { commands, usageBlock, usagesFor } from '../src/data/commands';
import { PASCHAL_PATTERNS, PASCHAL_PHRASES, PRAY_EFFECT } from '../src/data/constants';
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

describe('generated/calendar.json (exported from OrthodoxCalendar)', () => {
  it('matches the Pascha port for every year', () => {
    expect(PASCHA_YEARS).toEqual({ from: calendar.pascha.from, to: calendar.pascha.to });
    for (const [year, date] of Object.entries(calendar.pascha.dates)) expect(isoDate(pascha(Number(year))), year).toBe(date);
  });

  it('names a fast level the wiki knows for every rule', () => {
    const keys = [
      ...calendar.movable.flatMap((m) => Object.values(m.fast)),
      ...calendar.fixed.flatMap((f) => Object.values(f.fast)),
      ...calendar.fixedExceptions.map((e) => e.fast),
      ...calendar.weekly.map((w) => w.fast),
    ];
    for (const k of keys) expect(k === 'none' || fastLevel(k!) !== null, k).toBe(true);
  });
});

describe('generated/constants.json (exported from Java constants)', () => {
  /** Top-level alternatives of a regex source: "a|(b|c) d|e" -> ["a", "(b|c) d", "e"]. */
  const alternatives = (source: string) => {
    const out = [''];
    let depth = 0;
    for (const ch of source) {
      if (ch === '(' || ch === '[') depth++;
      if (ch === ')' || ch === ']') depth--;
      if (ch === '|' && depth === 0) out.push('');
      else out[out.length - 1] += ch;
    }
    return out.map((a) => new RegExp(a, 'iu'));
  };

  it.each(['greeting', 'reply'] as const)('lists every accepted Paschal %s, and only accepted ones', (kind) => {
    const phrases = PASCHAL_PHRASES.flatMap((p) => p[kind]);
    for (const phrase of phrases) expect(PASCHAL_PATTERNS[kind].test(phrase), phrase).toBe(true);
    for (const alt of alternatives(PASCHAL_PATTERNS[kind].source)) expect(phrases.some((p) => alt.test(p)), String(alt)).toBe(true);
  });

  it('names the prayer effect', () => {
    expect(PRAY_EFFECT.name).toBe('Regeneration I');
  });
});

describe('kit', () => {
  it('imports nothing from data/ or content/', () => {
    const dir = new URL('../src/kit/', import.meta.url);
    for (const file of readdirSync(dir)) {
      expect(readFileSync(new URL(file, dir), 'utf8'), file).not.toMatch(/from ['"]\.\.\/(data|content)(\/|['"])/);
    }
  });
});
