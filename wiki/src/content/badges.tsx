// Content components built on kit, for data the kit doesn't know about. Not a page.
import { Badge } from '../kit';
import { FAST_LEVELS, type FastLevel } from '../data/fasting';

/** Badge for a fast level, e.g. <FastBadge level="wine" /> -> WINE & OIL. */
export const FastBadge = ({ level }: { level: FastLevel }) => <Badge variant={level}>{FAST_LEVELS[level].label}</Badge>;
