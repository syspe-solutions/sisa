import { AsyncPipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, ElementRef, HostListener, inject, signal } from '@angular/core';
import { AuthService, User } from '@auth0/auth0-angular';

import { CurrentUser } from '../../auth/current-user';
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

  // RBAC proof: what our own API says about the signed-in user (shared with the nav).
  protected readonly me = inject(CurrentUser).me;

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
