import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { AuthService } from '@auth0/auth0-angular';
import { switchMap, take } from 'rxjs';

import { environment } from '../../../environments/environment';

/**
 * Attaches the Auth0 ID token (not the access token — see
 * Auth0JwtAuthenticationConverter on the backend for why) as a bearer to
 * every call to our own API.
 */
export const authTokenInterceptor: HttpInterceptorFn = (req, next) => {
  if (!req.url.startsWith(environment.apiUrl)) {
    return next(req);
  }

  const auth = inject(AuthService);
  return auth.idTokenClaims$.pipe(
    take(1),
    switchMap((claims) => {
      const token = claims?.__raw;
      return next(token ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : req);
    }),
  );
};
