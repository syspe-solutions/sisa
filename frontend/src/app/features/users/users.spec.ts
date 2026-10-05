import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { provideAuthTesting } from '../../../testing/auth-testing';
import { Page } from '../../shared/api/page.types';
import { RoleResponse, UserResponse } from '../../shared/api/user-api.types';
import { Users } from './users';

const nursing: RoleResponse = { id: 'r1', name: 'Enfermagem', authorities: ['enfermagem'] };
const admin: RoleResponse = { id: 'r2', name: 'Administrador', authorities: ['admin'] };

const camila: UserResponse = {
  id: 'u1',
  name: 'Camila Torres',
  email: 'camila@clinica.com',
  cpf: null,
  licenseNumber: 'COREN-SP 123',
  active: true,
  roles: [nursing],
};
const bruno: UserResponse = { ...camila, id: 'u2', name: 'Bruno Lima', email: 'bruno@clinica.com', active: false, roles: [] };

function page(items: UserResponse[]): Page<UserResponse> {
  return { items, page: 0, size: 15, totalElements: items.length, totalPages: 1 };
}

describe('Users', () => {
  let fixture: ComponentFixture<Users>;
  let http: HttpTestingController;
  let host: HTMLElement;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Users],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideAuthTesting(true)],
    }).compileComponents();

    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(Users);
    host = fixture.nativeElement;
    fixture.detectChanges();

    http.expectOne((req) => req.url.endsWith('/me')).flush({ id: 'me', email: 'eu@clinica.com', name: 'Eu', roles: ['admin'] });
    http.expectOne((req) => req.url.endsWith('/roles')).flush([nursing, admin]);
    http.expectOne((req) => req.url.endsWith('/users')).flush(page([camila, bruno]));
    await fixture.whenStable();
    fixture.detectChanges();
  });

  afterEach(() => http.verify());

  it('lists users with their roles and status', () => {
    const rows = host.querySelectorAll('tbody tr');
    expect(rows.length).toBe(2);
    expect(rows[0].textContent).toContain('Camila Torres');
    expect(rows[0].textContent).toContain('Enfermagem');
    expect(rows[0].textContent).toContain('Ativo');
    expect(rows[1].textContent).toContain('Sem papel');
    expect(rows[1].textContent).toContain('Inativo');
  });

  it('offers reactivation for inactive users and deactivation for active ones', () => {
    const rows = host.querySelectorAll('tbody tr');
    expect(rows[0].textContent).toContain('Desativar');
    expect(rows[1].textContent).toContain('Reativar');
  });

  it('asks for confirmation before deactivating', async () => {
    const [, deactivate] = host.querySelectorAll<HTMLButtonElement>('tbody tr:first-child .btn');
    deactivate.click();
    fixture.detectChanges();

    expect(host.textContent).toContain('Desativar o acesso?');
    http.expectNone((req) => req.url.endsWith('/deactivate'));

    host.querySelector<HTMLButtonElement>('.btn-danger')!.click();
    http.expectOne((req) => req.method === 'POST' && req.url.endsWith('/users/u1/deactivate')).flush({ ...camila, active: false });
    http.expectOne((req) => req.method === 'GET' && req.url.endsWith('/users')).flush(page([camila, bruno]));
  });

  it('locks the email when editing and sends the chosen roles', async () => {
    host.querySelector<HTMLButtonElement>('tbody tr:first-child .btn')!.click();
    fixture.detectChanges();

    const email = host.querySelector<HTMLInputElement>('input[type="email"]')!;
    expect(email.disabled).toBe(true);
    expect(email.value).toBe('camila@clinica.com');

    const [nursingBox, adminBox] = host.querySelectorAll<HTMLInputElement>('.roles input[type="checkbox"]');
    expect(nursingBox.checked).toBe(true);
    adminBox.click();
    fixture.detectChanges();

    host.querySelector<HTMLFormElement>('app-side-panel form')!.dispatchEvent(new Event('submit'));
    const put = http.expectOne((req) => req.method === 'PUT' && req.url.endsWith('/users/u1'));
    expect(put.request.body).toEqual({
      name: 'Camila Torres',
      cpf: null,
      licenseNumber: 'COREN-SP 123',
      roleIds: ['r1', 'r2'],
    });
    put.flush(camila);
    http.expectOne((req) => req.method === 'GET' && req.url.endsWith('/users')).flush(page([camila, bruno]));
  });
});
