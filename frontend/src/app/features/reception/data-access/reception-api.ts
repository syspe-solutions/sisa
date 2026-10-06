import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../../../environments/environment';
import { VisitResponse } from '../../../shared/data-access/visit-api.types';
import { CreateReceptionRequest } from './reception-api.types';

/** Check-in: registers the patient and completes (or issues) the visit. */
@Injectable({ providedIn: 'root' })
export class ReceptionApi {
  private readonly http = inject(HttpClient);

  create(request: CreateReceptionRequest): Observable<VisitResponse> {
    return this.http.post<VisitResponse>(`${environment.apiUrl}/receptions`, request);
  }
}
