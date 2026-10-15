import { ChangeDetectionStrategy, Component, inject, input, output, signal } from '@angular/core';
import { Observable } from 'rxjs';

import { EnvironmentType } from '../../data-access/environment-api.types';
import { VisitFlowApi } from '../../data-access/visit-flow-api';
import { VisitFlowResponse, VisitStatus } from '../../data-access/visit-flow-api.types';
import { apiErrorMessage } from '../../utils/api-error';
import { ENVIRONMENT_TYPES, environmentTypeLabel, visitStatusLabel } from '../../utils/flow-labels';
import { Icon } from '../icon/icon';
import { ToastService } from '../toast/toast.service';

/**
 * What the person at an environment does with a visit they called: start the attendance, send it
 * on to another kind of environment, or finish it. The API refuses moves that make no sense for
 * the visit's current state (409) and its message is shown as is.
 */
@Component({
  selector: 'app-visit-flow-actions',
  imports: [Icon],
  templateUrl: './visit-flow-actions.html',
  styleUrl: './visit-flow-actions.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class VisitFlowActions {
  private readonly visitFlowApi = inject(VisitFlowApi);
  private readonly toast = inject(ToastService);

  readonly visitId = input.required<string>();
  /** The visit's state when known (right after a call); null when it has to be left to the API to judge. */
  readonly status = input<VisitStatus | null>(null);
  /** Emitted with the visit's new state after every successful move. */
  readonly moved = output<VisitFlowResponse>();

  protected readonly destinations = ENVIRONMENT_TYPES;
  protected readonly destination = signal<EnvironmentType>('COLLECTION_ROOM');
  protected readonly busy = signal(false);

  protected readonly environmentTypeLabel = environmentTypeLabel;
  protected readonly visitStatusLabel = visitStatusLabel;

  protected start(): void {
    this.run(this.visitFlowApi.start(this.visitId()), 'Atendimento iniciado.', 'Não foi possível iniciar o atendimento.');
  }

  protected forward(): void {
    const destination = this.destination();
    this.run(
      this.visitFlowApi.forward(this.visitId(), destination),
      `Encaminhado para: ${environmentTypeLabel(destination)}.`,
      'Não foi possível encaminhar.',
    );
  }

  protected finish(): void {
    this.run(this.visitFlowApi.finish(this.visitId()), 'Atendimento finalizado.', 'Não foi possível finalizar.');
  }

  private run(request: Observable<VisitFlowResponse>, success: string, failure: string): void {
    if (this.busy()) return;
    this.busy.set(true);
    request.subscribe({
      next: (response) => {
        this.busy.set(false);
        this.toast.show(success);
        this.moved.emit(response);
      },
      error: (error) => {
        this.busy.set(false);
        this.toast.show(apiErrorMessage(error, failure), 6000);
      },
    });
  }
}
