import './kit/wiki.css';
import { hydrateRoot } from 'react-dom/client';
import { pages } from './content/registry';
import { Layout } from './kit';

const root = document.getElementById('root');
const page = pages.find((p) => p.slug === root?.dataset.page);
if (root && page) hydrateRoot(root, <Layout page={page} pages={pages} />);
