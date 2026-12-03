// Orthodox Pascha, ported exactly from OrthodoxCalendar.pascha() in
// src/main/java/com/orthodoxcraft/calendar/OrthodoxCalendar.java (Meeus' Julian algorithm + 13 days).

/** Years the algorithm is valid for: the Julian calendar runs 13 days behind only in this range. */
export const PASCHA_YEARS = { from: 1900, to: 2099 } as const;
const JULIAN_OFFSET_DAYS = 13;
const DAY_MS = 86_400_000;

/** Pascha as a UTC midnight Date (civil calendar). */
export function pascha(year: number): Date {
  const a = year % 4;
  const b = year % 7;
  const c = year % 19;
  const d = (19 * c + 15) % 30;
  const e = (2 * a + 4 * b - d + 34) % 7;
  const month = Math.floor((d + e + 114) / 31);
  const day = ((d + e + 114) % 31) + 1;
  return new Date(Date.UTC(year, month - 1, day + JULIAN_OFFSET_DAYS));
}

export const addDays = (date: Date, days: number) => new Date(date.getTime() + days * DAY_MS);

/** "2026-04-12" */
export const isoDate = (date: Date) => date.toISOString().slice(0, 10);

/** The next Pascha on or after `from` (today by default, i.e. build time). */
export function nextPascha(from: Date = new Date()): Date {
  const today = Date.UTC(from.getUTCFullYear(), from.getUTCMonth(), from.getUTCDate());
  const year = from.getUTCFullYear();
  const p = pascha(year);
  return p.getTime() >= today ? p : pascha(year + 1);
}

/** Pascha the calendar page shows dates for; fixed when the site is built. */
export const shownPascha = nextPascha();
export const shownYear = shownPascha.getUTCFullYear();
