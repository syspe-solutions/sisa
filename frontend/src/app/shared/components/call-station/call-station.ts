import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, computed, inject, input, signal } from '@angular/core';
import { forkJoin } from 'rxjs';

import { apiErrorMessage } from '../../utils/api-error';
import { CallApi } from '../../data-access/call-api';
import { CalledPanelItem } from '../../data-access/call-api.types';
import { EnvironmentApi } from '../../data-access/environment-api';
import { EnvironmentResponse } from '../../data-access/environment-api.types';
import { ServiceTypeApi } from '../../data-access/service-type-api';
import { ServiceTypeResponse } from '../../data-access/service-type-api.types';
import { VisitApi } from '../../data-access/visit-api';
import { VisitResponse } from '../../data-access/visit-api.types';
import { VisitFlowResponse, VisitStatus } from '../../data-access/visit-flow-api.types';
import { Field } from '../field/field';
import { Icon } from '../icon/icon';
import { JourneyTimeline } from '../journey-timeline/journey-timeline';
import { PatientSummary } from '../patient-summary/patient-summary';
import { QueueList } from '../queue-list/queue-list';
import { ToastService } from '../toast/toast.service';
import { VisitFlowActions } from '../visit-flow-actions/visit-flow-actions';

/** Copy that differs between calling a registered patient in by name and a totem ticket by code. */
interface StationCopy {
  callLabel: string;
  idleMessage: string;
  emptyQueueMessage: string;
  destination: string;
}

const COPY: Record<'patient' | 'entrant', StationCopy> = {
  patient: {
    callLabel: 'Chamar próximo paciente',
    idleMessage: 'Nenhum paciente chamado ainda.',
    emptyQueueMessage: 'Não há pacientes aguardando atendimento.',
    destination: 'Dirija-se ao consultório',
  },
  entrant: {
    callLabel: 'Chamar próxima ficha',
    idleMessage: 'Nenhuma ficha chamada ainda.',
    emptyQueueMessage: 'Não há fichas aguardando chamada.',
    destination: 'Dirija-se ao balcão',
  },
};

const STORAGE_KEY = 'sisa.call-station.environment';

/**
 * The calling station shared by the counter (balcão) and the doctor (médico) screens: pick a
 * service type and the environment you call from, call people in one at a time, and recall the
 * current or previous call. Every call is broadcast to the public TV panel (see
 * `CallerApi.streamPanel`) and, for the doctor, announced with the patient's name; the counter
 * only ever has a ticket code to show.
 *
 * For a called patient the station also shows everything known about them (registration, visit,
 * triage, previous visits), moves the visit along (start, forward, finish), shows the queue of the
 * chosen environment and the visit's journey so far.
 */
