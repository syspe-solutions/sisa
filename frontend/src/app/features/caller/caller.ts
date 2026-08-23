import { DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';

import { ServiceTypeApi } from '../../shared/api/reception-api';
import { ServiceTypeResponse, VisitResponse } from '../../shared/api/reception-api.types';
import { AccountMenu } from '../../shared/ui/account-menu/account-menu';
import { Field } from '../../shared/ui/field/field';
import { Header } from '../../shared/ui/header/header';
import { SectionCard } from '../../shared/ui/section-card/section-card';
import { ToastService } from '../../shared/ui/toast/toast.service';

@Component({
  selector: 'app-caller',
  imports: [ReactiveFormsModule, DatePipe, AccountMenu, Field, Header, SectionCard],
  templateUrl: './caller.html',
  styleUrl: './caller.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Caller {
  private readonly serviceTypeApi = inject(ServiceTypeApi);
  private readonly toast = inject(ToastService);

  protected readonly serviceTypes = signal<ServiceTypeResponse[]>([]);
  protected readonly last = signal<{ visit: VisitResponse; patientName: string } | null>(null);

  constructor() {
    this.serviceTypeApi.list().subscribe({
      next: (types) => this.serviceTypes.set(types),
      error: () => this.toast.show('Não foi possível carregar os tipos de atendimento.'),
    });
  }

  protected newCheckIn(): void {
    this.last.set(null);
  }
}
