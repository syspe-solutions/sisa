import { ChangeDetectionStrategy, Component, input } from '@angular/core';

/**
 * A flat section panel with an optional title, applied to a real <section>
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
  /** Optional: a card that is the only content of its page needs no heading of its own. */
  readonly title = input<string | null>(null);
}
