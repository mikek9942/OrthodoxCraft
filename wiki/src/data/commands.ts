// The plugin's commands. plugin.yml declares none (they're registered in code), so they're listed here once.
// The main page, commands page and permissions table all render from this list.
import { PRIEST_REMOVE_RADIUS, VIRTUE_TOP } from './constants';
import { adminPermission, config } from './plugin';

export interface Command {
  /** As typed, e.g. "/virtue set". */
  name: string;
  /** Section id on the commands page. */
  anchor: string;
  summary: string;
  /** config.yml cooldowns key, if rate-limited. */
  cooldown?: keyof typeof config.cooldowns & string;
  /** Permission node required; none means anyone may use it. */
  permission?: string;
  /** Who may use it when no permission is needed. */
  who?: 'Players' | 'Everyone';
  /** Listed on the main page as a player command. */
  main?: boolean;
  /** Usage lines: [syntax, what it does]. */
  usages?: [syntax: string, description: string][];
}

export const commands: Command[] = [
  { name: '/pray', anchor: 'pray', summary: 'Pray; virtue and a short heal', cooldown: 'pray', who: 'Players', main: true },
  { name: '/confess', anchor: 'confess', summary: 'Recover part of a negative score, near a lectern or priest', cooldown: 'confess', who: 'Players', main: true },
  {
    name: '/virtue',
    anchor: 'virtue',
    summary: `Show your or another player's score and title; the top ${VIRTUE_TOP}`,
    who: 'Everyone',
    main: true,
    usages: [
      ['/virtue', 'your own score'],
      ['/virtue <player>', "another player's score, online or not"],
      ['/virtue top', `the ${VIRTUE_TOP} highest scores; ties share a rank, 0 is left out`],
      ['/virtue hud', 'show or hide the virtue sidebar'],
      ['/virtue hud bar', 'show a virtue bar at the top instead'],
      ['/virtue hud off', 'hide the sidebar or bar'],
    ],
  },
  {
    name: '/virtue set',
    anchor: 'virtue',
    summary: "Set a player's score",
    permission: adminPermission,
    usages: [['/virtue set <player> <score>', 'set a score (admins)']],
  },
  { name: '/fast', anchor: 'fast', summary: "Show today's fasting rule and feast", who: 'Everyone', main: true },
  {
    name: '/oc',
    anchor: 'oc',
    summary: 'Reload config and messages; show version; place priests',
    permission: adminPermission,
    usages: [
      ['/oc reload', 'apply config.yml and messages.yml changes'],
      ['/oc version', 'show the plugin and config-version'],
      ['/oc priest', 'place a priest where you stand'],
      ['/oc priest remove', `remove the nearest priest within ${PRIEST_REMOVE_RADIUS} blocks`],
    ],
  },
];

export const command = (name: string): Command => {
  const c = commands.find((x) => x.name === name);
  if (!c) throw new Error(`No command ${name} in data/commands.ts`);
  return c;
};

/** Player commands for the main page. */
export const mainCommands = commands.filter((c) => c.main);

/** Commands needing a permission. */
export const permissionCommands = commands.filter((c) => c.permission);

/** Every usage line a permission allows, e.g. ["/virtue set <player> <score>", "/oc reload", "/oc version"]. */
export const usagesFor = (permission: string) =>
  commands.filter((c) => c.permission === permission).flatMap((c) => (c.usages ?? [[c.name, c.summary]]).map(([syntax]) => syntax));

/** Usage lines for one commands-page section, aligned into two columns. */
export function usageBlock(anchor: string): string {
  const lines = commands.filter((c) => c.anchor === anchor).flatMap((c) => c.usages ?? []);
  const width = Math.max(...lines.map(([s]) => s.length)) + 2;
  return lines.map(([syntax, description]) => syntax.padEnd(width) + description).join('\n');
}
