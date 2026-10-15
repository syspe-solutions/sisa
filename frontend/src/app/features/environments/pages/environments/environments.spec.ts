import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { provideAuthTesting } from '../../../../../testing/auth-testing';
import { ToastService } from '../../../../shared/components/toast/toast.service';
import { EnvironmentResponse } from '../../../../shared/data-access/environment-api.types';
import { ServiceTypeResponse } from '../../../../shared/data-access/service-type-api.types';
import { Environments } from './environments';

const serviceTypes: ServiceTypeResponse[] = [
  { id: 's1', code: 'CG', name: 'Clínico Geral' },
  { id: 's2', code: 'COL', name: 'Coleta' },
];

const environments: EnvironmentResponse[] = [
  { id: 'e1', name: 'Consultório 1', type: 'CONSULTATION_ROOM', active: true, serviceTypeIds: [] },
  { id: 'e2', name: 'Sala de Coleta', type: 'COLLECTION_ROOM', active: false, serviceTypeIds: ['s2'] },
];

describe('Environments', () => {
  let fixture: ComponentFixture<Environments>;
  let http: HttpTestingController;
  let host: HTMLElement;

  const flushLists = () => {
    http.expectOne((req) => req.method === 'GET' && req.url.endsWith('/environments')).flush(environments);
    http.expectOne((req) => req.method === 'GET' && req.url.endsWith('/service-types')).flush(serviceTypes);
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Environments],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideAuthTesting(['admin'])],
    }).compileComponents();

    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(Environments);
    host = fixture.nativeElement;
    fixture.detectChanges();
    flushLists();
    await fixture.whenStable();
    fixture.detectChanges();
  });

  afterEach(() => http.verify());

  const type = (selector: string, value: string) => {
    const input = host.querySelector<HTMLInputElement>(selector)!;
    input.value = value;
    input.dispatchEvent(new Event('input'));
  };

  it('lists the environments with their kind, what they attend and their status', () => {
    const rows = host.querySelectorAll('tbody tr');

    expect(rows.length).toBe(2);
    expect(rows[0].textContent).toContain('Consultório 1');
    expect(rows[0].textContent).toContain('Todos os atendimentos');
    expect(rows[0].textContent).toContain('Ativo');
    expect(rows[1].textContent).toContain('Sala de coleta');
    expect(rows[1].textContent).toContain('Coleta');
    expect(rows[1].textContent).toContain('Inativo');
  });

  it('does not submit an environment without a name', () => {
    host.querySelector<HTMLButtonElement>('.toolbar .btn--primary')!.click();
    fixture.detectChanges();

    host.querySelector<HTMLFormElement>('.form-stack')!.dispatchEvent(new Event('submit'));

    http.expectNone((req) => req.method === 'POST');
  });

  it('creates an environment limited to the chosen service types and reloads the list', () => {
    host.querySelector<HTMLButtonElement>('.toolbar .btn--primary')!.click();
    fixture.detectChanges();
    type('input[formControlName="name"]', '  Sala de Coleta 2 ');
    const select = host.querySelector<HTMLSelectElement>('select[formControlName="type"]')!;
    select.value = 'COLLECTION_ROOM';
    select.dispatchEvent(new Event('change'));
    const checkbox = host.querySelectorAll<HTMLInputElement>('.environments__service-types input[type="checkbox"]')[1];
    checkbox.checked = true;
    checkbox.dispatchEvent(new Event('change'));
    host.querySelector<HTMLFormElement>('.form-stack')!.dispatchEvent(new Event('submit'));

    const post = http.expectOne((req) => req.method === 'POST' && req.url.endsWith('/environments'));
    expect(post.request.body).toEqual({ name: 'Sala de Coleta 2', type: 'COLLECTION_ROOM', serviceTypeIds: ['s2'] });
    post.flush({ id: 'e3', name: 'Sala de Coleta 2', type: 'COLLECTION_ROOM', active: true, serviceTypeIds: ['s2'] });
    flushLists();
  });

  it('shows the API reason when the name is already taken', async () => {
    host.querySelector<HTMLButtonElement>('.toolbar .btn--primary')!.click();
    fixture.detectChanges();
    type('input[formControlName="name"]', 'Consultório 1');
    host.querySelector<HTMLFormElement>('.form-stack')!.dispatchEvent(new Event('submit'));

    http
      .expectOne((req) => req.method === 'POST')
      .flush(
        { status: 409, error: 'Conflict', message: 'Já existe um ambiente chamado Consultório 1', details: [] },
        { status: 409, statusText: 'Conflict' },
      );
    await fixture.whenStable();
    fixture.detectChanges();

    expect(host.querySelector('.error-text')!.textContent).toContain('Já existe um ambiente chamado Consultório 1');
  });

  it('edits an environment, sending its active flag', () => {
    host.querySelectorAll<HTMLButtonElement>('tbody tr:first-child .btn')[0].click(); // "Editar"
    fixture.detectChanges();
    type('input[formControlName="name"]', 'Consultório Azul');
    host.querySelector<HTMLFormElement>('.form-stack')!.dispatchEvent(new Event('submit'));

    const put = http.expectOne((req) => req.method === 'PUT' && req.url.endsWith('/environments/e1'));
    expect(put.request.body).toEqual({
      name: 'Consultório Azul',
      type: 'CONSULTATION_ROOM',
      active: true,
      serviceTypeIds: [],
    });
    put.flush({ ...environments[0], name: 'Consultório Azul' });
    flushLists();
  });

  it('activates an inactive environment keeping everything else', () => {
    host.querySelectorAll<HTMLButtonElement>('tbody tr:nth-child(2) .btn')[1].click(); // "Ativar"

    const put = http.expectOne((req) => req.method === 'PUT' && req.url.endsWith('/environments/e2'));
    expect(put.request.body).toEqual({
      name: 'Sala de Coleta',
      type: 'COLLECTION_ROOM',
      active: true,
      serviceTypeIds: ['s2'],
    });
    put.flush({ ...environments[1], active: true });
    flushLists();
  });

  it('asks for confirmation before removing and tells to deactivate when the API refuses', async () => {
    const toast = TestBed.inject(ToastService);
    host.querySelectorAll<HTMLButtonElement>('tbody tr:first-child .btn')[2].click(); // "Remover"
    fixture.detectChanges();
    expect(host.textContent).toContain('Remover?');
    http.expectNone((req) => req.method === 'DELETE');

    host.querySelector<HTMLButtonElement>('.btn--danger')!.click();
    http
      .expectOne((req) => req.method === 'DELETE' && req.url.endsWith('/environments/e1'))
      .flush(
        { status: 409, error: 'Conflict', message: 'O ambiente Consultório 1 já recebeu chamadas e não pode ser removido; desative-o', details: [] },
        { status: 409, statusText: 'Conflict' },
      );
    await fixture.whenStable();
    fixture.detectChanges();

    expect(host.textContent).not.toContain('Remover?');
    expect(toast.message()).toContain('desative-o');
  });
});
