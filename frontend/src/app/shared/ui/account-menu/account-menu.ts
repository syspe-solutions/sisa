import { AsyncPipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, ElementRef, HostListener, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { AuthService, User } from '@auth0/auth0-angular';
import { catchError, filter, of, switchMap } from 'rxjs';

import { AccountApi } from '../../api/account-api';
import { MeResponse } from '../../api/account-api.types';
import { Icon } from '../icon/icon';

@Component({
  selector: 'app-account-menu',
  imports: [AsyncPipe, Icon],
  templateUrl: './account-menu.html',
  styleUrl: './account-menu.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AccountMenu {
  protected readonly auth = inject(AuthService);
  protected readonly open = signal(false);
  protected readonly pictureFailed = signal(false);

  private readonly host = inject(ElementRef<HTMLElement>);
  private readonly accountApi = inject(AccountApi);

  // RBAC proof, moved here from the old debug view in app.html: once
  // logged in, asks our own API who it thinks we are.
  protected readonly me = toSignal(
    this.auth.isAuthenticated$.pipe(
      filter(Boolean),
      switchMap(() => this.accountApi.me().pipe(catchError(() => of(null)))),
    ),
    { initialValue: null as MeResponse | null },
  );

  @HostListener('document:click', ['$event'])
  protected onDocumentClick(event: MouseEvent): void {
    if (!this.host.nativeElement.contains(event.target as Node)) {
      this.open.set(false);
    }
  }

  protected toggle(): void {
    this.open.update((value) => !value);
  }

  protected initialsOf(user: User): string {
    const source = user.given_name ? `${user.given_name} ${user.family_name ?? ''}` : (user.name ?? user.email ?? '?');
    return source
      .trim()
      .split(/\s+/)
      .slice(0, 2)
      .map((part) => part[0]?.toUpperCase())
      .join('');
  }

  protected login(): void {
    this.auth.loginWithRedirect();
  }

  protected logout(): void {
    this.open.set(false);
    this.auth.logout({ logoutParams: { returnTo: window.location.origin } });
  }
}
