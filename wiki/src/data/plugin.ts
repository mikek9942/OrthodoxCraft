// Build-time imports of the plugin's own resource files (parsed by the yaml plugin in vite.config.ts).
// Pages render config values, food lists, messages and permissions from here instead of retyping them.
import configYml from '../../../src/main/resources/config.yml';
import messagesYml from '../../../src/main/resources/messages.yml';
import pluginYml from '../../../src/main/resources/plugin.yml';

export interface Title {
  min: number;
  name: string;
  hearts: number;
  luck: number;
}

/** One entry under sounds: in config.yml. */
export interface SoundConfig {
  key: string;
  source: string;
  volume: number;
  pitch: number;
}

export interface PluginConfig {
  'config-version': number;
  features: Record<string, boolean>;
  timezone: string;
  points: Record<string, number>;
  cooldowns: Record<string, number>;
  virtue: { min: number; max: number; 'daily-gain-cap': number; 'feast-daily-gain-cap': number; 'halve-gains-from': number };
  prayer: { 'regen-seconds': number };
  confession: { 'lectern-radius': number; 'recover-percent': number; 'recover-max': number };
  sins: { 'self-defence-seconds': number };
  sounds: Record<string, SoundConfig>;
  'fasting-foods': Record<string, string[]>;
  profanity: string[];
  titles: Title[];
}

export interface PluginMeta {
  name: string;
  'api-version': string;
  description: string;
  depend?: string[];
  softdepend?: string[];
  permissions: Record<string, { description: string; default: string }>;
}

type MessageTree = { [key: string]: string | MessageTree };

export const config = configYml as PluginConfig;
export const messages = messagesYml as MessageTree;
export const pluginMeta = pluginYml as PluginMeta;

/** The admin permission node, looked up by name so a reorder or a new node in plugin.yml can't change it. */
export const adminPermission = 'orthodoxcraft.admin';
if (!pluginMeta.permissions[adminPermission]) throw new Error(`plugin.yml has no permission ${adminPermission}`);

/** Who has a permission by default, from plugin.yml: "op" -> "Operators", "true" -> "Everyone". */
export function permissionDefault(node: string): string {
  const d = String(pluginMeta.permissions[node].default);
  return d === 'op' ? 'Operators' : d === 'true' ? 'Everyone' : d === 'false' ? 'Nobody' : d;
}

/**
 * A message from messages.yml as players see it: placeholders filled from args,
 * MiniMessage tags stripped. Throws on an unknown key so a renamed message fails the build.
 */
export function message(key: string, args: Record<string, string | number> = {}): string {
  let node: string | MessageTree | undefined = messages;
  for (const part of key.split('.')) node = typeof node === 'object' ? node[part] : undefined;
  if (typeof node !== 'string') throw new Error(`messages.yml has no key ${key}`);
  let text = node;
  for (const [k, v] of Object.entries(args)) text = text.split(`<${k}>`).join(String(v));
  return text.replace(/<[^>]+>/g, '');
}

/** Title for a score, using config.yml's thresholds (first match top to bottom). */
export function titleOf(score: number): Title {
  const titles = config.titles;
  return titles.find((t) => score >= t.min) ?? titles[titles.length - 1];
}

export function titleFor(score: number): string {
  return titleOf(score).name;
}

/** A title's effects as /virtue lists them, from messages.yml: "+2 ♥, +1 luck", or "none". */
export function effects(t: Title): string {
  const sign = (n: number) => (n > 0 ? `+${n}` : `−${-n}`);
  const parts = [t.hearts ? message('effect.hearts', { value: sign(t.hearts) }) : '', t.luck ? message('effect.luck', { value: sign(t.luck) }) : ''];
  return parts.filter(Boolean).join(', ') || message('effect.none');
}

/** Score after one confession, as VirtueRules.confessed computes it. */
export function confessed(score: number): number {
  if (score >= 0) return score;
  const { 'recover-percent': percent, 'recover-max': max } = config.confession;
  return Math.min(0, score + Math.min(max, Math.ceil((-score * percent) / 100)));
}

/** COOKED_BEEF -> "cooked beef" */
export function itemName(id: string): string {
  return id.toLowerCase().replace(/_/g, ' ');
}

function joinList(words: string[]): string {
  return words.length <= 2 ? words.join(' and ') : words.join(', ');
}

/**
 * Human list of Minecraft food items with raw/cooked pairs merged, e.g.
 * [COD, COOKED_COD, SALMON, COOKED_SALMON, PUFFERFISH] -> "Raw and cooked cod and salmon, pufferfish".
 */
export function describeFoods(items: string[]): string {
  const set = new Set(items);
  const pairs = items.filter((i) => !i.startsWith('COOKED_') && set.has(`COOKED_${i}`));
  const paired = new Set(pairs.flatMap((i) => [i, `COOKED_${i}`]));
  const rest = items.filter((i) => !paired.has(i)).map(itemName);
  const parts: string[] = [];
  if (pairs.length) parts.push(`raw and cooked ${joinList(pairs.map(itemName))}`);
  if (rest.length) parts.push(rest.join(', '));
  const text = parts.join(pairs.length > 2 ? '; ' : ', ');
  return text.charAt(0).toUpperCase() + text.slice(1);
}
