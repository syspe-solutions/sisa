import { existsSync, readFileSync, writeFileSync } from 'node:fs';
import { fileURLToPath } from 'node:url';

const rootDir = fileURLToPath(new URL('..', import.meta.url));
const envPath = `${rootDir}.env`;
const outputPath = `${rootDir}src/environments/environment.ts`;

function readEnvFile(path) {
  if (!existsSync(path)) return {};
  return Object.fromEntries(
    readFileSync(path, 'utf-8')
      .split('\n')
      .map((line) => line.trim())
      .filter((line) => line && !line.startsWith('#'))
      .map((line) => {
        const [key, ...rest] = line.split('=');
        return [key.trim(), rest.join('=').trim()];
      }),
  );
}

const { API_URL = '/api/v1' } = readEnvFile(envPath);

writeFileSync(
  outputPath,
  `// Generated from .env by scripts/generate-env.mjs — do not edit by hand.
export const environment = {
  apiUrl: '${API_URL}',
};
`,
);
