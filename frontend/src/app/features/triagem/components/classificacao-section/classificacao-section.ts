import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatButtonToggleChange, MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatExpansionModule } from '@angular/material/expansion';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';

import {
  CLASSIFICACAO_INFO,
  COLOR_ORDER,
  Cor,
  DISCRIMINADOR_GRUPOS,
  FLUXOGRAMA_OPTIONS,
  ManchesterGroup,
} from '../../triagem-form';

@Component({
  selector: 'app-classificacao-section',
  imports: [
    ReactiveFormsModule,
    MatButtonModule,
    MatButtonToggleModule,
    MatCheckboxModule,
    MatExpansionModule,
    MatFormFieldModule,
    MatIconModule,
    MatInputModule,
    MatSelectModule,
  ],
  templateUrl: './classificacao-section.html',
  styleUrl: './classificacao-section.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ClassificacaoSection {
  protected readonly colorOrder = COLOR_ORDER;
  protected readonly classificacaoInfo = CLASSIFICACAO_INFO;
  protected readonly discriminadorGrupos = DISCRIMINADOR_GRUPOS;
  protected readonly fluxogramaOptions = FLUXOGRAMA_OPTIONS;

  readonly group = input.required<ManchesterGroup>();
  readonly corSugerida = input.required<Cor | null>();
  readonly corFinal = input.required<Cor | null>();
  readonly assinado = input.required<boolean>();
  readonly horarioRegistrado = input.required<string | null>();
  readonly codigoAssinatura = input.required<string | null>();
  readonly erroAssinatura = input.required<string | null>();

  readonly selecionarCor = output<Cor>();
  readonly registrarHorario = output<void>();
  readonly assinar = output<void>();
  readonly reabrir = output<void>();

  protected aoSelecionarCor(event: MatButtonToggleChange): void {
    if (event.value) this.selecionarCor.emit(event.value as Cor);
  }
}
