import { ChangeDetectionStrategy, Component, computed, inject, input, signal } from '@angular/core';
import { takeUntilDestroyed, toObservable } from '@angular/core/rxjs-interop';
import { catchError, of, switchMap, tap } from 'rxjs';

import { EnvironmentApi } from '../../data-access/environment-api';
import { QueuedVisitResponse } from '../../data-access/environment-api.types';
import { apiErrorMessage } from '../../utils/api-error';
import { RiskBadge } from '../risk-badge/risk-badge';

/** Who is waiting for an environment, in the order it would call them. Reloads when `refresh` changes. */
@Component({
  selector: 'app-queue-list',
  imports: [RiskBadge],
  templateUrl: './queue-list.html',
  styleUrl: './queue-list.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class QueueList {
  private readonly environmentApi = inject(EnvironmentApi);

  /** Null while no environment is picked. */
  readonly environmentId = input<string | null>(null);
  /** Bump it to reload (after a call or a move). */
  readonly refresh = input(0);

  protected readonly queue = signal<QueuedVisitResponse[] | null>(null);
  protected readonly loadError = signal<string | null>(null);
  protected readonly now = signal(Date.now());

  private readonly request = computed(() => ({ id: this.environmentId(), tick: this.refresh() }));

  constructor() {
    toObservable(this.request)
      .pipe(
        tap(() => this.loadError.set(null)),
        switchMap(({ id }) => {
          if (!id) return of(null);
          return this.environmentApi.queue(id).pipe(
            catchError((error) => {
              this.loadError.set(apiErrorMessage(error, 'Não foi possível carregar a fila.'));
              return of(null);
            }),
          );
        }),
        takeUntilDestroyed(),
      )
      .subscribe((queue) => {
        this.now.set(Date.now());
        this.queue.set(queue);
      });
  }

  /** Whole minutes since the person arrived, never negative. */
  protected waitedMinutes(visit: QueuedVisitResponse): number {
    return Math.max(0, Math.floor((this.now() - new Date(visit.arrivedAt).getTime()) / 60000));
  }
}
