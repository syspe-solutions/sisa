import { DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';

import { AccountMenu } from '../../shared/ui/account-menu/account-menu';
import { Field } from '../../shared/ui/field/field';
import { Header } from '../../shared/ui/header/header';
import { SectionCard } from '../../shared/ui/section-card/section-card';

@Component({
  selector: 'app-caller',
  imports: [ReactiveFormsModule],
  templateUrl: './caller.html',
  styleUrl: './caller.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Caller {
  constructor() {
    this.serviceTypeApi.list().subscribe({
      next: (types) => this.serviceTypes.set(types),
      error: () => this.toast.show('Não foi possível carregar os tipos de atendimento.'),
    });
  }
}
