import { ChangeDetectionStrategy, Component, computed, inject, input, output } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';

import { ACCESS, STAFF } from '../../core/auth/authorities';
import { AuthSession } from '../../core/auth/auth-session';
import { Icon } from '../../shared/components/icon/icon';
import { AccountMenu } from './account-menu/account-menu';

interface NavItem {
  path: string;
  label: string;
  icon: string;
  allowed: readonly string[];
  /** Public screens (TV panel, kiosk) sit outside the app shell, so they open in their own tab. */
  newTab?: boolean;
}

const NAV_GROUPS: readonly { label: string; items: readonly NavItem[] }[] = [
  {
    label: 'Atendimento',
    items: [
      { path: '/recepcao', label: 'Recepção', icon: 'how_to_reg', allowed: ACCESS.reception },
      { path: '/balcao', label: 'Balcão', icon: 'confirmation_number', allowed: ACCESS.counterCall },
      { path: '/triagem', label: 'Triagem', icon: 'emergency', allowed: ACCESS.triage },
      { path: '/medico', label: 'Consultório', icon: 'medical_services', allowed: ACCESS.doctorCall },
    ],
  },
  {
    label: 'Cadastros',
    items: [{ path: '/pacientes', label: 'Pacientes', icon: 'groups', allowed: ACCESS.patients }],
  },
  {
    label: 'Telas públicas',
    items: [
      { path: '/call', label: 'Painel de chamadas', icon: 'tv', allowed: STAFF, newTab: true },
      { path: '/totem', label: 'Totem', icon: 'touch_app', allowed: STAFF, newTab: true },
    ],
  },
  {
    label: 'Administração',
    items: [
      { path: '/usuarios', label: 'Usuários', icon: 'manage_accounts', allowed: ACCESS.users },
      { path: '/atendimentos', label: 'Tipos de atendimento', icon: 'category', allowed: ACCESS.serviceTypes },
      { path: '/ambientes', label: 'Ambientes', icon: 'meeting_room', allowed: ACCESS.environments },
      { path: '/clinica', label: 'Clínica', icon: 'local_hospital', allowed: ACCESS.clinic },
    ],
  },
];

/** The app menu: logo, navigation filtered by the user's roles, and the signed-in user. */
@Component({
  selector: 'app-sidebar',
  imports: [RouterLink, RouterLinkActive, AccountMenu, Icon],
  templateUrl: './sidebar.html',
  styleUrl: './sidebar.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Sidebar {
  private readonly session = inject(AuthSession);

  /** On small screens the sidebar is a drawer; the layout tells it whether it is open. */
  readonly open = input(false);
  /** Emitted when a link is followed, so the layout can close the drawer. */
  readonly navigated = output<void>();

  // Only the entries this person may open (the routes enforce it too).
  protected readonly groups = computed(() =>
    NAV_GROUPS.map((group) => ({
      label: group.label,
      items: group.items.filter((item) => this.session.hasAny(item.allowed)),
    })).filter((group) => group.items.length > 0),
  );
}
