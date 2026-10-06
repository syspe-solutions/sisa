import { Injectable, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, catchError, of, shareReplay, switchMap, tap } from 'rxjs';

import { AccountApi } from './account-api';
import { MeResponse } from './account-api.types';
import { ACCESS, ADMIN, MEDICINE, NURSING, RECEPTION } from './authorities';

/**
 * Who is signed in, as our own API sees them. The session itself lives in an HttpOnly cookie
 * that JavaScript cannot read, so the only way to know is to ask the backend (GET /me).
 */
@Injectable({ providedIn: 'root' })
export class AuthSession {
  private readonly api = inject(AccountApi);
  private readonly router = inject(Router);

  /** undefined until the first answer from the backend, then the user or null (signed out). */
  private readonly _me = signal<MeResponse | null | undefined>(undefined);
  readonly me = this._me.asReadonly();

  private pending: Observable<MeResponse | null> | null = null;

  /** Resolves the current user once and shares the answer; `force` asks the backend again. */
  load(force = false): Observable<MeResponse | null> {
    if (!force && this._me() !== undefined) return of(this._me() ?? null);
    if (!force && this.pending) return this.pending;

    this.pending = this.api.me().pipe(
      catchError(() => of(null)),
      tap((me) => {
        this._me.set(me);
        this.pending = null;
      }),
      shareReplay(1),
    );
    return this.pending;
  }

  login(email: string, password: string): Observable<MeResponse> {
    return this.api.login(email, password).pipe(tap((me) => this._me.set(me)));
  }

  logout(): void {
    const goToLogin = () => {
      this._me.set(null);
      void this.router.navigate(['/login']);
    };
    this.api.logout().subscribe({ next: goToLogin, error: goToLogin });
  }

  changePassword(currentPassword: string, newPassword: string): Observable<MeResponse | null> {
    // The "must change" flag is cleared server-side: ask again instead of guessing.
    return this.api.changePassword(currentPassword, newPassword).pipe(switchMap(() => this.load(true)));
  }

  /** Drops the local view of the session, e.g. when the backend says it is gone (401). */
  clear(): void {
    this._me.set(null);
    this.pending = null;
  }

  hasAny(allowed: readonly string[]): boolean {
    const me = this._me();
    return !!me && allowed.some((authority) => me.roles.includes(authority));
  }

  /** The first screen that makes sense for this person. */
  landingFor(me: MeResponse): string {
    if (me.roles.includes(RECEPTION)) return '/recepcao';
    if (me.roles.includes(NURSING)) return '/triagem';
    if (me.roles.includes(MEDICINE)) return '/pacientes';
    if (me.roles.includes(ADMIN)) return '/usuarios';
    return '/sem-acesso';
  }

  canOpen(path: keyof typeof ACCESS): boolean {
    return this.hasAny(ACCESS[path]);
  }
}
