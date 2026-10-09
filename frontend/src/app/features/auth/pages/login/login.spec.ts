import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, Router, provideRouter } from '@angular/router';

import { MeResponse } from '../../../../core/auth/account-api.types';
import { Login } from './login';

const ana: MeResponse = {
  id: '1',
  email: 'ana@clinica.com',
  name: 'Ana',
  licenseNumber: null,
  mustChangePassword: false,
  roles: ['recepcao'],
};

describe('Login', () => {
  let http: HttpTestingController;
  let navigateByUrl: ReturnType<typeof vi.spyOn>;
  let navigate: ReturnType<typeof vi.spyOn>;

  async function setup(query: Record<string, string> = {}): Promise<{ fixture: ComponentFixture<Login>; host: HTMLElement }> {
    await TestBed.configureTestingModule({
      imports: [Login],
      providers: [
        provideRouter([]),
        provideHttpClient(),
        provideHttpClientTesting(),
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { queryParamMap: new Map(Object.entries(query)) as unknown as never } },
        },
      ],
    }).compileComponents();
    http = TestBed.inject(HttpTestingController);
    const router = TestBed.inject(Router);
    navigateByUrl = vi.spyOn(router, 'navigateByUrl').mockResolvedValue(true);
    navigate = vi.spyOn(router, 'navigate').mockResolvedValue(true);
    const fixture = TestBed.createComponent(Login);
    fixture.detectChanges();
    return { fixture, host: fixture.nativeElement as HTMLElement };
  }

  function fill(host: HTMLElement, email: string, password: string): void {
    const type = (selector: string, value: string) => {
      const input = host.querySelector<HTMLInputElement>(selector)!;
      input.value = value;
      input.dispatchEvent(new Event('input'));
    };
    type('input[formControlName="email"]', email);
    type('input[formControlName="password"]', password);
  }

  afterEach(() => http.verify());

  it('does not call the API with an empty or malformed form', async () => {
    const { fixture, host } = await setup();
    fill(host, 'not-an-email', '');

    host.querySelector<HTMLFormElement>('form')!.dispatchEvent(new Event('submit'));
    fixture.detectChanges();

    http.expectNone((req) => req.url.endsWith('/auth/login'));
  });

  it('signs in and goes to the screen that suits the role', async () => {
    const { host } = await setup();
    fill(host, '  ana@clinica.com ', 'senha-da-ana');

    host.querySelector<HTMLFormElement>('form')!.dispatchEvent(new Event('submit'));

    const request = http.expectOne((req) => req.url.endsWith('/auth/login'));
    expect(request.request.body).toEqual({ email: 'ana@clinica.com', password: 'senha-da-ana' });
    request.flush(ana);

    expect(navigateByUrl).toHaveBeenCalledWith('/recepcao');
  });

  it('returns the person to the page they were heading to', async () => {
    const { host } = await setup({ returnUrl: '/pacientes' });
    fill(host, 'ana@clinica.com', 'senha-da-ana');

    host.querySelector<HTMLFormElement>('form')!.dispatchEvent(new Event('submit'));
    http.expectOne((req) => req.url.endsWith('/auth/login')).flush(ana);

    expect(navigateByUrl).toHaveBeenCalledWith('/pacientes');
  });

  it('never redirects to an outside address from returnUrl', async () => {
    for (const returnUrl of ['https://evil.example/phish', '//evil.example/phish', 'javascript:alert(1)']) {
      TestBed.resetTestingModule();
      const { host } = await setup({ returnUrl });
      fill(host, 'ana@clinica.com', 'senha-da-ana');

      host.querySelector<HTMLFormElement>('form')!.dispatchEvent(new Event('submit'));
      http.expectOne((req) => req.url.endsWith('/auth/login')).flush(ana);

      expect(navigateByUrl).toHaveBeenCalledWith('/recepcao');
    }
  });

  it('sends people with a temporary password to choose a new one', async () => {
    const { host } = await setup({ returnUrl: '/pacientes' });
    fill(host, 'ana@clinica.com', 'provisoria1');

    host.querySelector<HTMLFormElement>('form')!.dispatchEvent(new Event('submit'));
    http.expectOne((req) => req.url.endsWith('/auth/login')).flush({ ...ana, mustChangePassword: true });

    expect(navigate).toHaveBeenCalledWith(['/alterar-senha']);
    expect(navigateByUrl).not.toHaveBeenCalled();
  });

  it('shows the API message and clears the password after a failed attempt', async () => {
    const { fixture, host } = await setup();
    fill(host, 'ana@clinica.com', 'errada-errada');

    host.querySelector<HTMLFormElement>('form')!.dispatchEvent(new Event('submit'));
    http
      .expectOne((req) => req.url.endsWith('/auth/login'))
      .flush({ status: 401, message: 'E-mail ou senha inválidos', details: [] }, { status: 401, statusText: 'Unauthorized' });
    await fixture.whenStable();
    fixture.detectChanges();

    expect(host.querySelector('[role="alert"]')!.textContent).toContain('E-mail ou senha inválidos');
    expect(host.querySelector<HTMLInputElement>('input[formControlName="password"]')!.value).toBe('');
    expect(navigateByUrl).not.toHaveBeenCalled();
  });

  it('explains when the session has expired', async () => {
    const { host } = await setup({ expired: '1' });

    expect(host.querySelector('.login__message--notice')!.textContent).toContain('sessão expirou');
  });
});
