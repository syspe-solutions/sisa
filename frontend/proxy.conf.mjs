import { fileURLToPath } from 'node:url';

import { readEnvFile } from './scripts/read-env.mjs';

// Dev server only: forwards /api to the backend so the app and the API share one origin
// (same as nginx does in Docker). Point BACKEND_URL in .env at wherever the backend runs.
const { BACKEND_URL = 'http://localhost:8080' } = readEnvFile(
  fileURLToPath(new URL('.env', import.meta.url)),
);

export default {
  '/api': {
    target: BACKEND_URL,
    secure: false,
    // Adds X-Forwarded-For so the backend throttles sign-in attempts per real client address.
    xfwd: true,
  },
};
