import { DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, inject, input, signal } from '@angular/core';
import { takeUntilDestroyed, toObservable } from '@angular/core/rxjs-interop';
import { HttpErrorResponse } from '@angular/common/http';
import { catchError, forkJoin, map, of, switchMap, tap } from 'rxjs';

import { PatientApi } from '../../data-access/patient-api';
import { PatientResponse } from '../../data-access/patient-api.types';
import { TriageApi } from '../../data-access/triage-api';
import { TriageResponse } from '../../data-access/triage-api.types';
import { VisitResponse } from '../../data-access/visit-api.types';
import { apiErrorMessage } from '../../utils/api-error';
import { RiskBadge } from '../risk-badge/risk-badge';

const PREVIOUS_VISITS_SHOWN = 5;

/**
 * Everything the clinic knows about the person just called, for the doctor: registration data,
 * the current visit, the triage (when there is one) and the previous visits.
 */
@Component({
  selector: 'app-patient-summary',
  imports: [DatePipe, RiskBadge],
  templateUrl: './patient-summary.html',
  styleUrl: './patient-summary.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PatientSummary {
  private readonly patientApi = inject(PatientApi);
  private readonly triageApi = inject(TriageApi);

  readonly visit = input.required<VisitResponse>();

  protected readonly patient = signal<PatientResponse | null>(null);
  /** Null when the patient was not triaged. */
  protected readonly triage = signal<TriageResponse | null>(null);
  protected readonly previousVisits = signal<VisitResponse[]>([]);
  protected readonly loaded = signal(false);
  protected readonly loadError = signal<string | null>(null);

  constructor() {
    toObservable(this.visit)
      .pipe(
        tap(() => {
          this.loaded.set(false);
          this.loadError.set(null);
        }),
        switchMap((visit) =>
          forkJoin({
            patient: this.patientApi.findById(visit.patientId).pipe(
              catchError((error) => {
                this.loadError.set(apiErrorMessage(error, 'Não foi possível carregar os dados do paciente.'));
                return of(null);
              }),
            ),
            // 404 just means "not triaged"; anything else is worth telling.
            triage: this.triageApi.findByVisitId(visit.id).pipe(
              catchError((error: HttpErrorResponse) => {
                if (error.status !== 404) {
                  this.loadError.set(apiErrorMessage(error, 'Não foi possível carregar a triagem.'));
                }
                return of(null);
              }),
            ),
            history: this.patientApi.visits(visit.patientId).pipe(catchError(() => of([] as VisitResponse[]))),
          }).pipe(map((result) => ({ visit, ...result }))),
        ),
        takeUntilDestroyed(),
      )
      .subscribe(({ visit, patient, triage, history }) => {
        this.patient.set(patient);
        this.triage.set(triage);
        this.previousVisits.set(
          history
            .filter((previous) => previous.id !== visit.id)
            .sort((first, second) => second.arrivedAt.localeCompare(first.arrivedAt))
            .slice(0, PREVIOUS_VISITS_SHOWN),
        );
        this.loaded.set(true);
      });
  }
}
