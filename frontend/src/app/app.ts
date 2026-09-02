import { Component, computed, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { filter, map } from 'rxjs';

import { ToastHost } from './shared/ui/toast/toast-host';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, ToastHost],
  templateUrl: './app.html',
  styleUrl: './app.scss',
})
export class App {
  private readonly router = inject(Router);

  private readonly currentUrl = toSignal(
    this.router.events.pipe(
      filter((event): event is NavigationEnd => event instanceof NavigationEnd),
      map((event) => event.urlAfterRedirects),
    ),
    { initialValue: this.router.url },
  );

  // The call-display panel and the specialty totem are meant to fill a
  // standalone screen (TV/monitor or kiosk in the waiting room) — no app chrome.
  private static readonly CHROMELESS_PREFIXES = ['/call', '/totem'];
  protected readonly showChrome = computed(
    () => !App.CHROMELESS_PREFIXES.some((prefix) => this.currentUrl().startsWith(prefix)),
  );
}
