import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';
import { MatProgressBarModule } from '@angular/material/progress-bar';

import { NAV_ITEMS, SecaoId } from '../../triagem-form';

@Component({
  selector: 'app-triagem-nav',
  imports: [MatIconModule, MatListModule, MatProgressBarModule],
  templateUrl: './triagem-nav.html',
  styleUrl: './triagem-nav.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class TriagemNav {
  protected readonly navItems = NAV_ITEMS;

  readonly secaoAtiva = input.required<SecaoId>();
  readonly secaoTocada = input.required<Record<SecaoId, boolean>>();
  readonly progresso = input.required<number>();
}
