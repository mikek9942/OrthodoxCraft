import type { FC } from 'react';

export interface PageNav {
  /** Sidebar group; must be one of site.navGroups. */
  group: string;
  /** Sidebar and breadcrumb label. */
  label: string;
  /** Position within the group. */
  order: number;
}

export interface Page {
  /** Output file is `<slug>.html`. */
  slug: string;
  /** Used in the browser tab: "<title> · OrthodoxCraft Wiki". */
  title: string;
  nav: PageNav;
  /** Breadcrumb text after "Main page". Defaults to nav.label; false hides it. */
  breadcrumb?: string | false;
  /** One line for the main page's card grid. Pages without one get no card. */
  description?: string;
  /** The main page: no breadcrumb, browser tab shows the wiki name only. */
  home?: boolean;
  Body: FC;
}

export const definePage = (page: Page): Page => page;
