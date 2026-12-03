// Facts the wiki repeats that live in code, not in the plugin's YAML. Keep in sync with the source named on each line.

/** build.gradle.kts: java { toolchain.languageVersion.set(JavaLanguageVersion.of(25)) } */
export const JAVA_VERSION = 25;

/** devotion/PrayCommand.java: PotionEffectType.REGENERATION, amplifier 0, REGEN_TICKS = 20 * 10 */
export const PRAY_EFFECT = { name: 'Regeneration I', seconds: 10 } as const;

/** core/Settings.java: Math.clamp(confession.lectern-radius, 1, 8) */
export const LECTERN_RADIUS = { min: 1, max: 8 } as const;
