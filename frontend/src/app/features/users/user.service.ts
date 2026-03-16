import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { User, CreateUserRequest, CreateAdminUserRequest, Page } from '../../core/models';

@Injectable({ providedIn: 'root' })
export class UserService {
  private http = inject(HttpClient);
  private url  = `${environment.apiUrl}/users`;

  list(page = 0, size = 20): Observable<Page<User>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<Page<User>>(this.url, { params });
  }

  listPlatformUsers(page = 0, size = 20): Observable<Page<User>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<Page<User>>(`${this.url}/platform`, { params });
  }

  getById(id: string): Observable<User> {
    return this.http.get<User>(`${this.url}/${id}`);
  }

  create(req: CreateUserRequest): Observable<User> {
    return this.http.post<User>(this.url, req);
  }

  assignRole(userId: string, siteId: string, role: string): Observable<void> {
    return this.http.post<void>(`${this.url}/${userId}/roles`, { siteId, role });
  }

  revokeRole(userId: string, siteId: string, role: string): Observable<void> {
    return this.http.delete<void>(`${this.url}/${userId}/roles`, {
      body: { siteId, role }
    });
  }

  listAdminTenantUsers(page = 0, size = 20): Observable<Page<User>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<Page<User>>(`${environment.apiUrl}/admin/users`, { params });
  }

  createAdminUser(req: CreateAdminUserRequest): Observable<User> {
    return this.http.post<User>(`${environment.apiUrl}/admin/users`, req);
  }

  deactivate(id: string): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}
