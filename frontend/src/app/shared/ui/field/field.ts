import { ChangeDetectionStrategy, Component, input } from '@angular/core';

import { Icon } from '../icon/icon';

/**
 * Label + native control wrapper, replacing mat-form-field.
 * Project the control (input/select/textarea) as content; apply the shared
 * `.input`/`.select`/`.textarea` class to it directly for styling.
 */
@Component({
  selector: 'app-field',
  imports: [Icon],
  templateUrl: './field.html',
  styleUrl: './field.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Field {
  readonly label = input.required<string>();
  readonly suffix = input<string | null>(null);
  /** Tooltip text for an out-of-range warning icon; renders nothing when null. */
  readonly warning = input<string | null>(null);
}
