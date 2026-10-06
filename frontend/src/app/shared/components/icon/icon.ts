import { ChangeDetectionStrategy, Component, input } from '@angular/core';

/** Thin wrapper around the Material Icons ligature font already loaded in index.html. */
@Component({
  selector: 'app-icon',
  template: `<span class="material-icons" aria-hidden="true">{{ name() }}</span>`,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Icon {
  readonly name = input.required<string>();
}
