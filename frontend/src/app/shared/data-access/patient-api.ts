import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';
import { Page } from '../models/page';
import { PatientRequest, PatientResponse } from './patient-api.types';
import { VisitResponse } from './visit-api.types';

@Injectable({ providedIn: 'root' })
export class PatientApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/patients`;

  findById(id: string): Observable<PatientResponse> {
    return this.http.get<PatientResponse>(`${this.baseUrl}/${id}`);
  }

  search(query: string, page: number, size: number): Observable<Page<PatientResponse>> {
    const params = new HttpParams().set('query', query).set('page', page).set('size', size);
    return this.http.get<Page<PatientResponse>>(this.baseUrl, { params });
  }

  create(request: PatientRequest): Observable<PatientResponse> {
    return this.http.post<PatientResponse>(this.baseUrl, request);
  }

  update(id: string, request: PatientRequest): Observable<PatientResponse> {
    return this.http.put<PatientResponse>(`${this.baseUrl}/${id}`, request);
  }

  visits(id: string): Observable<VisitResponse[]> {
    return this.http.get<VisitResponse[]>(`${this.baseUrl}/${id}/visits`);
  }
}
