// Facts the wiki repeats that live in code, not in the plugin's YAML. Keep in sync with the source named on each line.

/** build.gradle.kts: java { toolchain.languageVersion.set(JavaLanguageVersion.of(25)) } */
export const JAVA_VERSION = 25;

/** devotion/DevotionService.java: PotionEffectType.REGENERATION, amplifier 0; duration is config.yml prayer.regen-seconds */
export const PRAY_EFFECT = { name: 'Regeneration I' } as const;

/** devotion/DevotionSettings.java: MIN_RADIUS, MAX_RADIUS for confession.lectern-radius */
export const LECTERN_RADIUS = { min: 1, max: 8 } as const;

/** devotion/PriestSubcommand.java: REMOVE_RADIUS, how far /oc priest remove looks */
export const PRIEST_REMOVE_RADIUS = 5;
