import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';
import { CalledPanelItem } from './call-api.types';

/**
 * Triggers calls into the shared panel (see `CallerApi.streamPanel`): the counter calling
 * entrants by their ticket code, and the doctor calling already-registered patients by name.
 */
@Injectable({ providedIn: 'root' })
export class CallApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/calleds`;

  /** `environmentId` is where the person is called to; leave it out to call without picking an environment. */
  callNextPatient(serviceTypeCode: string, environmentId?: string): Observable<CalledPanelItem> {
    return this.http.post<CalledPanelItem>(`${this.baseUrl}/${serviceTypeCode}/next`, {}, this.environmentParams(environmentId));
  }

  callCurrentPatient(serviceTypeCode: string): Observable<CalledPanelItem> {
    return this.http.post<CalledPanelItem>(`${this.baseUrl}/${serviceTypeCode}/current`, {});
  }

  callPreviousPatient(serviceTypeCode: string): Observable<CalledPanelItem> {
    return this.http.post<CalledPanelItem>(`${this.baseUrl}/${serviceTypeCode}/previous`, {});
  }

  callNextEntrant(serviceTypeCode: string, environmentId?: string): Observable<CalledPanelItem> {
    return this.http.post<CalledPanelItem>(
      `${this.baseUrl}/entrants/${serviceTypeCode}/next`,
      {},
      this.environmentParams(environmentId),
    );
  }

  callCurrentEntrant(serviceTypeCode: string): Observable<CalledPanelItem> {
    return this.http.post<CalledPanelItem>(`${this.baseUrl}/entrants/${serviceTypeCode}/current`, {});
  }

  callPreviousEntrant(serviceTypeCode: string): Observable<CalledPanelItem> {
    return this.http.post<CalledPanelItem>(`${this.baseUrl}/entrants/${serviceTypeCode}/previous`, {});
  }

  private environmentParams(environmentId?: string): { params?: { environmentId: string } } {
    return environmentId ? { params: { environmentId } } : {};
  }
}
