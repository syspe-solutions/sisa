import { Injectable, computed, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { AuthService } from '@auth0/auth0-angular';
import { catchError, filter, of, shareReplay, switchMap, take } from 'rxjs';

import { AccountApi } from '../api/account-api';
import { MeResponse } from '../api/account-api.types';

/** The signed-in user as our own API sees them (local id + RBAC roles). */
@Injectable({ providedIn: 'root' })
export class CurrentUser {
  private readonly auth = inject(AuthService);
  private readonly accountApi = inject(AccountApi);

  /**
   * Emits once Auth0 has finished loading: the user, or null when anonymous (or when
   * the API could not be reached). Shared so every consumer reuses one /me call.
   */
  readonly me$ = this.auth.isLoading$.pipe(
    filter((loading) => !loading),
    take(1),
    switchMap(() => this.auth.isAuthenticated$.pipe(take(1))),
    switchMap((authenticated) =>
      authenticated ? this.accountApi.me().pipe(catchError(() => of(null))) : of(null),
    ),
    shareReplay({ bufferSize: 1, refCount: false }),
  );

  readonly me = toSignal(this.me$, { initialValue: null as MeResponse | null });
  readonly authorities = computed(() => this.me()?.roles ?? []);

  hasAny(allowed: readonly string[]): boolean {
    const mine = this.authorities();
    return allowed.some((authority) => mine.includes(authority));
  }
}
