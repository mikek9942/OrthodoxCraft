// Every wiki page. The sidebar, main-page cards, prerendered files and tests all derive from this list.
import type { Page } from '../kit';
import admin from './admin';
import calendar from './calendar';
import commands from './commands';
import index from './index';
import roadmap from './roadmap';
import virtue from './virtue';

export const pages: Page[] = [index, virtue, commands, calendar, admin, roadmap];
