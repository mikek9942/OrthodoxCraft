import { Fragment, isValidElement, type FC, type ReactElement, type ReactNode } from 'react';
import { date, num, signed } from './format';
import { useSite } from './SiteContext';
import { href, navGroups } from './Layout';

/* ---------- Table-cell awareness ----------
   Some components style the table cell they sit in (e.g. <Points> makes it green or red).
   They carry a `cell` function; Infobox and DataTable call it instead of rendering the element. */

interface CellRender {
  className?: string;
  content: ReactNode;
}
type CellAware<P> = FC<P> & { cell: (props: P) => CellRender };

function cellAware<P>(component: FC<P>, cell: (props: P) => CellRender): CellAware<P> {
  return Object.assign(component, { cell });
}

function renderCell(node: ReactNode, columnClass?: string) {
  let cell: CellRender = { content: node };
  if (isValidElement(node) && typeof node.type === 'function' && 'cell' in node.type) {
    const el = node as ReactElement<unknown, CellAware<unknown>>;
    cell = el.type.cell(el.props);
  }
  const className = [columnClass, cell.className].filter(Boolean).join(' ') || undefined;
  return { className, children: cell.content };
}

/* ---------- Text ---------- */

/** Inline command or config key: <code>. */
export const Cmd = ({ children }: { children: ReactNode }) => <code>{children}</code>;

/** Multi-line code or sample output: <pre><code>. */
export const CodeBlock = ({ children }: { children: string }) => (
  <pre>
    <code>{children}</code>
  </pre>
);

/** <code>s stacked one per line. In a table cell, the cell gets the `stack` style. */
export const CodeStack = cellAware(
  ({ items }: { items: ReactNode[] }) => (
    <>
      {items.map((item, i) => (
        <code key={i}>{item}</code>
      ))}
    </>
  ),
  (props) => ({ className: 'stack', content: <CodeStack {...props} /> }),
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

/**
 * A virtue change coloured by sign: "+2", "−5", plus optional suffix ("virtue", "per forbidden item").
 * In a table cell the whole cell is coloured.
 */
export const Points = cellAware(
  ({ value, suffix }: { value: number; suffix?: string }) => <span className={value < 0 ? 'neg' : 'pos'}>{signed(value) + (suffix ? ` ${suffix}` : '')}</span>,
  ({ value, suffix }) => ({ className: value < 0 ? 'neg' : 'pos', content: signed(value) + (suffix ? ` ${suffix}` : '') }),
);

/** A number with a true minus sign. In a table cell it is right-aligned. */
export const Num = cellAware(
  ({ value }: { value: number }) => <>{num(value)}</>,
  ({ value }) => ({ className: 'num', content: num(value) }),
);

/**
 * Renders a data string with light inline markup: `code` and [label](href).
 * Used for changelog, roadmap and other text kept in data files.
 */
export function Inline({ text }: { text: string }) {
  const parts = text.split(/(`[^`]+`|\[[^\]]+\]\([^)]+\))/g);
  return (
    <>
      {parts.map((part, i) => {
        if (part.startsWith('`') && part.endsWith('`')) return <code key={i}>{part.slice(1, -1)}</code>;
        const link = /^\[([^\]]+)\]\(([^)]+)\)$/.exec(part);
        if (link)
          return (
            <a key={i} href={link[2]}>
              {link[1]}
            </a>
          );
        return <Fragment key={i}>{part}</Fragment>;
      })}
    </>
  );
}

/* ---------- Links ---------- */

/**
 * Link to a registered page: to="virtue" or to="virtue#deeds". Text defaults to the page's nav label.
 * Throws on an unknown page, so a broken link fails the build.
 */
export function PageLink({ to, children }: { to: string; children?: ReactNode }) {
  const { pages } = useSite();
  const [slug, anchor] = to.split('#');
  const page = pages.find((p) => p.slug === slug);
  if (!page) throw new Error(`PageLink to unknown page "${slug}"`);
  return <a href={href(page) + (anchor ? `#${anchor}` : '')}>{children ?? page.nav.label}</a>;
}

/** "See also" links at the end of a page; `to` as for PageLink. */
export const SeeAlso = ({ links }: { links: { to: string; label?: ReactNode }[] }) => (
  <section className="see-also">
    <h2>See also</h2>
    <ul>
      {links.map(({ to, label }) => (
        <li key={to}>
          <PageLink to={to}>{label}</PageLink>
        </li>
      ))}
    </ul>
  </section>
);

/* ---------- Badges ---------- */

/** A wiki.css badge class: shipped, planned, idea, or a fast level (strict, wine, fish, dairy, free). */
export type BadgeVariant = 'shipped' | 'planned' | 'idea' | 'strict' | 'wine' | 'fish' | 'dairy' | 'free';

export const Badge = ({ variant, children }: { variant: BadgeVariant; children: ReactNode }) => (
  <span className={`badge ${variant}`}>{children}</span>
);

/** "Shipped 0.1.0" badge. */
export const ShippedBadge = ({ since }: { since: string }) => <Badge variant="shipped">{`Shipped ${since}`}</Badge>;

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
  const list = (Object.entries(map) as [K, string][]).map(([id, title]) => ({ id, title }));
  const byId = Object.fromEntries(list.map((s) => [s.id, s])) as unknown as Record<K, SectionInfo>;
  return Object.assign(byId, { list });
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

/* ---------- Tables ---------- */

/** Infobox floated right: caption, optional emblem, label/value rows. */
export function Infobox({ caption, emblem, rows }: { caption: string; emblem?: string; rows: [label: ReactNode, value: ReactNode][] }) {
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
            <td {...renderCell(value)} />
          </tr>
        ))}
      </tbody>
    </table>
  );
}

export type Column = string | { label: ReactNode; num?: boolean };

/** Data table in a horizontal-scroll wrapper. `num` columns are right-aligned. */
export function DataTable({ columns, rows }: { columns: Column[]; rows: ReactNode[][] }) {
  const cols = columns.map((c) => (typeof c === 'string' ? { label: c, num: false } : c));
  return (
    <div className="table-wrap">
      <table className="data">
        <thead>
          <tr>
            {cols.map((c, i) => (
              <th key={i} className={c.num ? 'num' : undefined}>
                {c.label}
              </th>
            ))}
          </tr>
        </thead>
        <tbody>
          {rows.map((row, r) => (
            <tr key={r}>
              {row.map((cell, i) => (
                <td key={i} {...renderCell(cell, cols[i]?.num ? 'num' : undefined)} />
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
  /** ISO date; omitted for unreleased changes, shown under the version alone. */
  date?: string;
  items: string[];
}

/** Release notes: one <h3> "version · date" (or just the version, e.g. "Unreleased") and a list per entry. */
export const Changelog = ({ entries }: { entries: ChangelogItem[] }) => (
  <>
    {entries.map((e) => (
      <Fragment key={e.version}>
        <h3>{e.date ? `${e.version} · ${date(e.date)}` : e.version}</h3>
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
