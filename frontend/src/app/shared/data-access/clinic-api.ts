import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';
import { ClinicResponse, UpdateClinicRequest } from './clinic-api.types';

/** The clinic this installation serves; reading is public, changing it is admin-only. */
@Injectable({ providedIn: 'root' })
export class ClinicApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/clinic`;

  get(): Observable<ClinicResponse> {
    return this.http.get<ClinicResponse>(this.baseUrl);
  }

  update(request: UpdateClinicRequest): Observable<ClinicResponse> {
    return this.http.put<ClinicResponse>(this.baseUrl, request);
  }
}
