// Formatting helpers so numbers and dates look the same on every page.

const MONTHS = ['January', 'February', 'March', 'April', 'May', 'June', 'July', 'August', 'September', 'October', 'November', 'December'];

/** -10 -> "−10" (true minus sign) */
export function num(n: number): string {
  return n < 0 ? `−${Math.abs(n)}` : String(n);
}

/** 2 -> "+2", -10 -> "−10" */
export function signed(n: number): string {
  return n > 0 ? `+${n}` : num(n);
}

/** Seconds as text. short: "60 s", "5 min", "1 hour". long: "60 seconds", "5 minutes", "1 hour". */
export function duration(seconds: number, style: 'short' | 'long' = 'short'): string {
  const plural = (n: number, word: string) => `${n} ${word}${n === 1 ? '' : 's'}`;
  if (seconds >= 86400 && seconds % 86400 === 0) return plural(seconds / 86400, 'day');
  if (seconds >= 3600 && seconds % 3600 === 0) return plural(seconds / 3600, 'hour');
  if (seconds >= 120 && seconds % 60 === 0) return style === 'short' ? `${seconds / 60} min` : plural(seconds / 60, 'minute');
  return style === 'short' ? `${seconds} s` : plural(seconds, 'second');
}

/** UTC date -> "2 May" */
export function dayMonth(d: Date): string {
  return `${d.getUTCDate()} ${MONTHS[d.getUTCMonth()].slice(0, 3)}`;
}

/** UTC dates -> "21–27 Feb", "15 Mar – 23 Apr", or "24 Apr" when from = to. */
export function dateRange(from: Date, to: Date): string {
  if (from.getTime() === to.getTime()) return dayMonth(from);
  if (from.getUTCMonth() === to.getUTCMonth()) return `${from.getUTCDate()}–${dayMonth(to)}`;
  return `${dayMonth(from)} – ${dayMonth(to)}`;
}

/** "2026-12-01" -> "1 December 2026" (long) or "1 Dec 2026" (short) */
export function date(iso: string, style: 'short' | 'long' = 'long'): string {
  const [y, m, d] = iso.split('-').map(Number);
  const month = MONTHS[m - 1];
  return `${d} ${style === 'short' ? month.slice(0, 3) : month} ${y}`;
}
