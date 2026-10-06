import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';

import { environment } from '../../../environments/environment';
import { AuthSession } from '../auth/auth-session';

/**
 * Reacts to the two ways the backend can turn a call down for session reasons: 401 (the session
 * is gone or expired) sends the user to sign in again; 403 PASSWORD_CHANGE_REQUIRED sends them to
 * replace their temporary password. The error is always passed on so callers can still react.
 */
export const authErrorInterceptor: HttpInterceptorFn = (request, next) => {
  const session = inject(AuthSession);
  const router = inject(Router);

  return next(request).pipe(
    catchError((error: HttpErrorResponse) => {
      if (request.url.startsWith(environment.apiUrl)) {
        // /me and the sign-in call answer 401 on purpose ("nobody is signed in" / "wrong password").
        const expectedAnswer = request.url.endsWith('/me') || request.url.endsWith('/auth/login');
        const body = error.error as { error?: string } | null;

        if (error.status === 401 && !expectedAnswer) {
          session.clear();
          void router.navigate(['/login'], { queryParams: { returnUrl: router.url, expired: 1 } });
        } else if (error.status === 403 && body?.error === 'PASSWORD_CHANGE_REQUIRED') {
          void router.navigate(['/alterar-senha']);
        }
      }
      return throwError(() => error);
    }),
  );
};
