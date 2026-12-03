// Build-time imports of the plugin's own resource files (parsed by the yaml plugin in vite.config.ts).
// Pages render config values, food lists, messages and permissions from here instead of retyping them.
import configYml from '../../../src/main/resources/config.yml';
import messagesYml from '../../../src/main/resources/messages.yml';
import pluginYml from '../../../src/main/resources/plugin.yml';

export interface Title {
  min: number;
  name: string;
}

export interface PluginConfig {
  features: Record<string, boolean>;
  timezone: string;
  points: Record<string, number>;
  cooldowns: Record<string, number>;
  confession: { 'lectern-radius': number };
  'fasting-foods': Record<string, string[]>;
  profanity: string[];
  titles: Title[];
}

export interface PluginMeta {
  name: string;
  'api-version': string;
  description: string;
  permissions: Record<string, { description: string; default: string }>;
}

type MessageTree = { [key: string]: string | MessageTree };

export const config = configYml as PluginConfig;
export const messages = messagesYml as MessageTree;
export const pluginMeta = pluginYml as PluginMeta;

/** The admin permission node, e.g. "orthodoxcraft.admin". */
export const adminPermission = Object.keys(pluginMeta.permissions)[0];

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
export function titleFor(score: number): string {
  const titles = config.titles;
  return (titles.find((t) => score >= t.min) ?? titles[titles.length - 1]).name;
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
