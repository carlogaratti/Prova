import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Tenant, CreateTenantRequest, Page } from '../../core/models';

@Injectable({ providedIn: 'root' })
export class TenantService {
  private http = inject(HttpClient);
  private url  = `${environment.apiUrl}/admin/tenants`;

  list(page = 0, size = 20): Observable<Page<Tenant>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<Page<Tenant>>(this.url, { params });
  }

  getById(id: string): Observable<Tenant> {
    return this.http.get<Tenant>(`${this.url}/${id}`);
  }

  create(req: CreateTenantRequest): Observable<Tenant> {
    return this.http.post<Tenant>(this.url, req);
  }

  deactivate(id: string): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}
