// Site-wide settings. The plugin version comes from data/changelog.ts, the Paper version from plugin.yml.
import { pluginMeta } from './data/plugin';

export const site = {
  name: 'OrthodoxCraft',
  wikiName: 'OrthodoxCraft Wiki',
  tagline: 'Server guide',
  /** Sidebar groups, in order. Pages pick one via nav.group. */
  navGroups: ['Guide', 'Server'],
  paperVersion: pluginMeta['api-version'],
  links: {
    github: 'https://github.com/mikek9942/OrthodoxCraft',
    references: 'https://github.com/mikek9942/OrthodoxCraft/blob/main/docs/REFERENCES.md',
    goarchCalendar: 'https://www.goarch.org/chapel/calendar',
    miniMessage: 'https://docs.advntr.dev/minimessage/format.html',
  },
  fonts:
    'https://fonts.googleapis.com/css2?family=Alegreya+Sans:ital,wght@0,400;0,700;1,400&family=JetBrains+Mono&family=Marcellus&display=swap',
} as const;
