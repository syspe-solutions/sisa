import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';

import { ServiceTypeApi } from '../../../../shared/data-access/service-type-api';
import { ServiceTypeResponse } from '../../../../shared/data-access/service-type-api.types';
import { ApiErrorResponse } from '../../../../shared/utils/api-error';
import { TicketApi } from '../../data-access/ticket-api';
import { TicketResponse } from '../../data-access/ticket-api.types';
import { Brand } from '../../../../shared/components/brand/brand';
import { Icon } from '../../../../shared/components/icon/icon';

const ICON_BY_SERVICE_CODE: Record<string, string> = {
  CG: 'medical_services',
  ORT: 'accessibility_new',
  PREF: 'elderly',
};
const DEFAULT_ICON = 'confirmation_number';

// How long the "retire sua ficha" screen stays up before the totem is ready for the next person.
const TICKET_SCREEN_MS = 10000;
// Gives the ticket sheet time to render before the print dialog captures the page.
const PRINT_DELAY_MS = 300;

@Component({
  selector: 'app-totem',
  imports: [DatePipe, Brand, Icon],
  templateUrl: './totem.html',
  styleUrl: './totem.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Totem {
  private readonly serviceTypeApi = inject(ServiceTypeApi);
  private readonly ticketApi = inject(TicketApi);
  private readonly destroyRef = inject(DestroyRef);

  private timers: ReturnType<typeof setTimeout>[] = [];

  protected readonly serviceTypes = signal<ServiceTypeResponse[]>([]);
  protected readonly loading = signal(true);
  protected readonly issuing = signal(false);
  protected readonly ticket = signal<TicketResponse | null>(null);
  protected readonly error = signal<string | null>(null);

  constructor() {
    this.destroyRef.onDestroy(() => this.clearTimers());
    this.loadServiceTypes();
  }

  protected iconFor(serviceType: ServiceTypeResponse): string {
    return ICON_BY_SERVICE_CODE[serviceType.code] ?? DEFAULT_ICON;
  }

  protected loadServiceTypes(): void {
    this.loading.set(true);
    this.error.set(null);
    this.serviceTypeApi.list().subscribe({
      next: (types) => {
        this.serviceTypes.set(types);
        this.loading.set(false);
      },
      error: () => {
        this.loading.set(false);
        this.error.set('Não foi possível carregar os atendimentos. Procure a recepção.');
      },
    });
  }

  protected issue(serviceType: ServiceTypeResponse): void {
    // A second tap while the first ticket is being issued would burn a ticket number.
    if (this.issuing() || this.ticket()) return;

    this.issuing.set(true);
    this.error.set(null);
    this.ticketApi.issue({ serviceTypeCode: serviceType.code }).subscribe({
      next: (ticket) => {
        this.issuing.set(false);
        this.ticket.set(ticket);
        this.timers.push(
          setTimeout(() => {
            window.print();
            this.timers.push(setTimeout(() => this.reset(), TICKET_SCREEN_MS));
          }, PRINT_DELAY_MS),
        );
      },
      error: (error: HttpErrorResponse) => {
        this.issuing.set(false);
        this.error.set(this.extractErrorMessage(error));
      },
    });
  }

  protected reset(): void {
    this.clearTimers();
    this.ticket.set(null);
    this.error.set(null);
  }

  private clearTimers(): void {
    this.timers.forEach(clearTimeout);
    this.timers = [];
  }

  private extractErrorMessage(error: HttpErrorResponse): string {
    if (error.status === 0) {
      return 'Sem conexão com o sistema. Procure a recepção.';
    }
    const body = error.error as ApiErrorResponse | null;
    return body?.message ?? 'Não foi possível emitir a ficha. Tente novamente ou procure a recepção.';
  }
}
