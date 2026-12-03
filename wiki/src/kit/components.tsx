import { Fragment, isValidElement, type ReactNode } from 'react';
import { date, signed } from './format';
import { useSite } from './SiteContext';
import { href, navGroups } from './Layout';

/* ---------- Text ---------- */

/** Inline command or config key: <code>. */
export const Cmd = ({ children }: { children: ReactNode }) => <code>{children}</code>;

/** Multi-line code or sample output: <pre><code>. */
export const CodeBlock = ({ children }: { children: string }) => (
  <pre>
    <code>{children}</code>
  </pre>
);

/** Several <code>s stacked one per line (needs a `stack` table cell). */
export const CodeStack = ({ items }: { items: ReactNode[] }) => (
  <>
    {items.map((item, i) => (
      <code key={i}>{item}</code>
    ))}
  </>
);

/** Comma-separated <code>s: "`damn`, `hell`", or with a conjunction: "`a`, `b` or `c`". */
export const CodeList = ({ items, conjunction }: { items: ReactNode[]; conjunction?: 'and' | 'or' }) => (
  <>
    {items.map((item, i) => (
      <Fragment key={i}>
        {i === 0 ? null : conjunction && i === items.length - 1 ? ` ${conjunction} ` : ', '}
        <code>{item}</code>
      </Fragment>
    ))}
  </>
);

/** Opening paragraph under the page title. */
export const Lead = ({ children }: { children: ReactNode }) => <p className="lead">{children}</p>;

/** A virtue change, coloured by sign: "+2", "−5". `suffix` is appended inside the colour. */
export function Points({ value, suffix }: { value: number; suffix?: string }) {
  return (
    <span className={value < 0 ? 'neg' : 'pos'}>
      {signed(value)}
      {suffix && ` ${suffix}`}
    </span>
  );
}

/**
 * Renders a data string with light inline markup: `code` and [label](href).
 * Used for changelog items and other text kept in data files.
 */
export function Inline({ text }: { text: string }) {
  const parts = text.split(/(`[^`]+`|\[[^\]]+\]\([^)]+\))/g);
  return (
    <>
      {parts.map((part, i) => {
        if (part.startsWith('`') && part.endsWith('`')) return <code key={i}>{part.slice(1, -1)}</code>;
        const link = /^\[([^\]]+)\]\(([^)]+)\)$/.exec(part);
        if (link) return <a key={i} href={link[2]}>{link[1]}</a>;
        return <Fragment key={i}>{part}</Fragment>;
      })}
    </>
  );
}

/* ---------- Badges ---------- */

export type BadgeVariant = 'shipped' | 'planned' | 'idea' | FastLevel;

export const Badge = ({ variant, children }: { variant: BadgeVariant; children: ReactNode }) => (
  <span className={`badge ${variant}`}>{children}</span>
);

/** The GOARCH fast levels, strictest first. */
export const FAST_LEVELS = {
  strict: 'Strict',
  wine: 'Wine & oil',
  fish: 'Fish',
  dairy: 'Dairy',
  free: 'Fast-free',
} as const;
export type FastLevel = keyof typeof FAST_LEVELS;

/** Badge for a fast level, e.g. <FastBadge level="wine" /> -> WINE & OIL. */
export const FastBadge = ({ level }: { level: FastLevel }) => <Badge variant={level}>{FAST_LEVELS[level]}</Badge>;

/** "Shipped 0.1.0" badge. */
export const ShippedBadge = ({ since }: { since: string }) => <Badge variant="shipped">Shipped {since}</Badge>;

/* ---------- Blocks ---------- */

/** Highlighted note: bold title, optional text after it. */
export function Callout({ title, children }: { title: ReactNode; children?: ReactNode }) {
  return (
    <div className="note">
      <p>
        <strong>{title}</strong>
        {children && <> {children}</>}
      </p>
    </div>
  );
}

/** Collapsible block. */
export const Details = ({ summary, children }: { summary: ReactNode; children: ReactNode }) => (
  <details>
    <summary>{summary}</summary>
    {children}
  </details>
);

/** A page section: <h2> with an anchor id, then its content. */
export const Section = ({ id, title, children }: { id: string; title: ReactNode; children?: ReactNode }) => (
  <>
    <h2 id={id}>{title}</h2>
    {children}
  </>
);

export interface SectionInfo {
  id: string;
  title: string;
}

/**
 * Declares a page's sections once, for both <Toc> and <Section {...s.id}>.
 * Usage: const s = sections({ titles: 'Titles', deeds: 'Deeds and point values' });
 */
export function sections<K extends string>(map: Record<K, string>): Record<K, SectionInfo> & { list: SectionInfo[] } {
  const entries = Object.entries(map) as [K, string][];
  const out = Object.fromEntries(entries.map(([id, title]) => [id, { id, title }])) as unknown as Record<K, SectionInfo>;
  return Object.assign(out, { list: entries.map(([id, title]) => ({ id, title })) });
}

/** "Contents" box linking to the page's sections. */
export const Toc = ({ items }: { items: SectionInfo[] }) => (
  <nav className="toc" aria-label="Contents">
    <strong>Contents</strong>
    <ol>
      {items.map((s) => (
        <li key={s.id}>
          <a href={`#${s.id}`}>{s.title}</a>
        </li>
      ))}
    </ol>
  </nav>
);

