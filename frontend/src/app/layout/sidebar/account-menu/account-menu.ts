import { ChangeDetectionStrategy, Component, computed, inject } from '@angular/core';
import { RouterLink } from '@angular/router';

import { AuthSession } from '../../../core/auth/auth-session';
import { rolesLabel } from '../../../core/auth/role-labels';
import { Icon } from '../../../shared/components/icon/icon';

/** The signed-in user at the foot of the sidebar, with change-password and sign-out. */
@Component({
  selector: 'app-account-menu',
  imports: [Icon, RouterLink],
  templateUrl: './account-menu.html',
  styleUrl: './account-menu.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AccountMenu {
  private readonly session = inject(AuthSession);

  protected readonly me = this.session.me;
  protected readonly roles = computed(() => rolesLabel(this.me()?.roles ?? []));
  protected readonly initials = computed(() =>
    (this.me()?.name ?? '?')
      .trim()
      .split(/\s+/)
      .slice(0, 2)
      .map((part) => part[0]?.toUpperCase())
      .join(''),
  );

  protected logout(): void {
    this.session.logout();
  }
}
