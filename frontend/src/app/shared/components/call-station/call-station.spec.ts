import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { provideAuthTesting } from '../../../../testing/auth-testing';
import { EnvironmentResponse } from '../../data-access/environment-api.types';
import { ServiceTypeResponse } from '../../data-access/service-type-api.types';
import { ToastService } from '../toast/toast.service';
import { CallStation } from './call-station';

const types: ServiceTypeResponse[] = [
  { id: 's1', code: 'CG', name: 'Clínico Geral' },
  { id: 's2', code: 'ORT', name: 'Ortopedia' },
];

const environments: EnvironmentResponse[] = [
  { id: 'e1', name: 'Consultório 1', type: 'CONSULTATION_ROOM', active: true, serviceTypeIds: [] },
  { id: 'e2', name: 'Consultório 2', type: 'CONSULTATION_ROOM', active: true, serviceTypeIds: ['s2'] },
  { id: 'e3', name: 'Consultório velho', type: 'CONSULTATION_ROOM', active: false, serviceTypeIds: [] },
  { id: 'e4', name: 'Balcão 1', type: 'RECEPTION', active: true, serviceTypeIds: [] },
];

describe('CallStation', () => {
  let fixture: ComponentFixture<CallStation>;
  let http: HttpTestingController;
  let host: HTMLElement;

  async function setup(mode: 'patient' | 'entrant') {
    localStorage.clear();
    await TestBed.configureTestingModule({
      imports: [CallStation],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideAuthTesting(['admin'])],
    }).compileComponents();

    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(CallStation);
    fixture.componentRef.setInput('mode', mode);
    host = fixture.nativeElement;
    fixture.detectChanges();
    http.expectOne((req) => req.method === 'GET' && req.url.endsWith('/service-types')).flush(types);
    http.expectOne((req) => req.method === 'GET' && req.url.endsWith('/environments')).flush(environments);
    await fixture.whenStable();
    fixture.detectChanges();
  }

  afterEach(() => http.verify());

  /** A called patient is looked up by ticket code so the visit can be moved along. */
  function resolveVisit(code: string, id = 'v-' + code) {
    http
      .expectOne((req) => req.method === 'GET' && req.url.endsWith(`/receptions/by-code/${code}`))
      .flush({
        id,
        patientId: 'p1',
        serviceTypeId: 's1',
        callCode: code,
        arrivedAt: '2026-10-14T09:00:00',
        patientName: 'x',
        age: 1,
        sex: 'F',
      });
    // The patient summary loads as soon as the visit is known.
    fixture.detectChanges();
    http
      .expectOne((req) => req.method === 'GET' && req.url.endsWith('/patients/p1'))
      .flush({ id: 'p1', cpf: '111.111.111-11', patientName: 'Maria Silva', age: 34, sex: 'feminino' });
    http.expectOne((req) => req.method === 'GET' && req.url.endsWith(`/triages/by-visit/${id}`)).flush(
      { status: 404, error: 'Not found', message: 'Triage not found', details: [] },
      { status: 404, statusText: 'Not Found' },
    );
    http.expectOne((req) => req.method === 'GET' && req.url.endsWith('/patients/p1/visits')).flush([]);
  }

  describe('doctor mode (patient)', () => {
    beforeEach(() => setup('patient'));

    it('selects the first service type and calls the next patient by name', () => {
      host.querySelector<HTMLButtonElement>('.call-station__call-next')!.click();

      const call = http.expectOne((req) => req.method === 'POST' && req.url.endsWith('/calleds/CG/next'));
      call.flush({ code: '002', room: 'Clínico Geral', patientName: 'Maria Silva' });
      resolveVisit('002');
      fixture.detectChanges();

      expect(host.textContent).toContain('Maria Silva');
      expect(host.textContent).toContain('Ficha 002');
    });

    it('shows an empty-queue message instead of an error when there is nobody waiting', () => {
      host.querySelector<HTMLButtonElement>('.call-station__call-next')!.click();

      http
        .expectOne((req) => req.method === 'POST' && req.url.endsWith('/calleds/CG/next'))
        .flush(
          { timestamp: '', status: 404, error: 'Not found', message: 'No visit waiting', details: [] },
          { status: 404, statusText: 'Not Found' },
        );
      fixture.detectChanges();

      expect(host.textContent).toContain('Não há pacientes aguardando atendimento.');
    });

    it('recalls the current and the previous patient from the right endpoints', () => {
      const buttons = host.querySelectorAll<HTMLButtonElement>('.call-station__actions .btn');

      buttons[0].click(); // "Chamar anterior"
      http
        .expectOne((req) => req.method === 'POST' && req.url.endsWith('/calleds/CG/previous'))
        .flush({ code: '001', room: 'Clínico Geral', patientName: 'João Souza' });
      resolveVisit('001');

      buttons[2].click(); // "Repetir chamada"
      http
        .expectOne((req) => req.method === 'POST' && req.url.endsWith('/calleds/CG/current'))
        .flush({ code: '002', room: 'Clínico Geral', patientName: 'Maria Silva' });
      resolveVisit('002');
      fixture.detectChanges();

      expect(host.textContent).toContain('Maria Silva');
    });

    it('switching the service type clears the current call', () => {
      host.querySelector<HTMLButtonElement>('.call-station__call-next')!.click();
      http
        .expectOne((req) => req.method === 'POST' && req.url.endsWith('/calleds/CG/next'))
        .flush({ code: '002', room: 'Clínico Geral', patientName: 'Maria Silva' });
      resolveVisit('002');
      fixture.detectChanges();
      expect(host.textContent).toContain('Maria Silva');

      const select = host.querySelector<HTMLSelectElement>('select')!;
      select.value = 'ORT';
      select.dispatchEvent(new Event('change'));
      fixture.detectChanges();

      expect(host.textContent).not.toContain('Maria Silva');
    });

    it('reports an unexpected failure through the toast service', () => {
      const toast = TestBed.inject(ToastService);

      host.querySelector<HTMLButtonElement>('.call-station__call-next')!.click();
      http
        .expectOne((req) => req.method === 'POST' && req.url.endsWith('/calleds/CG/next'))
        .flush(
          { timestamp: '', status: 500, error: 'Internal error', message: '', details: [] },
          { status: 500, statusText: 'Internal Server Error' },
        );

      expect(toast.message()).toBe('Não foi possível chamar. Tente novamente.');
    });
  });

  describe('environments (doctor)', () => {
    beforeEach(() => setup('patient'));

    const environmentSelect = () => host.querySelector<HTMLSelectElement>('select[aria-label="Ambiente"]')!;

    it('offers only the active, non-reception environments that attend the service type', () => {
      const options = Array.from(environmentSelect().options).map((option) => option.textContent!.trim());

      // Consultório 2 only attends Ortopedia (s2); the inactive room and the reception desk are out.
      expect(options).toEqual(['Sem ambiente', 'Consultório 1']);

      const typeSelect = host.querySelector<HTMLSelectElement>('select')!;
      typeSelect.value = 'ORT';
      typeSelect.dispatchEvent(new Event('change'));
      fixture.detectChanges();

      expect(Array.from(environmentSelect().options).map((option) => option.textContent!.trim())).toEqual([
        'Sem ambiente',
        'Consultório 1',
        'Consultório 2',
      ]);
    });

    it('calls from the chosen environment, remembers it and shows its queue', () => {
      environmentSelect().value = 'e1';
      environmentSelect().dispatchEvent(new Event('change'));
      fixture.detectChanges();
      expect(localStorage.getItem('sisa.call-station.environment.patient')).toBe('e1');
      http
        .expectOne((req) => req.method === 'GET' && req.url.endsWith('/environments/e1/queue'))
        .flush([]);

      host.querySelector<HTMLButtonElement>('.call-station__call-next')!.click();
      const call = http.expectOne((req) => req.method === 'POST' && req.url.endsWith('/calleds/CG/next'));
      expect(call.request.params.get('environmentId')).toBe('e1');
      call.flush({ code: '002', room: 'Consultório 1', patientName: 'Maria Silva' });
      resolveVisit('002');
      fixture.detectChanges();
      http
        .expectOne((req) => req.method === 'GET' && req.url.endsWith('/environments/e1/queue'))
        .flush([]);
      fixture.detectChanges();

      expect(host.textContent).toContain('Sala Consultório 1');
    });

    it('calls without an environment when none is chosen', () => {
      host.querySelector<HTMLButtonElement>('.call-station__call-next')!.click();

      const call = http.expectOne((req) => req.method === 'POST' && req.url.endsWith('/calleds/CG/next'));
      expect(call.request.params.has('environmentId')).toBe(false);
      call.flush({ code: '002', room: 'Clínico Geral', patientName: 'Maria Silva' });
      resolveVisit('002');
    });

    it('shows the API reason when the environment refuses the call', () => {
      const toast = TestBed.inject(ToastService);
      host.querySelector<HTMLButtonElement>('.call-station__call-next')!.click();

      http
        .expectOne((req) => req.method === 'POST' && req.url.endsWith('/calleds/CG/next'))
        .flush(
          { timestamp: '', status: 409, error: 'Conflict', message: 'O ambiente Consultório 1 está desativado', details: [] },
          { status: 409, statusText: 'Conflict' },
        );

      expect(toast.message()).toBe('O ambiente Consultório 1 está desativado');
    });
  });

  describe('visit flow (doctor)', () => {
    beforeEach(() => setup('patient'));

    it('moves the called patient along: start, forward and finish', () => {
      host.querySelector<HTMLButtonElement>('.call-station__call-next')!.click();
      http
        .expectOne((req) => req.method === 'POST' && req.url.endsWith('/calleds/CG/next'))
        .flush({ code: '002', room: 'Clínico Geral', patientName: 'Maria Silva' });
      resolveVisit('002', 'v1');
      fixture.detectChanges();

      const actions = host.querySelectorAll<HTMLButtonElement>('.visit-flow-actions .btn');
      actions[0].click(); // "Iniciar atendimento"
      http
        .expectOne((req) => req.method === 'POST' && req.url.endsWith('/visits/v1/start'))
        .flush({ id: 'v1', callCode: '002', status: 'IN_ATTENDANCE', destination: null, calledEnvironmentId: null, patientName: 'Maria Silva' });
      fixture.detectChanges();
      expect(host.textContent).toContain('Em atendimento');

      host.querySelectorAll<HTMLButtonElement>('.visit-flow-actions .btn')[2].click(); // "Encaminhar"
      const forward = http.expectOne((req) => req.method === 'POST' && req.url.endsWith('/visits/v1/forward'));
      expect(forward.request.body).toEqual({ destination: 'COLLECTION_ROOM' });
      forward.flush({ id: 'v1', callCode: '002', status: 'WAITING', destination: 'COLLECTION_ROOM', calledEnvironmentId: null, patientName: 'Maria Silva' });
      fixture.detectChanges();
      expect(host.textContent).toContain('Aguardando');
    });

    it('shows the API reason when a move is refused', () => {
      const toast = TestBed.inject(ToastService);
      host.querySelector<HTMLButtonElement>('.call-station__call-next')!.click();
      http
        .expectOne((req) => req.method === 'POST' && req.url.endsWith('/calleds/CG/next'))
        .flush({ code: '002', room: 'Clínico Geral', patientName: 'Maria Silva' });
      resolveVisit('002', 'v1');
      fixture.detectChanges();

      host.querySelectorAll<HTMLButtonElement>('.visit-flow-actions .btn')[1].click(); // "Finalizar"
      http
        .expectOne((req) => req.method === 'POST' && req.url.endsWith('/visits/v1/finish'))
        .flush(
          { timestamp: '', status: 409, error: 'Conflict', message: 'A ficha 002 está em WAITING e não pode ser finalizada', details: [] },
          { status: 409, statusText: 'Conflict' },
        );

      expect(toast.message()).toBe('A ficha 002 está em WAITING e não pode ser finalizada');
    });

    it('loads the journey of the called visit on demand', () => {
      host.querySelector<HTMLButtonElement>('.call-station__call-next')!.click();
      http
        .expectOne((req) => req.method === 'POST' && req.url.endsWith('/calleds/CG/next'))
        .flush({ code: '002', room: 'Clínico Geral', patientName: 'Maria Silva' });
      resolveVisit('002', 'v1');
      fixture.detectChanges();

      host.querySelector<HTMLButtonElement>('.call-station__journey .btn')!.click();
      fixture.detectChanges();
      return fixture.whenStable().then(() => {
        http
          .expectOne((req) => req.method === 'GET' && req.url.endsWith('/visits/v1/journey'))
          .flush([
            { type: 'CHECKED_IN', occurredAt: '2026-10-14T09:00:00', environmentId: null, environmentName: null, destination: null, secondsSincePrevious: 0 },
            { type: 'CALLED', occurredAt: '2026-10-14T09:12:00', environmentId: 'e1', environmentName: 'Consultório 1', destination: null, secondsSincePrevious: 720 },
          ]);
        fixture.detectChanges();

        expect(host.textContent).toContain('Chegada registrada');
        expect(host.textContent).toContain('Chamado — Consultório 1');
        expect(host.textContent).toContain('+12 min');
      });
    });
  });

  describe('counter mode (entrant)', () => {
    beforeEach(() => setup('entrant'));

    it('calls the next ticket by its code alone, with no patient name', () => {
      host.querySelector<HTMLButtonElement>('.call-station__call-next')!.click();

      const call = http.expectOne(
        (req) => req.method === 'POST' && req.url.endsWith('/calleds/entrants/CG/next'),
      );
      call.flush({ code: '009', room: 'Clínico Geral', patientName: null });
      fixture.detectChanges();

      expect(host.textContent).toContain('009');
      expect(host.textContent).toContain('Dirija-se ao balcão');
    });

    it('offers only reception environments and calls the ticket to the chosen one', () => {
      const select = host.querySelector<HTMLSelectElement>('select[aria-label="Ambiente"]')!;
      expect(Array.from(select.options).map((option) => option.textContent!.trim())).toEqual([
        'Sem ambiente',
        'Balcão 1',
      ]);
      select.value = 'e4';
      select.dispatchEvent(new Event('change'));

      host.querySelector<HTMLButtonElement>('.call-station__call-next')!.click();

      const call = http.expectOne(
        (req) => req.method === 'POST' && req.url.endsWith('/calleds/entrants/CG/next'),
      );
      expect(call.request.params.get('environmentId')).toBe('e4');
      call.flush({ code: '009', room: 'Balcão 1', patientName: null });
    });

    it('shows the ticket-specific empty-queue message', () => {
      host.querySelector<HTMLButtonElement>('.call-station__call-next')!.click();

      http
        .expectOne((req) => req.method === 'POST' && req.url.endsWith('/calleds/entrants/CG/next'))
        .flush(
          { timestamp: '', status: 404, error: 'Not found', message: 'No ticket waiting', details: [] },
          { status: 404, statusText: 'Not Found' },
        );
      fixture.detectChanges();

      expect(host.textContent).toContain('Não há fichas aguardando chamada.');
    });
  });
});
