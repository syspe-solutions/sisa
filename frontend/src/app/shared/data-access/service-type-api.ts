import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';
import { CreateServiceTypeRequest, ServiceTypeResponse } from './service-type-api.types';

/** Service types (Clínico Geral, Ortopedia...) are reference data read by several features. */
@Injectable({ providedIn: 'root' })
export class ServiceTypeApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/service-types`;

  list(): Observable<ServiceTypeResponse[]> {
    return this.http.get<ServiceTypeResponse[]>(this.baseUrl);
  }

  create(request: CreateServiceTypeRequest): Observable<ServiceTypeResponse> {
    return this.http.post<ServiceTypeResponse>(this.baseUrl, request);
  }

  rename(id: string, name: string): Observable<ServiceTypeResponse> {
    return this.http.put<ServiceTypeResponse>(`${this.baseUrl}/${id}`, { name });
  }

  delete(id: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
