import { ChangeDetectionStrategy, Component, inject } from '@angular/core';

import { AuthSession } from '../../../../core/auth/auth-session';
import { Icon } from '../../../../shared/components/icon/icon';

/** Signed in, but no role grants access to any screen yet. */
@Component({
  selector: 'app-no-access',
  imports: [Icon],
  template: `
    <div class="no-access">
      <span class="no-access__icon"><app-icon name="lock" /></span>
      <h1 class="no-access__title">Sem acesso por enquanto</h1>
      <p class="no-access__text">
        Sua conta ({{ session.me()?.email }}) ainda não tem um papel atribuído. Peça a um administrador
        para liberar o seu acesso.
      </p>
      <button type="button" class="btn btn--outline btn--block" (click)="session.logout()">Sair</button>
    </div>
  `,
  styles: `
    .no-access {
      display: flex;
      flex-direction: column;
      gap: 14px;

      &__icon {
        display: grid;
        place-items: center;
        width: 52px;
        height: 52px;
        border-radius: var(--radius);
        background: var(--color-primary-soft);
        color: var(--color-primary);
      }

      &__title {
        margin: 0;
        font-family: var(--font-display);
        font-size: 26px;
        font-weight: 800;
      }

      &__text {
        margin: 0;
        color: var(--color-text-muted);
        line-height: 1.6;
      }
    }
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class NoAccess {
  protected readonly session = inject(AuthSession);
}
