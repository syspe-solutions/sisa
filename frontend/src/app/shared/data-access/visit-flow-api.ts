import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';
import { EnvironmentType } from './environment-api.types';
import { JourneyStepResponse, VisitFlowResponse } from './visit-flow-api.types';

/** A visit's journey after it was called: start the attendance, forward it, finish it, read its steps. */
@Injectable({ providedIn: 'root' })
export class VisitFlowApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/visits`;

  start(visitId: string): Observable<VisitFlowResponse> {
    return this.http.post<VisitFlowResponse>(`${this.baseUrl}/${visitId}/start`, {});
  }

  forward(visitId: string, destination: EnvironmentType): Observable<VisitFlowResponse> {
    return this.http.post<VisitFlowResponse>(`${this.baseUrl}/${visitId}/forward`, { destination });
  }

  finish(visitId: string): Observable<VisitFlowResponse> {
    return this.http.post<VisitFlowResponse>(`${this.baseUrl}/${visitId}/finish`, {});
  }

  journey(visitId: string): Observable<JourneyStepResponse[]> {
    return this.http.get<JourneyStepResponse[]>(`${this.baseUrl}/${visitId}/journey`);
  }
}
