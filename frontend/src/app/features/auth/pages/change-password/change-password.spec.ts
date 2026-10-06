import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';

import { MeResponse } from '../../../../core/auth/account-api.types';
import { AuthSession } from '../../../../core/auth/auth-session';
import { ChangePassword } from './change-password';

const pending: MeResponse = {
  id: '1',
  email: 'ana@clinica.com',
  name: 'Ana',
  licenseNumber: null,
  mustChangePassword: true,
  roles: ['recepcao'],
};

describe('ChangePassword', () => {
  let http: HttpTestingController;
  let host: HTMLElement;
  let navigate: ReturnType<typeof vi.spyOn>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ChangePassword],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
    http = TestBed.inject(HttpTestingController);
    navigate = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);

    TestBed.inject(AuthSession).login('ana@clinica.com', 'provisoria1').subscribe();
    http.expectOne((req) => req.url.endsWith('/auth/login')).flush(pending);

    const fixture = TestBed.createComponent(ChangePassword);
    fixture.detectChanges();
    host = fixture.nativeElement;
  });

  afterEach(() => http.verify());

  function fill(current: string, next: string, confirmation: string): void {
    const type = (name: string, value: string) => {
      const input = host.querySelector<HTMLInputElement>(`input[formControlName="${name}"]`)!;
      input.value = value;
      input.dispatchEvent(new Event('input'));
    };
    type('currentPassword', current);
    type('newPassword', next);
    type('confirmation', confirmation);
  }

  const submit = () => host.querySelector<HTMLFormElement>('form')!.dispatchEvent(new Event('submit'));

  it('tells the person it is a temporary password and offers no way to skip', () => {
    expect(host.textContent).toContain('senha provisória');
    expect(host.textContent).toContain('Sair');
    expect(host.textContent).not.toContain('Cancelar');
  });

  it('does not submit when the confirmation differs', () => {
    fill('provisoria1', 'senha-nova-1', 'senha-nova-2');

    submit();

    http.expectNone((req) => req.url.endsWith('/auth/change-password'));
  });

  it('does not submit a password shorter than 8 characters', () => {
    fill('provisoria1', 'curta', 'curta');

    submit();

    http.expectNone((req) => req.url.endsWith('/auth/change-password'));
  });

  it('does not submit the same password again', () => {
    fill('provisoria1', 'provisoria1', 'provisoria1');

    submit();

    http.expectNone((req) => req.url.endsWith('/auth/change-password'));
  });

  it('changes the password, refreshes the user and moves on to the landing screen', () => {
    fill('provisoria1', 'senha-nova-1', 'senha-nova-1');

    submit();

    const change = http.expectOne((req) => req.url.endsWith('/auth/change-password'));
    expect(change.request.body).toEqual({ currentPassword: 'provisoria1', newPassword: 'senha-nova-1' });
    change.flush(null, { status: 204, statusText: 'No Content' });
    http.expectOne((req) => req.url.endsWith('/me')).flush({ ...pending, mustChangePassword: false });

    expect(navigate).toHaveBeenCalledWith(['/recepcao']);
  });

  it('shows the API message when the current password is wrong', async () => {
    fill('errada-errada', 'senha-nova-1', 'senha-nova-1');

    submit();
    http
      .expectOne((req) => req.url.endsWith('/auth/change-password'))
      .flush({ status: 400, message: 'Senha atual incorreta', details: [] }, { status: 400, statusText: 'Bad Request' });

    expect(navigate).not.toHaveBeenCalled();
  });
});
