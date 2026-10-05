import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { provideAuthTesting } from '../../../testing/auth-testing';
import { Page } from '../../shared/api/page.types';
import { PatientResponse } from '../../shared/api/patient-api.types';
import { Patients } from './patients';

const maria: PatientResponse = {
  id: 'p1',
  cpf: '123.456.789-01',
  patientName: 'Maria Silva',
  age: 34,
  sex: 'feminino',
};

function page(items: PatientResponse[]): Page<PatientResponse> {
  return { items, page: 0, size: 15, totalElements: items.length, totalPages: 1 };
}

describe('Patients', () => {
  let fixture: ComponentFixture<Patients>;
  let http: HttpTestingController;
  let host: HTMLElement;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Patients],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideAuthTesting(true)],
    }).compileComponents();

    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(Patients);
    host = fixture.nativeElement;
    fixture.detectChanges();

    http.expectOne((req) => req.url.endsWith('/me')).flush({ id: 'me', email: 'eu@x.com', name: 'Eu', roles: ['recepcao'] });
    http.expectOne((req) => req.url.endsWith('/service-types')).flush([]);
    http.expectOne((req) => req.url.endsWith('/patients')).flush(page([maria]));
    await fixture.whenStable();
    fixture.detectChanges();
  });

  afterEach(() => http.verify());

  it('lists the patients returned by the API', () => {
    expect(host.textContent).toContain('Maria Silva');
    expect(host.textContent).toContain('123.456.789-01');
  });

  it('shows an empty state when nothing matches', async () => {
    fixture = TestBed.createComponent(Patients);
    fixture.detectChanges();
    http.expectOne((req) => req.url.endsWith('/service-types')).flush([]);
    http.expectOne((req) => req.url.endsWith('/patients')).flush(page([]));
    await fixture.whenStable();
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Nenhum paciente encontrado');
  });

  it('opens an existing patient with their data and loads the visit history', async () => {
    host.querySelector<HTMLButtonElement>('tbody .btn')!.click();
    fixture.detectChanges();

    const history = http.expectOne((req) => req.url.endsWith('/patients/p1/visits'));
    history.flush([]);
    await fixture.whenStable();
    fixture.detectChanges();

    expect(host.querySelector<HTMLInputElement>('input[formControlName="patientName"]')!.value).toBe('Maria Silva');
    expect(host.textContent).toContain('Nenhuma ficha emitida');
  });

  it('creates a patient with the masked CPF and reloads the list', async () => {
    host.querySelector<HTMLButtonElement>('.toolbar .btn-primary')!.click();
    fixture.detectChanges();

    const type = (selector: string, value: string) => {
      const input = host.querySelector<HTMLInputElement>(selector)!;
      input.value = value;
      input.dispatchEvent(new Event('input'));
    };
    type('input[formControlName="cpf"]', '98765432100');
    type('input[formControlName="patientName"]', 'João Souza');
    type('input[formControlName="age"]', '40');
    const sex = host.querySelector<HTMLSelectElement>('select[formControlName="sex"]')!;
    sex.value = 'masculino';
    sex.dispatchEvent(new Event('change'));
    fixture.detectChanges();

    host.querySelector<HTMLFormElement>('app-side-panel form')!.dispatchEvent(new Event('submit'));

    const post = http.expectOne((req) => req.method === 'POST' && req.url.endsWith('/patients'));
    expect(post.request.body).toEqual({
      cpf: '987.654.321-00',
      patientName: 'João Souza',
      age: 40,
      sex: 'masculino',
    });
    post.flush({ ...maria, id: 'p2', cpf: '987.654.321-00', patientName: 'João Souza' });

    http.expectOne((req) => req.method === 'GET' && req.url.endsWith('/patients')).flush(page([maria]));
  });

  it('shows the API error inside the panel when saving fails', async () => {
    host.querySelector<HTMLButtonElement>('.toolbar .btn-primary')!.click();
    fixture.detectChanges();
    const type = (selector: string, value: string) => {
      const input = host.querySelector<HTMLInputElement>(selector)!;
      input.value = value;
      input.dispatchEvent(new Event('input'));
    };
    type('input[formControlName="cpf"]', '12345678901');
    type('input[formControlName="patientName"]', 'Maria Duplicada');
    type('input[formControlName="age"]', '30');
    const sex = host.querySelector<HTMLSelectElement>('select[formControlName="sex"]')!;
    sex.value = 'feminino';
    sex.dispatchEvent(new Event('change'));
    fixture.detectChanges();

    host.querySelector<HTMLFormElement>('app-side-panel form')!.dispatchEvent(new Event('submit'));
    http
      .expectOne((req) => req.method === 'POST')
      .flush(
        { status: 409, error: 'Conflict', message: 'Já existe um paciente com o CPF 123.456.789-01', details: [] },
        { status: 409, statusText: 'Conflict' },
      );
    await fixture.whenStable();
    fixture.detectChanges();

    expect(host.querySelector('app-side-panel .error-text')!.textContent).toContain('Já existe um paciente');
  });
});
