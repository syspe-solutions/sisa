import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PatientResponse } from '../../data-access/patient-api.types';
import { TriageResponse } from '../../data-access/triage-api.types';
import { VisitResponse } from '../../data-access/visit-api.types';
import { PatientSummary } from './patient-summary';

const visit: VisitResponse = {
  id: 'v3',
  patientId: 'p1',
  serviceTypeId: 's1',
  callCode: '012',
  arrivedAt: '2026-10-14T09:00:00',
  patientName: 'Maria Silva',
  age: 34,
  sex: 'feminino',
};

const patient: PatientResponse = {
  id: 'p1',
  cpf: '111.111.111-11',
  patientName: 'Maria da Silva',
  age: 34,
  sex: 'feminino',
};

const triage: TriageResponse = {
  id: 't1',
  visitId: 'v3',
  chiefComplaint: 'Dor torácica há 2 horas',
  riskColor: 'ORANGE',
  flowchart: 'Dor Torácica',
  practitionerName: 'Enf. Ana',
  practitionerLicenseNumber: 'COREN-SP 123456',
  classifiedAt: '2026-10-14T09:10:00',
};

describe('PatientSummary', () => {
  let fixture: ComponentFixture<PatientSummary>;
  let http: HttpTestingController;
  let host: HTMLElement;

  async function setup(answers: { triage: TriageResponse | null; history: VisitResponse[]; patientFails?: boolean }) {
    await TestBed.configureTestingModule({
      imports: [PatientSummary],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(PatientSummary);
    fixture.componentRef.setInput('visit', visit);
    host = fixture.nativeElement;
    fixture.detectChanges();

    const patientRequest = http.expectOne((req) => req.method === 'GET' && req.url.endsWith('/patients/p1'));
    if (answers.patientFails) {
      patientRequest.flush(
        { status: 500, error: 'Internal', message: '', details: [] },
        { status: 500, statusText: 'Server Error' },
      );
    } else {
      patientRequest.flush(patient);
    }
    const triageRequest = http.expectOne((req) => req.method === 'GET' && req.url.endsWith('/triages/by-visit/v3'));
    if (answers.triage) {
      triageRequest.flush(answers.triage);
    } else {
      triageRequest.flush(
        { status: 404, error: 'Not found', message: 'Triage not found for visit: v3', details: [] },
        { status: 404, statusText: 'Not Found' },
      );
    }
    http.expectOne((req) => req.method === 'GET' && req.url.endsWith('/patients/p1/visits')).flush(answers.history);
    await fixture.whenStable();
    fixture.detectChanges();
  }

  afterEach(() => http.verify());

  it('shows the registration, the visit and the whole triage', async () => {
    await setup({ triage, history: [] });

    const text = host.textContent!;
    expect(text).toContain('Maria da Silva');
    expect(text).toContain('111.111.111-11');
    expect(text).toContain('34 anos');
    expect(text).toContain('feminino');
    expect(text).toContain('012');
    expect(text).toContain('14/10/2026 09:00');
    expect(text).toContain('Laranja');
    expect(text).toContain('Dor Torácica');
    expect(text).toContain('Dor torácica há 2 horas');
    expect(text).toContain('Enf. Ana · COREN-SP 123456');
    expect(text).toContain('14/10/2026 09:10');
  });

  it('says so when the patient was not triaged', async () => {
    await setup({ triage: null, history: [] });

    expect(host.textContent).toContain('ainda não passou pela triagem');
    expect(host.querySelector('.error-text')).toBeNull();
  });

  it('lists the previous visits, newest first, without the current one', async () => {
    const previous = (id: string, code: string, arrivedAt: string): VisitResponse => ({
      ...visit,
      id,
      callCode: code,
      arrivedAt,
    });
    await setup({
      triage,
      history: [
        previous('v1', '003', '2026-08-01T10:00:00'),
        visit,
        previous('v2', '007', '2026-09-15T14:30:00'),
      ],
    });

    const items = Array.from(host.querySelectorAll('.patient-summary__history li')).map((item) =>
      item.textContent!.replace(/\s+/g, ' ').trim(),
    );
    expect(items).toEqual(['15/09/2026 14:30 — ficha 007', '01/08/2026 10:00 — ficha 003']);
  });

  it('falls back to the visit data when the patient cannot be loaded and says why', async () => {
    await setup({ triage, history: [], patientFails: true });

    expect(host.querySelector('.error-text')!.textContent).toContain('Não foi possível carregar os dados do paciente.');
    expect(host.textContent).toContain('Maria Silva');
    expect(host.textContent).toContain('34 anos');
  });
});
