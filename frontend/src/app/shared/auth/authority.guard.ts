import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '@auth0/auth0-angular';
import { map, of, switchMap, take } from 'rxjs';

import { CurrentUser } from './current-user';

/**
 * Lets the route open only for users holding at least one of the given authorities.
 * Anonymous visitors are sent to the Auth0 login; signed-in users without access go home.
 */
export const requireAuthority =
  (...allowed: string[]): CanActivateFn =>
  (_route, state) => {
    const auth = inject(AuthService);
    const router = inject(Router);
    const currentUser = inject(CurrentUser);

    return currentUser.me$.pipe(
      take(1),
      switchMap((me) => {
        if (me) {
          const allowedHere = allowed.some((authority) => me.roles.includes(authority));
          return of(allowedHere ? true : router.createUrlTree(['/']));
        }
        return auth.isAuthenticated$.pipe(
          take(1),
          map((authenticated) => {
            if (authenticated) return router.createUrlTree(['/']);
            auth.loginWithRedirect({ appState: { target: state.url } });
            return false;
          }),
        );
      }),
    );
  };
