import { ChangeDetectionStrategy, Component, computed, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';

import { CallerApi } from '../../shared/api/caller-api';
import { CalledPanelItem } from '../../shared/api/caller-api.types';

@Component({
  selector: 'app-caller',
  imports: [],
  templateUrl: './caller.html',
  styleUrl: './caller.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Caller {
  private readonly callerApi = inject(CallerApi);

  protected readonly panel = toSignal(this.callerApi.pollPanel(), {
    initialValue: [] as CalledPanelItem[],
  });

  protected readonly last = computed(() => this.panel()[0] ?? null);
  protected readonly previous = computed(() => this.panel().slice(1, 6));
}
