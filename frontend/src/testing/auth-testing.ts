import { signal } from '@angular/core';
import { Provider } from '@angular/core';
import { of } from 'rxjs';

import { MeResponse } from '../app/core/auth/account-api.types';
import { AuthSession } from '../app/core/auth/auth-session';

/** A stand-in for AuthSession with a fixed user (or nobody), so components can be tested without HTTP. */
export function provideAuthTesting(roles: string[] | null = null, mustChangePassword = false): Provider {
  const me: MeResponse | null = roles
    ? { id: 'me', email: 'tester@clinica.com', name: 'Tester', licenseNumber: null, mustChangePassword, roles }
    : null;
  const state = signal<MeResponse | null | undefined>(me);

  const stub = {
    me: state.asReadonly(),
    load: () => of(me),
    login: () => of(me),
    logout: () => undefined,
    clear: () => state.set(null),
    changePassword: () => of(me),
    hasAny: (allowed: readonly string[]) => !!me && allowed.some((authority) => me.roles.includes(authority)),
    canOpen: () => !!me,
    landingFor: () => '/',
  };
  return { provide: AuthSession, useValue: stub };
}
