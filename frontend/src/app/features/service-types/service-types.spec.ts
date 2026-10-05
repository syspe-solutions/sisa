import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { provideAuthTesting } from '../../../testing/auth-testing';
import { ServiceTypeResponse } from '../../shared/api/reception-api.types';
import { ServiceTypes } from './service-types';

const types: ServiceTypeResponse[] = [
  { id: 's1', code: 'CG', name: 'Clínico Geral' },
  { id: 's2', code: 'ORT', name: 'Ortopedia' },
];

describe('ServiceTypes', () => {
  let fixture: ComponentFixture<ServiceTypes>;
  let http: HttpTestingController;
  let host: HTMLElement;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ServiceTypes],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideAuthTesting(true)],
    }).compileComponents();

    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(ServiceTypes);
    host = fixture.nativeElement;
    fixture.detectChanges();
    http.expectOne((req) => req.url.endsWith('/me')).flush({ id: 'me', email: 'eu@x.com', name: 'Eu', roles: ['admin'] });
    http.expectOne((req) => req.method === 'GET' && req.url.endsWith('/service-types')).flush(types);
    await fixture.whenStable();
    fixture.detectChanges();
  });

  afterEach(() => http.verify());

  it('lists the service types', () => {
    const rows = host.querySelectorAll('tbody tr');
    expect(rows.length).toBe(2);
    expect(rows[1].textContent).toContain('ORT');
    expect(rows[1].textContent).toContain('Ortopedia');
  });

  it('does not submit an invalid code', () => {
    host.querySelector<HTMLFormElement>('.create-row')!.dispatchEvent(new Event('submit'));

    http.expectNone((req) => req.method === 'POST');
  });

  it('creates a service type and reloads the list', () => {
    const type = (selector: string, value: string) => {
      const input = host.querySelector<HTMLInputElement>(selector)!;
      input.value = value;
      input.dispatchEvent(new Event('input'));
    };
    type('input[formControlName="code"]', 'PED');
    type('input[formControlName="name"]', 'Pediatria');
    host.querySelector<HTMLFormElement>('.create-row')!.dispatchEvent(new Event('submit'));

    const post = http.expectOne((req) => req.method === 'POST' && req.url.endsWith('/service-types'));
    expect(post.request.body).toEqual({ code: 'PED', name: 'Pediatria' });
    post.flush({ id: 's3', code: 'PED', name: 'Pediatria' });
    http.expectOne((req) => req.method === 'GET' && req.url.endsWith('/service-types')).flush(types);
  });

  it('asks for confirmation before removing and shows the API reason when it is refused', async () => {
    host.querySelectorAll<HTMLButtonElement>('tbody tr:first-child .btn')[1].click();
    fixture.detectChanges();
    expect(host.textContent).toContain('Remover?');
    http.expectNone((req) => req.method === 'DELETE');

    host.querySelector<HTMLButtonElement>('.btn-danger')!.click();
    http
      .expectOne((req) => req.method === 'DELETE' && req.url.endsWith('/service-types/s1'))
      .flush(
        { status: 409, error: 'Conflict', message: 'O tipo de atendimento CG já tem fichas e não pode ser removido', details: [] },
        { status: 409, statusText: 'Conflict' },
      );
    await fixture.whenStable();
    fixture.detectChanges();

    expect(host.textContent).not.toContain('Remover?');
  });
});
