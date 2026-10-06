import { existsSync, readFileSync } from 'node:fs';

/** Reads KEY=VALUE pairs from a dotenv-style file (comments and blank lines ignored). */
export function readEnvFile(path) {
  if (!existsSync(path)) return {};
  return Object.fromEntries(
    readFileSync(path, 'utf-8')
      .split('\n')
      .map((line) => line.trim())
      .filter((line) => line && !line.startsWith('#'))
      .map((line) => {
        const [key, ...rest] = line.split('=');
        return [key.trim(), rest.join('=').trim().replace(/^(['"])(.*)\1$/, '$2')];
      }),
  );
}
