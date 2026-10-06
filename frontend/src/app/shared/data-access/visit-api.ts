import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';
import { VisitResponse } from './visit-api.types';

/** Read side of visits (fichas), used wherever a visit has to be looked up: triage, patient history... */
@Injectable({ providedIn: 'root' })
export class VisitApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/receptions`;

  findById(id: string): Observable<VisitResponse> {
    return this.http.get<VisitResponse>(`${this.baseUrl}/${id}`);
  }

  findByCode(code: string): Observable<VisitResponse> {
    return this.http.get<VisitResponse>(`${this.baseUrl}/by-code/${code}`);
  }

  list(): Observable<VisitResponse[]> {
    return this.http.get<VisitResponse[]>(this.baseUrl);
  }
}
