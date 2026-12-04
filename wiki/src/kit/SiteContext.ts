import { createContext, useContext } from 'react';
import type { Page } from './types';

export interface SiteState {
  page: Page;
  pages: Page[];
  /** Plugin version shown in the sidebar and footer. */
  version: string;
}

export const SiteContext = createContext<SiteState | null>(null);

/** The current page, the full registry and the plugin version; available inside Layout. */
export function useSite(): SiteState {
  const state = useContext(SiteContext);
  if (!state) throw new Error('useSite() used outside <Layout>');
  return state;
}
