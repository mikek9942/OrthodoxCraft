import { createContext, useContext } from 'react';
import type { Page } from './types';

export interface SiteState {
  page: Page;
  pages: Page[];
}

export const SiteContext = createContext<SiteState | null>(null);

/** The current page and the full registry; available inside Layout. */
export function useSite(): SiteState {
  const state = useContext(SiteContext);
  if (!state) throw new Error('useSite() used outside <Layout>');
  return state;
}
