import { Provider } from '@angular/core';
import { AuthService } from '@auth0/auth0-angular';
import { of } from 'rxjs';

/** A signed-out (or signed-in) Auth0 stand-in so components that read AuthService can be tested. */
export function provideAuthTesting(authenticated = false): Provider {
  return {
    provide: AuthService,
    useValue: {
      isLoading$: of(false),
      isAuthenticated$: of(authenticated),
      user$: of(authenticated ? { name: 'Tester', email: 'tester@clinica.com' } : null),
      idTokenClaims$: of(null),
      loginWithRedirect: () => of(undefined),
      logout: () => undefined,
    },
  };
}
