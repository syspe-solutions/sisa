import {
  ChangeDetectionStrategy,
  Component,
  DestroyRef,
  HostListener,
  computed,
  inject,
  signal,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';

import { CallerApi } from '../../data-access/caller-api';
import { CalledPanelItem } from '../../data-access/caller-api.types';
import { CallBell } from '../../services/call-bell';
import { CallVoice } from '../../services/call-voice';

const GRID_SIZE = 4;
// Long enough for the bell (~1.5s) plus the announcement read twice.
const SPOTLIGHT_DURATION_MS = 12000;
const ANNOUNCE_DELAY_MS = 1500;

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
  private readonly bell = new CallBell();
  private readonly voice = new CallVoice();
  private announceTimer: ReturnType<typeof setTimeout> | null = null;

  protected readonly spotlightItem = signal<CalledPanelItem | null>(null);
  protected readonly grid = signal<CalledPanelItem[]>([]);
  protected readonly soundOn = signal(false);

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
      if (this.announceTimer !== null) clearTimeout(this.announceTimer);
      this.voice.cancel();
      this.bell.close();
    });
  }

  // Browsers only allow audio after a user gesture, so the first click/key on the
  // screen (or the "Ativar som" button) unlocks the bell.
  @HostListener('document:click')
  @HostListener('document:keydown')
  protected async unlockSound(): Promise<void> {
    if (this.soundOn()) return;
    const unlocked = await this.bell.unlock();
    if (unlocked) this.voice.prime();
    this.soundOn.set(unlocked);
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
    this.bell.ring();
    this.announceTimer = setTimeout(() => this.voice.announce(item), ANNOUNCE_DELAY_MS);
    this.spotlightTimer = setTimeout(() => {
      this.spotlightItem.set(null);
      // A repeated call (e.g. /current) moves the ticket to the front instead of
      // filling the other quadrants with the same person.
      this.grid.update((current) =>
        [item, ...current.filter((call) => call.code !== item.code)].slice(0, GRID_SIZE),
      );
      this.showNextSpotlight();
    }, SPOTLIGHT_DURATION_MS);
  }
}
