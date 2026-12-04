// Roadmap: shipped, planned, ideas, known limitations. Text uses inline markup: `code` and [label](href).
// Links are "slug" or "slug#anchor" from the page registry; the label defaults to the page's nav label.
import { PASCHA_YEARS } from './pascha';

export interface ShippedFeature {
  feature: string;
  /** Release that shipped it. */
  since: string;
  link: string;
  label?: string;
}

export const shipped: ShippedFeature[] = [
  { feature: 'Virtue score saved per player', since: '0.1.0', link: 'virtue' },
  { feature: 'Seven titles, Prodigal to Venerable', since: '0.1.0', link: 'virtue#titles', label: 'Titles' },
  { feature: 'Sins: killing villagers, pets and players', since: '0.1.0', link: 'virtue#sins', label: 'Sins' },
  { feature: 'Chat profanity penalty', since: '0.1.0', link: 'virtue#sins', label: 'Sins' },
  { feature: 'Almsgiving by dropping items', since: '0.1.0', link: 'virtue#alms', label: 'Almsgiving' },
  { feature: '`/pray` with healing and bell', since: '0.1.0', link: 'commands#pray' },
  { feature: '`/confess` at a lectern', since: '0.1.0', link: 'commands#confess' },
  { feature: '`/virtue` lookup and admin set', since: '0.1.0', link: 'commands#virtue' },
  { feature: '`/fast` and join-time fast and feast notices', since: '0.1.0', link: 'commands#fast' },
  { feature: 'Orthodox calendar: Pascha, fasts, fast-free weeks, feasts', since: '0.1.0', link: 'calendar' },
  { feature: 'Fasting penalties for meat and dairy', since: '0.1.0', link: 'calendar#foods', label: 'Forbidden foods' },
  { feature: 'Paschal greeting in English, Greek and Slavonic', since: '0.1.0', link: 'virtue#paschal', label: 'Paschal greeting' },
  { feature: '`/oc reload` without a restart', since: '0.2.0', link: 'commands#oc' },
  { feature: 'Editable messages (`messages.yml`)', since: '0.2.0', link: 'admin#messages', label: 'Admin' },
  { feature: 'Per-feature on/off switches', since: '0.2.0', link: 'admin#config', label: 'Admin' },
  { feature: 'GOARCH fast levels: strict, wine & oil, fish, dairy', since: '0.3.0', link: 'calendar' },
  { feature: 'Score range −100 to +100, daily gain cap', since: '0.4.0', link: 'virtue#pace', label: 'Gaining and losing' },
  { feature: 'Title buffs and debuffs: hearts and luck', since: '0.4.0', link: 'virtue#titles', label: 'Titles' },
  { feature: 'Confession recovers part of a negative score, daily', since: '0.4.0', link: 'virtue#confession', label: 'Confession' },
  { feature: 'Self-defence: no penalty for killing your attacker', since: '0.4.0', link: 'virtue#sins', label: 'Sins' },
  { feature: 'Title and score in the tab list, `/virtue hud` sidebar', since: '0.5.0', link: 'virtue#display', label: 'Display' },
];

export const nextFocus = 'Resource pack, priest NPC';

export const planned: { feature: string; notes: string }[] = [
  {
    feature: 'Server resource pack',
    notes: 'Downloads automatically on join. Custom textures for icons, prayer ropes, censers and holy water using vanilla base items.',
  },
  { feature: 'Church bell and chant sounds', notes: 'Part of the resource pack; used by `/pray`, `/confess` and feasts.' },
  { feature: 'Priest NPC for confession', notes: 'Uses the Citizens plugin, as an alternative to the lectern.' },
  { feature: 'PlaceholderAPI placeholders', notes: 'Score and title for chat, scoreboard and nametag plugins.' },
  { feature: 'Feast-day server events', notes: 'Broadcasts, bells and small bonuses on great feasts.' },
  { feature: 'Offline player lookup', notes: "`/virtue` for players who aren't online, and a leaderboard." },
];

export const ideas: string[] = [
  'Prayer rope item that counts prayers as you use it',
  'Icons in item frames that grant a small blessing when venerated',
  'Recognising a consecrated church build (dome, altar, iconostasis)',
];

export const limitations: string[] = [
  "Cake eaten from a placed cake block isn't detected as breaking the fast.",
  '`/virtue <player>` only works for online players.',
  `Pascha is only calculated correctly for ${PASCHA_YEARS.from}–${PASCHA_YEARS.to}.`,
  'Only four saints relax a Wednesday or Friday fast; the full list is still being checked against the GOARCH calendar.',
  "Saints' days don't yet relax the Apostles' Fast.",
];
