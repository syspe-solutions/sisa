import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, computed, inject, input, signal } from '@angular/core';

import { apiErrorMessage } from '../../utils/api-error';
import { CallApi } from '../../data-access/call-api';
import { CalledPanelItem } from '../../data-access/call-api.types';
import { ServiceTypeApi } from '../../data-access/service-type-api';
import { ServiceTypeResponse } from '../../data-access/service-type-api.types';
import { Field } from '../field/field';
import { Icon } from '../icon/icon';
import { ToastService } from '../toast/toast.service';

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

/**
 * The calling station shared by the counter (balcão) and the doctor (médico) screens: pick a
 * service type, call people in one at a time, and recall the current or previous call. Every
 * call is broadcast to the public TV panel (see `CallerApi.streamPanel`) and, for the doctor,
 * announced with the patient's name; the counter only ever has a ticket code to show.
 */
@Component({
  selector: 'app-call-station',
  imports: [Field, Icon],
  templateUrl: './call-station.html',
  styleUrl: './call-station.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CallStation {
  private readonly callApi = inject(CallApi);
  private readonly serviceTypeApi = inject(ServiceTypeApi);
  private readonly toast = inject(ToastService);

  readonly mode = input.required<'patient' | 'entrant'>();

  protected readonly copy = computed(() => COPY[this.mode()]);

  protected readonly serviceTypes = signal<ServiceTypeResponse[]>([]);
  protected readonly loadingServiceTypes = signal(true);
  protected readonly selectedCode = signal('');

  protected readonly current = signal<CalledPanelItem | null>(null);
  protected readonly queueEmpty = signal(false);
  protected readonly calling = signal(false);

  constructor() {
    this.serviceTypeApi.list().subscribe({
      next: (types) => {
        this.serviceTypes.set(types);
        this.selectedCode.set(types[0]?.code ?? '');
        this.loadingServiceTypes.set(false);
      },
      error: () => {
        this.loadingServiceTypes.set(false);
        this.toast.show('Não foi possível carregar os tipos de atendimento.');
      },
    });
  }

  protected onServiceTypeChange(code: string): void {
    this.selectedCode.set(code);
    this.current.set(null);
    this.queueEmpty.set(false);
  }

  protected callNext(): void {
    const code = this.selectedCode();
    if (!code || this.calling()) return;

    this.calling.set(true);
    this.queueEmpty.set(false);
    const call = this.mode() === 'patient' ? this.callApi.callNextPatient(code) : this.callApi.callNextEntrant(code);
    call.subscribe({
      next: (item) => {
        this.calling.set(false);
        this.current.set(item);
      },
      error: (error: HttpErrorResponse) => {
        this.calling.set(false);
        if (error.status === 404) {
          this.queueEmpty.set(true);
          return;
        }
        this.toast.show(apiErrorMessage(error, 'Não foi possível chamar. Tente novamente.'));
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
        this.current.set(item);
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
        this.current.set(item);
      },
      error: (error: HttpErrorResponse) => {
        this.calling.set(false);
        this.toast.show(apiErrorMessage(error, 'Não há chamada anterior.'));
      },
    });
  }
}
