import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';
import { CreateTriageRequest, TriageResponse } from './triage-api.types';

@Injectable({ providedIn: 'root' })
export class TriageApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/triages`;

  create(request: CreateTriageRequest): Observable<TriageResponse> {
    return this.http.post<TriageResponse>(this.baseUrl, request);
  }

  findById(id: string): Observable<TriageResponse> {
    return this.http.get<TriageResponse>(`${this.baseUrl}/${id}`);
  }

  /** The triage recorded for a visit; 404 when the person was not triaged. */
  findByVisitId(visitId: string): Observable<TriageResponse> {
    return this.http.get<TriageResponse>(`${this.baseUrl}/by-visit/${visitId}`);
  }

  list(): Observable<TriageResponse[]> {
    return this.http.get<TriageResponse[]>(this.baseUrl);
  }
}
