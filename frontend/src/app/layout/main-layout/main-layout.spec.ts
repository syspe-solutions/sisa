import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';

import { provideAuthTesting } from '../../../testing/auth-testing';
import { MainLayout } from './main-layout';

/** Link labels without the icon ligature name that precedes them in the text. */
function menuLabels(host: HTMLElement): string[] {
  return Array.from(host.querySelectorAll('.sidebar__link')).map((a) =>
    (a.textContent ?? '').trim().replace(/^\S+\s+/, ''),
  );
}

describe('MainLayout', () => {
  async function setup(roles: string[] | null) {
    await TestBed.configureTestingModule({
      imports: [MainLayout],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting(), provideAuthTesting(roles)],
    }).compileComponents();
    const fixture = TestBed.createComponent(MainLayout);
    await fixture.whenStable();
    return fixture.nativeElement as HTMLElement;
  }

  it('renders the routed page inside the content area', async () => {
    const host = await setup(['admin']);

    expect(host.querySelector('main.main-layout__content router-outlet')).toBeTruthy();
  });

  it('shows every menu entry to an admin', async () => {
    const host = await setup(['admin']);

    expect(menuLabels(host)).toEqual([
      'Recepção',
      'Balcão',
      'Triagem',
      'Consultório',
      'Pacientes',
      'Painel de chamadas',
      'Totem',
      'Usuários',
      'Tipos de atendimento',
    ]);
  });

  it('shows reception staff only what they may open', async () => {
    const host = await setup(['recepcao']);

    expect(menuLabels(host)).toEqual(['Recepção', 'Balcão', 'Pacientes', 'Painel de chamadas', 'Totem']);
  });

  it('shows nursing staff triage and patients, but no administration', async () => {
    const host = await setup(['enfermagem']);

    expect(menuLabels(host)).toEqual(['Triagem', 'Consultório', 'Pacientes', 'Painel de chamadas', 'Totem']);
  });

  it('opens the drawer from the top bar and closes it again after following a link', async () => {
    await TestBed.configureTestingModule({
      imports: [MainLayout],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting(), provideAuthTesting(['admin'])],
    }).compileComponents();
    // Following a link would start a real navigation (there are no routes here); only the click matters.
    vi.spyOn(TestBed.inject(Router), 'navigateByUrl').mockResolvedValue(true);
    const fixture = TestBed.createComponent(MainLayout);
    const host = fixture.nativeElement as HTMLElement;
    fixture.detectChanges();

    host.querySelector<HTMLButtonElement>('.main-layout__menu-button')!.click();
    fixture.detectChanges();
    expect(host.querySelector('.main-layout')!.classList).toContain('main-layout--menu-open');
    expect(host.querySelector('.sidebar')!.classList).toContain('sidebar--open');

    host.querySelector<HTMLAnchorElement>('.sidebar__link')!.click();
    fixture.detectChanges();
    expect(host.querySelector('.main-layout')!.classList).not.toContain('main-layout--menu-open');
  });
});
