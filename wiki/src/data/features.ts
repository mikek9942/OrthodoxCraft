// Shipped features listed on the roadmap. `since` is the release that shipped it.
// Feature text uses inline markup: `code` and [label](href).

export interface ShippedFeature {
  feature: string;
  since: string;
  href: string;
  page: string;
}

export const shipped: ShippedFeature[] = [
  { feature: 'Virtue score saved per player', since: '0.1.0', href: 'virtue.html', page: 'Virtue system' },
  { feature: 'Seven titles, Prodigal to Venerable', since: '0.1.0', href: 'virtue.html#titles', page: 'Titles' },
  { feature: 'Sins: killing villagers, pets and players', since: '0.1.0', href: 'virtue.html#sins', page: 'Sins' },
  { feature: 'Chat profanity penalty', since: '0.1.0', href: 'virtue.html#sins', page: 'Sins' },
  { feature: 'Almsgiving by dropping items', since: '0.1.0', href: 'virtue.html#alms', page: 'Almsgiving' },
  { feature: '`/pray` with healing and bell', since: '0.1.0', href: 'commands.html#pray', page: 'Commands' },
  { feature: '`/confess` at a lectern', since: '0.1.0', href: 'commands.html#confess', page: 'Commands' },
  { feature: '`/virtue` lookup and admin set', since: '0.1.0', href: 'commands.html#virtue', page: 'Commands' },
  { feature: '`/fast` and join-time fast and feast notices', since: '0.1.0', href: 'commands.html#fast', page: 'Commands' },
  { feature: 'Orthodox calendar: Pascha, fasts, fast-free weeks, feasts', since: '0.1.0', href: 'calendar.html', page: 'Fasting & feasts' },
  { feature: 'Fasting penalties for meat and dairy', since: '0.1.0', href: 'calendar.html#foods', page: 'Forbidden foods' },
  { feature: 'Paschal greeting in English, Greek and Slavonic', since: '0.1.0', href: 'virtue.html#paschal', page: 'Paschal greeting' },
  { feature: '`/oc reload` without a restart', since: '0.2.0', href: 'commands.html#oc', page: 'Commands' },
  { feature: 'Editable messages (`messages.yml`)', since: '0.2.0', href: 'admin.html#messages', page: 'Admin' },
  { feature: 'Per-feature on/off switches', since: '0.2.0', href: 'admin.html#config', page: 'Admin' },
  { feature: 'GOARCH fast levels: strict, wine & oil, fish, dairy', since: '0.3.0', href: 'calendar.html', page: 'Fasting & feasts' },
];
