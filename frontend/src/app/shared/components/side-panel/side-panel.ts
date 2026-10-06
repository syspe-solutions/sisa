import { ChangeDetectionStrategy, Component, HostListener, input, output } from '@angular/core';

import { Icon } from '../icon/icon';

/** A modal drawer sliding in from the right; the parent decides when it exists (`@if`). */
@Component({
  selector: 'app-side-panel',
  imports: [Icon],
  templateUrl: './side-panel.html',
  styleUrl: './side-panel.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class SidePanel {
  readonly title = input.required<string>();
  readonly subtitle = input<string | null>(null);
  readonly closed = output<void>();

  @HostListener('document:keydown.escape')
  protected close(): void {
    this.closed.emit();
  }
}
