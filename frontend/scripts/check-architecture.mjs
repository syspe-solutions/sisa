// Verifies the dependency rules of src/app (see "Arquitetura" in the frontend README):
//
//   shared   -> shared
//   core     -> core, shared
//   layout   -> layout, core, shared
//   features -> its own feature, core, shared   (never another feature, never layout)
//   app/*    -> anything (it wires the pieces together)
//
// Usage: node scripts/check-architecture.mjs   (exits 1 and lists the offending imports on violation)
import { readdirSync, readFileSync } from 'node:fs';
import { dirname, join, normalize, relative, sep } from 'node:path';
import { fileURLToPath } from 'node:url';

const appDir = fileURLToPath(new URL('../src/app/', import.meta.url));

function walk(dir) {
  return readdirSync(dir, { withFileTypes: true }).flatMap((entry) =>
    entry.isDirectory() ? walk(join(dir, entry.name)) : [join(dir, entry.name)],
  );
}

/** The zone a file under src/app belongs to: {layer, feature?} or null when outside src/app. */
function zoneOf(absolutePath) {
  const parts = relative(appDir, absolutePath).split(sep);
  if (parts[0].startsWith('..')) return null;
  if (parts[0] === 'features' && parts.length > 2) return { layer: 'features', feature: parts[1] };
  if (['core', 'shared', 'layout'].includes(parts[0])) return { layer: parts[0] };
  return { layer: 'app' };
}

const ALLOWED = {
  shared: ['shared'],
  core: ['core', 'shared'],
  layout: ['layout', 'core', 'shared'],
  features: ['features', 'core', 'shared'],
  app: ['app', 'features', 'core', 'shared', 'layout'],
};

const importPattern = /(?:from\s+|import\(\s*)['"](\.{1,2}\/[^'"]+)['"]/g;
const violations = [];
let checked = 0;

for (const file of walk(appDir).filter((f) => f.endsWith('.ts'))) {
  const from = zoneOf(file);
  const text = readFileSync(file, 'utf-8');
  for (const match of text.matchAll(importPattern)) {
    const target = normalize(join(dirname(file), match[1]));
    const to = zoneOf(target);
    if (!to) continue; // environments, testing helpers: outside the app layers
    checked++;

    let reason = null;
    if (!ALLOWED[from.layer].includes(to.layer)) {
      reason = `${from.layer} must not import from ${to.layer}`;
    } else if (from.layer === 'features' && to.layer === 'features' && from.feature !== to.feature) {
      reason = `feature "${from.feature}" must not import from feature "${to.feature}" (move what both need into shared/)`;
    }
    if (reason) {
      violations.push(`${relative(appDir, file)}\n    imports ${match[1]}\n    -> ${reason}`);
    }
  }
}

if (violations.length) {
  console.error(`Architecture check failed: ${violations.length} violation(s)\n`);
  console.error(violations.join('\n\n'));
  process.exit(1);
}
console.log(`Architecture check passed (${checked} imports between layers checked).`);
