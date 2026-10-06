import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../../../environments/environment';
import { Page } from '../../../shared/models/page';
import { CreateUserRequest, RoleResponse, UpdateUserRequest, UserResponse } from './user-api.types';

@Injectable({ providedIn: 'root' })
export class UserApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/users`;

  search(query: string, active: boolean | null, page: number, size: number): Observable<Page<UserResponse>> {
    let params = new HttpParams().set('query', query).set('page', page).set('size', size);
    if (active !== null) params = params.set('active', active);
    return this.http.get<Page<UserResponse>>(this.baseUrl, { params });
  }

  create(request: CreateUserRequest): Observable<UserResponse> {
    return this.http.post<UserResponse>(this.baseUrl, request);
  }

  update(id: string, request: UpdateUserRequest): Observable<UserResponse> {
    return this.http.put<UserResponse>(`${this.baseUrl}/${id}`, request);
  }

  resetPassword(id: string, temporaryPassword: string): Observable<void> {
    return this.http.post<void>(`${this.baseUrl}/${id}/reset-password`, { temporaryPassword });
  }

  activate(id: string): Observable<UserResponse> {
    return this.http.post<UserResponse>(`${this.baseUrl}/${id}/activate`, null);
  }

  deactivate(id: string): Observable<UserResponse> {
    return this.http.post<UserResponse>(`${this.baseUrl}/${id}/deactivate`, null);
  }
}

@Injectable({ providedIn: 'root' })
export class RoleApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/roles`;

  list(): Observable<RoleResponse[]> {
    return this.http.get<RoleResponse[]>(this.baseUrl);
  }
}
