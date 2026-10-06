import { ChangeDetectionStrategy, Component, input } from '@angular/core';

/** The SISA mark and wordmark. */
@Component({
  selector: 'app-brand',
  template: `
    <svg class="mark" viewBox="0 0 32 32" aria-hidden="true">
      <rect width="32" height="32" rx="9" class="mark-bg" />
      <path class="mark-pulse" d="M5 17h5l2.5-6 4 11 3-8 1.8 3H27" />
    </svg>
    @if (showName()) {
      <span class="name">SISA</span>
    }
  `,
  styleUrl: './brand.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Brand {
  readonly showName = input(true);
}