@Component({
  selector: 'app-call-station',
  imports: [Field, Icon, JourneyTimeline, PatientSummary, QueueList, VisitFlowActions],
  templateUrl: './call-station.html',
  styleUrl: './call-station.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CallStation {
  private readonly callApi = inject(CallApi);
  private readonly serviceTypeApi = inject(ServiceTypeApi);
  private readonly environmentApi = inject(EnvironmentApi);
  private readonly visitApi = inject(VisitApi);
  private readonly toast = inject(ToastService);

  readonly mode = input.required<'patient' | 'entrant'>();

  protected readonly copy = computed(() => COPY[this.mode()]);

  protected readonly serviceTypes = signal<ServiceTypeResponse[]>([]);
  protected readonly environments = signal<EnvironmentResponse[]>([]);
  protected readonly loadingServiceTypes = signal(true);
  protected readonly selectedCode = signal('');
  protected readonly selectedEnvironmentId = signal('');

  protected readonly current = signal<CalledPanelItem | null>(null);
  protected readonly queueEmpty = signal(false);
  protected readonly calling = signal(false);

  /** The visit behind the current call, so it can be moved along; only for registered patients. */
  protected readonly currentVisit = signal<VisitResponse | null>(null);
  protected readonly currentStatus = signal<VisitStatus | null>(null);
  protected readonly showJourney = signal(false);
  /** Bumped after every call or move so the queue and the journey reload. */
  protected readonly refreshTick = signal(0);

  /** Environments this station can call from: active, of the right kind for the mode and attending the service type. */
  protected readonly availableEnvironments = computed(() => {
    const serviceTypeId = this.serviceTypes().find((type) => type.code === this.selectedCode())?.id;
    const forCounter = this.mode() === 'entrant';
    return this.environments().filter(
      (environment) =>
        environment.active &&
        (environment.type === 'RECEPTION') === forCounter &&
        (!serviceTypeId || !environment.serviceTypeIds.length || environment.serviceTypeIds.includes(serviceTypeId)),
    );
  });

  constructor() {
    forkJoin({ types: this.serviceTypeApi.list(), environments: this.environmentApi.list() }).subscribe({
      next: ({ types, environments }) => {
        this.serviceTypes.set(types);
        this.environments.set(environments);
        this.selectedCode.set(types[0]?.code ?? '');
        this.restoreEnvironment();
        this.loadingServiceTypes.set(false);
      },
      error: () => {
        this.loadingServiceTypes.set(false);
        this.toast.show('Não foi possível carregar os tipos de atendimento e os ambientes.');
      },
    });
  }

  protected onServiceTypeChange(code: string): void {
    this.selectedCode.set(code);
    this.clearCurrent();
    this.queueEmpty.set(false);
    if (!this.availableEnvironments().some((environment) => environment.id === this.selectedEnvironmentId())) {
      this.selectedEnvironmentId.set('');
    }
  }

  protected onEnvironmentChange(environmentId: string): void {
    this.selectedEnvironmentId.set(environmentId);
    this.remember(environmentId);
  }

  protected callNext(): void {
    const code = this.selectedCode();
    if (!code || this.calling()) return;

    const environmentId = this.selectedEnvironmentId() || undefined;
    this.calling.set(true);
    this.queueEmpty.set(false);
    const call =
      this.mode() === 'patient'
        ? this.callApi.callNextPatient(code, environmentId)
        : this.callApi.callNextEntrant(code, environmentId);
    call.subscribe({
      next: (item) => {
        this.calling.set(false);
        this.showCall(item, 'CALLED');
      },
      error: (error: HttpErrorResponse) => {
        this.calling.set(false);
        if (error.status === 404 && !this.isEnvironmentError(error)) {
          this.queueEmpty.set(true);
          return;
        }
        this.toast.show(apiErrorMessage(error, 'Não foi possível chamar. Tente novamente.'), 6000);
      },
    });
  }

  protected recallCurrent(): void {
    const code = this.selectedCode();
    if (!code || this.calling()) return;

    this.calling.set(true);
    const call =
      this.mode() === 'patient' ? this.callApi.callCurrentPatient(code) : this.callApi.callCurrentEntrant(code);
    call.subscribe({
      next: (item) => {
        this.calling.set(false);
        this.showCall(item, null);
      },
      error: (error: HttpErrorResponse) => {
        this.calling.set(false);
        this.toast.show(apiErrorMessage(error, 'Não há chamada para repetir.'));
      },
    });
  }

  protected callPrevious(): void {
    const code = this.selectedCode();
    if (!code || this.calling()) return;

    this.calling.set(true);
    const call =
      this.mode() === 'patient' ? this.callApi.callPreviousPatient(code) : this.callApi.callPreviousEntrant(code);
    call.subscribe({
      next: (item) => {
        this.calling.set(false);
        this.showCall(item, null);
      },
      error: (error: HttpErrorResponse) => {
        this.calling.set(false);
        this.toast.show(apiErrorMessage(error, 'Não há chamada anterior.'));
      },
    });
  }

  protected onMoved(response: VisitFlowResponse): void {
    this.currentStatus.set(response.status);
    this.refreshTick.update((tick) => tick + 1);
  }

  /** Shows the call and, for a registered patient, finds the visit behind it so it can be moved along. */
  private showCall(item: CalledPanelItem, status: VisitStatus | null): void {
    this.current.set(item);
    this.currentStatus.set(status);
    this.currentVisit.set(null);
    this.refreshTick.update((tick) => tick + 1);
    if (this.mode() !== 'patient' || !item.patientName) return;

    this.visitApi.findByCode(item.code).subscribe({
      next: (visit) => {
        // Ignore a late answer for a call that is no longer the one on screen.
        if (this.current() === item) this.currentVisit.set(visit);
      },
      error: () => this.toast.show('Não foi possível localizar a ficha para registrar o atendimento.'),
    });
  }

  private clearCurrent(): void {
    this.current.set(null);
    this.currentVisit.set(null);
    this.currentStatus.set(null);
    this.showJourney.set(false);
  }

  // The API answers 404 both for an empty queue and for an unknown environment; only the first one is "nobody waiting".
  private isEnvironmentError(error: HttpErrorResponse): boolean {
    return typeof error.error?.message === 'string' && error.error.message.startsWith('Environment not found');
  }

  private restoreEnvironment(): void {
    try {
      const stored = localStorage.getItem(`${STORAGE_KEY}.${this.mode()}`);
      if (stored && this.availableEnvironments().some((environment) => environment.id === stored)) {
        this.selectedEnvironmentId.set(stored);
      }
    } catch {
      // Storage can be blocked (private window); the choice just is not remembered.
    }
  }

  private remember(environmentId: string): void {
    try {
      localStorage.setItem(`${STORAGE_KEY}.${this.mode()}`, environmentId);
    } catch {
      // See restoreEnvironment.
    }
  }
}
