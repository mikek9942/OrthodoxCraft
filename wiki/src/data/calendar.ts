// The church calendar as the plugin computes it: generated/calendar.json is exported from OrthodoxCalendar by
// GeneratedWikiDataTest, which fails the Gradle build if it is stale. Render calendar facts from here.
import data from './generated/calendar.json';
import type { FastLevel } from './fasting';

export const WEEKDAYS = ['mon', 'tue', 'wed', 'thu', 'fri', 'sat', 'sun'] as const;
export type Weekday = (typeof WEEKDAYS)[number];

/** OrthodoxCalendar.Fast keys. */
export type FastKey = 'none' | 'fast-free' | 'dairy' | 'fish' | 'wine-oil' | 'strict';

/** A rule by weekday; only the weekdays a period can fall on. */
export type WeekdayRule = Partial<Record<Weekday, FastKey>>;

export interface MovablePeriod {
  /** A period.* key, or "pentecostarion": the Wednesdays and Fridays from Pascha to Pentecost. */
  period: string;
  /** Days from Pascha. */
  from: number;
  to: number;
  fast: WeekdayRule;
}

export interface FixedPeriod {
  period: string;
  /** "MM-DD" */
  from: string;
  to: string;
  fast: WeekdayRule;
}

export interface FixedException {
  date: string;
  period: string;
  days: 'all' | Weekday[];
  fast: FastKey;
}

export interface CalendarFeast {
  feast: string;
  /** Pascha or a Great Feast. */
  great: boolean;
  /** Fixed feasts: "MM-DD". */
  date?: string;
  /** Movable feasts: days from Pascha, and that day's rule. */
  offset?: number;
  fast?: FastKey;
}

interface CalendarData {
  pascha: { from: number; to: number; dates: Record<string, string> };
  movable: MovablePeriod[];
  /** Days that break their period's weekday pattern, by days from Pascha. */
  movableDays: { offset: number; period: string; fast: FastKey }[];
  movableExceptions: { date: string; period: string; fast: FastKey }[];
  fixed: FixedPeriod[];
  fixedExceptions: FixedException[];
  /** Wednesdays and Fridays outside the fasts that aren't strict. */
  weekly: { date: string; fast: FastKey }[];
  apostles: { startOffset: number; end: string; fast: WeekdayRule; days: Record<string, number> };
  feasts: CalendarFeast[];
  /** One day as /fast shows it. */
  fastSample: { date: string; fast: FastKey; period: string | null; feast: string | null; pascha: string };
}

export const calendar = data as CalendarData;

/** OrthodoxCalendar.Fast key -> the wiki's fast level; null for an ordinary day with no fast. */
export function fastLevel(key: FastKey): FastLevel | null {
  const levels: Record<FastKey, FastLevel | null> = { none: null, 'fast-free': 'free', dairy: 'dairy', fish: 'fish', 'wine-oil': 'wine', strict: 'strict' };
  return levels[key];
}

/** "MM-DD" as a UTC date in a non-leap year, for dayMonth(). */
export const monthDay = (mmdd: string) => new Date(Date.UTC(2001, Number(mmdd.slice(0, 2)) - 1, Number(mmdd.slice(3))));

/** The feast on a fixed date, if any. */
export const feastOn = (mmdd: string) => calendar.feasts.find((f) => f.date === mmdd);

/** Years in the exported range whose Apostles' Fast lasts exactly `days` days. */
export const apostlesYears = (days: number) =>
  Object.entries(calendar.apostles.days)
    .filter(([, n]) => n === days)
    .map(([year]) => Number(year));
