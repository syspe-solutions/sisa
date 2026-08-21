import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';
import { CreateReceptionRequest, ServiceTypeResponse, VisitResponse } from './reception-api.types';

@Injectable({ providedIn: 'root' })
export class ReceptionApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/receptions`;

  create(request: CreateReceptionRequest): Observable<VisitResponse> {
    return this.http.post<VisitResponse>(this.baseUrl, request);
  }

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

@Injectable({ providedIn: 'root' })
export class ServiceTypeApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/service-types`;

  list(): Observable<ServiceTypeResponse[]> {
    return this.http.get<ServiceTypeResponse[]>(this.baseUrl);
  }
}