/** "See also" links at the end of a page. */
export const SeeAlso = ({ links }: { links: [href: string, label: ReactNode][] }) => (
  <section className="see-also">
    <h2>See also</h2>
    <ul>
      {links.map(([to, label]) => (
        <li key={to}>
          <a href={to}>{label}</a>
        </li>
      ))}
    </ul>
  </section>
);

/* ---------- Tables ---------- */

/** A table cell: plain content, or content with a class (e.g. "pos", "neg", "stack"). */
export type Cell = ReactNode | { content: ReactNode; className?: string };

function isStyledCell(cell: Cell): cell is { content: ReactNode; className?: string } {
  return typeof cell === 'object' && cell !== null && !isValidElement(cell) && 'content' in cell;
}

function cellProps(cell: Cell, extraClass?: string) {
  const styled = isStyledCell(cell);
  const className = [extraClass, styled ? cell.className : undefined].filter(Boolean).join(' ') || undefined;
  return { className, children: styled ? cell.content : cell };
}

/** Infobox floated right: caption, optional emblem, label/value rows. */
export function Infobox({ caption, emblem, rows }: { caption: string; emblem?: string; rows: [label: ReactNode, value: Cell][] }) {
  return (
    <table className="infobox">
      <caption>{caption}</caption>
      <tbody>
        {emblem && (
          <tr>
            <td colSpan={2} className="emblem" aria-hidden="true">
              {emblem}
            </td>
          </tr>
        )}
        {rows.map(([label, value], i) => (
          <tr key={i}>
            <th scope="row">{label}</th>
            <td {...cellProps(value)} />
          </tr>
        ))}
      </tbody>
    </table>
  );
}

export type Column = string | { label: string; num?: boolean };

/** Data table in a horizontal-scroll wrapper. `num` columns are right-aligned. */
export function DataTable({ columns, rows }: { columns: Column[]; rows: Cell[][] }) {
  const cols = columns.map((c) => (typeof c === 'string' ? { label: c, num: false } : c));
  return (
    <div className="table-wrap">
      <table className="data">
        <thead>
          <tr>
            {cols.map((c) => (
              <th key={c.label} className={c.num ? 'num' : undefined}>
                {c.label}
              </th>
            ))}
          </tr>
        </thead>
        <tbody>
          {rows.map((row, r) => (
            <tr key={r}>
              {row.map((cell, i) => (
                <td key={i} {...cellProps(cell, cols[i]?.num ? 'num' : undefined)} />
              ))}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

/* ---------- Site-aware ---------- */

/** Card grid linking to every registered page that has a description (main page). */
export function Portal() {
  const { pages, page: current } = useSite();
  return (
    <div className="portal">
      {navGroups(pages)
        .flatMap((g) => g.pages)
        .filter((p) => p.description && p.slug !== current.slug)
        .map((p) => (
          <a key={p.slug} href={href(p)}>
            <span className="t">{p.nav.label}</span>
            <span className="d">{p.description}</span>
          </a>
        ))}
    </div>
  );
}

export interface ChangelogItem {
  version: string;
  date: string;
  items: string[];
}

/** Release notes: one <h3> "version · date" and a list per entry. */
export const Changelog = ({ entries }: { entries: ChangelogItem[] }) => (
  <>
    {entries.map((e) => (
      <Fragment key={e.version}>
        <h3>
          {e.version} · {date(e.date)}
        </h3>
        <ul>
          {e.items.map((item, i) => (
            <li key={i}>
              <Inline text={item} />
            </li>
          ))}
        </ul>
      </Fragment>
    ))}
  </>
);
