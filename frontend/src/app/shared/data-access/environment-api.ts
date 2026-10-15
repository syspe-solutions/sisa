import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';
import {
  CreateEnvironmentRequest,
  EnvironmentResponse,
  QueuedVisitResponse,
  UpdateEnvironmentRequest,
} from './environment-api.types';

/** The clinic's environments (reception desk, consultation rooms...) and who waits for each. */
@Injectable({ providedIn: 'root' })
export class EnvironmentApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/environments`;

  list(): Observable<EnvironmentResponse[]> {
    return this.http.get<EnvironmentResponse[]>(this.baseUrl);
  }

  create(request: CreateEnvironmentRequest): Observable<EnvironmentResponse> {
    return this.http.post<EnvironmentResponse>(this.baseUrl, request);
  }

  update(id: string, request: UpdateEnvironmentRequest): Observable<EnvironmentResponse> {
    return this.http.put<EnvironmentResponse>(`${this.baseUrl}/${id}`, request);
  }

  delete(id: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  /** Waiting visits in the order the environment would call them. */
  queue(id: string): Observable<QueuedVisitResponse[]> {
    return this.http.get<QueuedVisitResponse[]>(`${this.baseUrl}/${id}/queue`);
  }
}
