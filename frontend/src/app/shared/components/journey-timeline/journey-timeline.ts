import { DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, computed, inject, input, signal } from '@angular/core';
import { takeUntilDestroyed, toObservable } from '@angular/core/rxjs-interop';
import { catchError, of, switchMap, tap } from 'rxjs';

import { VisitFlowApi } from '../../data-access/visit-flow-api';
import { JourneyStepResponse } from '../../data-access/visit-flow-api.types';
import { apiErrorMessage } from '../../utils/api-error';
import { environmentTypeLabel, movementLabel } from '../../utils/flow-labels';

/** Every step a visit has taken so far, with the time spent between them. Reloads when `refresh` changes. */
@Component({
  selector: 'app-journey-timeline',
  imports: [DatePipe],
  templateUrl: './journey-timeline.html',
  styleUrl: './journey-timeline.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class JourneyTimeline {
  private readonly visitFlowApi = inject(VisitFlowApi);

  readonly visitId = input.required<string>();
  /** Bump it to reload (after a move). */
  readonly refresh = input(0);

  protected readonly steps = signal<JourneyStepResponse[] | null>(null);
  protected readonly loadError = signal<string | null>(null);
  private readonly request = computed(() => ({ id: this.visitId(), tick: this.refresh() }));

  constructor() {
    toObservable(this.request)
      .pipe(
        tap(() => this.loadError.set(null)),
        switchMap(({ id }) =>
          this.visitFlowApi.journey(id).pipe(
            catchError((error) => {
              this.loadError.set(apiErrorMessage(error, 'Não foi possível carregar a jornada.'));
              return of(null);
            }),
          ),
        ),
        takeUntilDestroyed(),
      )
      .subscribe((steps) => this.steps.set(steps));
  }

  /** "Chamado — Consultório 1", "Encaminhado — Sala de coleta". */
  protected describe(step: JourneyStepResponse): string {
    return [
      movementLabel(step.type),
      step.environmentName,
      step.destination ? environmentTypeLabel(step.destination) : null,
    ]
      .filter(Boolean)
      .join(' — ');
  }

  /** "+12 min" between steps; the first step has nothing before it. */
  protected elapsed(step: JourneyStepResponse): string | null {
    if (step.secondsSincePrevious <= 0) return null;
    const minutes = Math.floor(step.secondsSincePrevious / 60);
    return minutes > 0 ? `+${minutes} min` : `+${step.secondsSincePrevious} s`;
  }
}
