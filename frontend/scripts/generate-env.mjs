import { writeFileSync } from 'node:fs';
import { fileURLToPath } from 'node:url';

import { readEnvFile } from './read-env.mjs';

const rootDir = fileURLToPath(new URL('..', import.meta.url));
const outputPath = `${rootDir}src/environments/environment.ts`;

// The browser talks to the API on its own origin (dev-server proxy locally, nginx in Docker),
// which is what lets the HttpOnly session cookie and the CSRF cookie work without CORS.
const { API_URL = '/api/v1' } = readEnvFile(`${rootDir}.env`);

writeFileSync(
  outputPath,
  `// Generated from .env by scripts/generate-env.mjs — do not edit by hand.
export const environment = {
  apiUrl: '${API_URL}',
};
`,
);
