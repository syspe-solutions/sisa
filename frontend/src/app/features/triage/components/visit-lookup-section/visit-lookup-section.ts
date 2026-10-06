import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, inject, output, signal } from '@angular/core';

import { VisitApi } from '../../../../shared/data-access/visit-api';
import { VisitResponse } from '../../../../shared/data-access/visit-api.types';
import { Field } from '../../../../shared/components/field/field';
import { Icon } from '../../../../shared/components/icon/icon';

@Component({
  selector: 'app-visit-lookup-section',
  imports: [Field, Icon],
  templateUrl: './visit-lookup-section.html',
  styleUrl: './visit-lookup-section.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class VisitLookupSection {
  private readonly receptionApi = inject(VisitApi);

  protected readonly code = signal('');
  protected readonly loading = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly visit = signal<VisitResponse | null>(null);

  readonly found = output<VisitResponse>();
  readonly cleared = output<void>();

  protected onCodeInput(event: Event): void {
    this.code.set((event.target as HTMLInputElement).value);
  }

  protected search(): void {
    const code = this.code().trim();
    if (!/^\d{3}$/.test(code)) {
      this.error.set('Informe os 3 dígitos do código da ficha.');
      return;
    }

    this.loading.set(true);
    this.error.set(null);

    this.receptionApi.findByCode(code).subscribe({
      next: (visit) => {
        this.loading.set(false);
        this.visit.set(visit);
        this.found.emit(visit);
      },
      error: (error: HttpErrorResponse) => {
        this.loading.set(false);
        this.error.set(
          error.status === 404 ? 'Código não encontrado.' : 'Falha ao buscar a ficha. Tente novamente.',
        );
      },
    });
  }

  protected reset(): void {
    this.code.set('');
    this.visit.set(null);
    this.error.set(null);
    this.cleared.emit();
  }
}
