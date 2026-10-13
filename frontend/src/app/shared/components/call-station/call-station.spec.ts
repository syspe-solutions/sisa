import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { provideAuthTesting } from '../../../../testing/auth-testing';
import { ServiceTypeResponse } from '../../data-access/service-type-api.types';
import { ToastService } from '../toast/toast.service';
import { CallStation } from './call-station';

const types: ServiceTypeResponse[] = [
  { id: 's1', code: 'CG', name: 'Clínico Geral' },
  { id: 's2', code: 'ORT', name: 'Ortopedia' },
];

describe('CallStation', () => {
  let fixture: ComponentFixture<CallStation>;
  let http: HttpTestingController;
  let host: HTMLElement;

  async function setup(mode: 'patient' | 'entrant') {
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
    await fixture.whenStable();
    fixture.detectChanges();
  }

  afterEach(() => http.verify());

  describe('doctor mode (patient)', () => {
    beforeEach(() => setup('patient'));

    it('selects the first service type and calls the next patient by name', () => {
      host.querySelector<HTMLButtonElement>('.call-station__call-next')!.click();

      const call = http.expectOne((req) => req.method === 'POST' && req.url.endsWith('/calleds/CG/next'));
      call.flush({ code: '002', room: 'Clínico Geral', patientName: 'Maria Silva' });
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

      buttons[2].click(); // "Repetir chamada"
      http
        .expectOne((req) => req.method === 'POST' && req.url.endsWith('/calleds/CG/current'))
        .flush({ code: '002', room: 'Clínico Geral', patientName: 'Maria Silva' });
      fixture.detectChanges();

      expect(host.textContent).toContain('Maria Silva');
    });

    it('switching the service type clears the current call', () => {
      host.querySelector<HTMLButtonElement>('.call-station__call-next')!.click();
      http
        .expectOne((req) => req.method === 'POST' && req.url.endsWith('/calleds/CG/next'))
        .flush({ code: '002', room: 'Clínico Geral', patientName: 'Maria Silva' });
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
