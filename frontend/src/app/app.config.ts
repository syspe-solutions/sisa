import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideAuth0 } from '@auth0/auth0-angular';

import { routes } from './app.routes';
import { authTokenInterceptor } from './shared/api/auth-token.interceptor';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes),
    provideHttpClient(withInterceptors([authTokenInterceptor])),
    provideAuth0({
      domain: 'dev-hf2xhqolgta6qgf4.us.auth0.com',
      clientId: '4aBTaONLri4IUbnQMti1eBthOhSX4Qvv',
      authorizationParams: {
        redirect_uri: window.location.origin,
      },
    }),
  ],
};
