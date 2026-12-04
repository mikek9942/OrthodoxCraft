// Facts the wiki repeats that live in code, not in the plugin's YAML.
// generated/constants.json is exported from the Java constants by GeneratedWikiDataTest (the Gradle build fails if it
// is stale). The rest name their source; keep them in sync by hand.
import generated from './generated/constants.json';

/** build.gradle.kts: java { toolchain.languageVersion.set(JavaLanguageVersion.of(25)) } */
export const JAVA_VERSION = 25;

/** Validation bounds for config.yml values: DevotionSettings, SoundSettings, VirtueSettings. */
export const RANGES: Readonly<Record<keyof typeof generated.ranges, { min: number; max: number }>> = generated.ranges;

/** devotion/DevotionSettings.java: MIN_RADIUS, MAX_RADIUS for confession.lectern-radius */
export const LECTERN_RADIUS = RANGES.lecternRadius;

/** "0–300", or "−9 to 10" when the range starts below zero. */
export function rangeText(r: { min: number; max: number }): string {
  const n = (x: number) => (x < 0 ? `−${-x}` : String(x));
  return r.min < 0 ? `${n(r.min)} to ${n(r.max)}` : `${n(r.min)}–${n(r.max)}`;
}

const ROMAN = ['', 'I', 'II', 'III', 'IV', 'V'];

/** devotion/DevotionService.java: the effect /pray gives, e.g. "Regeneration I". Duration: config.yml prayer.regen-seconds. */
export const PRAY_EFFECT = {
  name: `${generated.prayEffect.effect.charAt(0).toUpperCase()}${generated.prayEffect.effect.slice(1).replace(/_/g, ' ')} ${ROMAN[generated.prayEffect.level]}`,
} as const;

/** integrations/PlaceholderValues.NAMES: %orthodoxcraft_<name>% */
export const PLACEHOLDERS: readonly string[] = generated.placeholders;

/** virtue/VirtueCommand.TOP: players listed by /virtue top. */
export const VIRTUE_TOP: number = generated.virtueTop;

/** devotion/PriestSubcommand.REMOVE_RADIUS: blocks /oc priest remove searches. */
export const PRIEST_REMOVE_RADIUS: number = generated.priestRemoveRadius;

/** chat/PaschalGreetingListener.REPLY_WINDOW_MS, in seconds: how long after a greeting a reply counts. */
export const PASCHAL_REPLY_SECONDS: number = generated.paschalReplyWindowSeconds;

/** chat/PaschalGreeting: the patterns chat is matched against (case-insensitive). */
export const PASCHAL_PATTERNS = {
  greeting: new RegExp(generated.paschalGreeting.greeting, 'iu'),
  reply: new RegExp(generated.paschalGreeting.reply, 'iu'),
} as const;

/** Phrases the wiki lists; data.test.ts checks them against PASCHAL_PATTERNS both ways. */
export const PASCHAL_PHRASES: { language: string; greeting: string[]; reply: string[] }[] = [
  { language: 'English', greeting: ['Christ is risen'], reply: ['Truly he is risen', 'Indeed he is risen'] },
  { language: 'Greek', greeting: ['Χριστὸς ἀνέστη'], reply: ['Ἀληθῶς ἀνέστη'] },
  { language: 'Church Slavonic', greeting: ['Христос воскресе'], reply: ['Воистину воскресе'] },
];
