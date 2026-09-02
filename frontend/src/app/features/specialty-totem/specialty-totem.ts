import { ChangeDetectionStrategy, Component } from '@angular/core';

import { Icon } from '../../shared/ui/icon/icon';

interface SpecialtyQuadrant {
  icon: string;
  label: string;
}

const QUADRANTS: readonly SpecialtyQuadrant[] = [
  { icon: 'medical_services', label: 'Clínica Geral' },
  { icon: 'accessibility_new', label: 'Ortopedia' },
  { icon: 'biotech', label: 'Exames' },
  { icon: 'child_care', label: 'Pediatria' },
];

@Component({
  selector: 'app-specialty-totem',
  imports: [Icon],
  templateUrl: './specialty-totem.html',
  styleUrl: './specialty-totem.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class SpecialtyTotem {
  protected readonly quadrants = QUADRANTS;
}
