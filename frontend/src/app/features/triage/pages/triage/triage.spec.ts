import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { provideAuthTesting } from '../../../../../testing/auth-testing';
import { Triage } from './triage';

describe('Triage', () => {
  let component: Triage;
  let fixture: ComponentFixture<Triage>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Triage],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideAuthTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(Triage);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
