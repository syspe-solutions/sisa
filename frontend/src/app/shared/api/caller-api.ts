import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, switchMap, timer } from 'rxjs';

import { environment } from '../../../environments/environment';
import { CalledPanelItem } from './caller-api.types';

const POLL_INTERVAL_MS = 10_000;

@Injectable({ providedIn: 'root' })
export class CallerApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/calleds`;

  panel(): Observable<CalledPanelItem[]> {
    return this.http.get<CalledPanelItem[]>(`${this.baseUrl}/panel`);
  }

  /** Re-fetches the panel every 10s, starting immediately. */
  pollPanel(): Observable<CalledPanelItem[]> {
    return timer(0, POLL_INTERVAL_MS).pipe(switchMap(() => this.panel()));
  }
}
