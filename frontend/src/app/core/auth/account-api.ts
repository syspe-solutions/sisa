import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';
import { MeResponse } from './account-api.types';

@Injectable({ providedIn: 'root' })
export class AccountApi {
  private readonly http = inject(HttpClient);

  /** 401 when nobody is signed in. */
  me(): Observable<MeResponse> {
    return this.http.get<MeResponse>(`${environment.apiUrl}/me`);
  }

  login(email: string, password: string): Observable<MeResponse> {
    return this.http.post<MeResponse>(`${environment.apiUrl}/auth/login`, { email, password });
  }

  logout(): Observable<void> {
    return this.http.post<void>(`${environment.apiUrl}/auth/logout`, null);
  }

  changePassword(currentPassword: string, newPassword: string): Observable<void> {
    return this.http.post<void>(`${environment.apiUrl}/auth/change-password`, { currentPassword, newPassword });
  }
}
