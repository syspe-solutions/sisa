import { ChangeDetectionStrategy, Component, signal } from '@angular/core';
import { RouterLink, RouterOutlet } from '@angular/router';

import { Icon } from '../../shared/components/icon/icon';
import { Sidebar } from '../sidebar/sidebar';

/** The signed-in app shell: sidebar (a drawer on small screens), top bar and the routed page. */
@Component({
  selector: 'app-main-layout',
  imports: [RouterOutlet, RouterLink, Icon, Sidebar],
  templateUrl: './main-layout.html',
  styleUrl: './main-layout.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class MainLayout {
  protected readonly menuOpen = signal(false);
}
