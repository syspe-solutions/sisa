import { ChangeDetectionStrategy, Component, DestroyRef, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';

import { CallerApi } from '../../shared/api/caller-api';
import { CalledPanelItem } from '../../shared/api/caller-api.types';

const GRID_SIZE = 4;
const SPOTLIGHT_DURATION_MS = 3000;

@Component({
  selector: 'app-caller',
  imports: [],
  templateUrl: './caller.html',
  styleUrl: './caller.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Caller {
  private readonly callerApi = inject(CallerApi);
  private readonly destroyRef = inject(DestroyRef);

  // New calls queue up here and are shown one at a time — the SSE stream can
  // fire faster than the 3s spotlight, so a second call must wait its turn
  // instead of cutting the first one short.
  private readonly spotlightQueue: CalledPanelItem[] = [];
  private spotlightTimer: ReturnType<typeof setTimeout> | null = null;

  protected readonly spotlightItem = signal<CalledPanelItem | null>(null);
  protected readonly grid = signal<CalledPanelItem[]>([]);

  // One quadrant per call, most recent first, padded to fill all 4 grid cells.
  protected readonly quadrants = computed<(CalledPanelItem | null)[]>(() => {
    const items = this.grid();
    return Array.from({ length: GRID_SIZE }, (_, i) => items[i] ?? null);
  });

  constructor() {
    this.callerApi
      .streamPanel()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((event) => {
        if (event.type === 'snapshot') {
          this.grid.set(event.items.slice(0, GRID_SIZE));
        } else {
          this.enqueueSpotlight(event.item);
        }
      });

    this.destroyRef.onDestroy(() => {
      if (this.spotlightTimer !== null) clearTimeout(this.spotlightTimer);
    });
  }

  private enqueueSpotlight(item: CalledPanelItem): void {
    this.spotlightQueue.push(item);
    if (this.spotlightItem() === null) {
      this.showNextSpotlight();
    }
  }

  private showNextSpotlight(): void {
    const item = this.spotlightQueue.shift();
    if (!item) return;

    this.spotlightItem.set(item);
    this.spotlightTimer = setTimeout(() => {
      this.spotlightItem.set(null);
      this.grid.update((current) => [item, ...current].slice(0, GRID_SIZE));
      this.showNextSpotlight();
    }, SPOTLIGHT_DURATION_MS);
  }
}
