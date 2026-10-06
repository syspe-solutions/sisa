import { inject } from '@angular/core';
import { CanActivateFn, Router, UrlTree } from '@angular/router';
import { map } from 'rxjs';

import { MeResponse } from '../auth/account-api.types';
import { AuthSession } from '../auth/auth-session';

const CHANGE_PASSWORD = '/alterar-senha';

function toLogin(router: Router, returnUrl: string): UrlTree {
  return router.createUrlTree(['/login'], returnUrl === '/' ? {} : { queryParams: { returnUrl } });
}

/** Any signed-in user, even one who still has to replace a temporary password. */
export const requireSession: CanActivateFn = (_route, state) => {
  const router = inject(Router);
  return inject(AuthSession)
    .load()
    .pipe(map((me) => me !== null || toLogin(router, state.url)));
};

/**
 * Opens the route only for users holding at least one of the given authorities. Anonymous
 * visitors go to the sign-in page, people with a pending temporary password to the
 * change-password page, and everyone else to the screen that suits their role.
 */
export const requireAuthority =
  (...allowed: readonly string[]): CanActivateFn =>
  (_route, state) => {
    const router = inject(Router);
    const session = inject(AuthSession);
    return session.load().pipe(
      map((me: MeResponse | null) => {
        if (!me) return toLogin(router, state.url);
        if (me.mustChangePassword) return router.createUrlTree([CHANGE_PASSWORD]);
        if (allowed.some((authority) => me.roles.includes(authority))) return true;
        return router.createUrlTree([session.landingFor(me)]);
      }),
    );
  };

/** The root path: sends each person to the first screen that makes sense for them. */
export const landingGuard: CanActivateFn = () => {
  const router = inject(Router);
  const session = inject(AuthSession);
  return session.load().pipe(
    map((me) => {
      if (!me) return router.createUrlTree(['/login']);
      if (me.mustChangePassword) return router.createUrlTree([CHANGE_PASSWORD]);
      return router.createUrlTree([session.landingFor(me)]);
    }),
  );
};

/** The sign-in page is pointless for someone already signed in. */
export const guestOnly: CanActivateFn = () => {
  const router = inject(Router);
  const session = inject(AuthSession);
  return session.load().pipe(
    map((me) => {
      if (!me) return true;
      return router.createUrlTree([me.mustChangePassword ? CHANGE_PASSWORD : session.landingFor(me)]);
    }),
  );
};
