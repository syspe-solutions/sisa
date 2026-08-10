import { ChangeDetectionStrategy, Component, input } from '@angular/core';

/**
 * A bordered card with a title/subtitle header, applied to a real <section>
 * tag (attribute selector) so ids stay queryable as `section[id]` — the
 * triage shell uses that to track scroll position.
 */
@Component({
  selector: 'section[app-section-card]',
  templateUrl: './section-card.html',
  styleUrl: './section-card.scss',
  host: { class: 'card section-card' },
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class SectionCard {
  readonly idx = input<string | null>(null);
  readonly title = input.required<string>();
  readonly subtitle = input<string | null>(null);
}
