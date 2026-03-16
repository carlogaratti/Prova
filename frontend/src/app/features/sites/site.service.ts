import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Site, CreateSiteRequest, Page } from '../../core/models';

@Injectable({ providedIn: 'root' })
export class SiteService {
  private http = inject(HttpClient);
  private url  = `${environment.apiUrl}/sites`;

  list(page = 0, size = 20): Observable<Page<Site>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<Page<Site>>(this.url, { params });
  }

  getById(id: string): Observable<Site> {
    return this.http.get<Site>(`${this.url}/${id}`);
  }

  getBySlug(slug: string): Observable<Site> {
    return this.http.get<Site>(`${this.url}/slug/${slug}`);
  }

  create(req: CreateSiteRequest): Observable<Site> {
    return this.http.post<Site>(this.url, req);
  }

  update(id: string, req: CreateSiteRequest): Observable<Site> {
    return this.http.put<Site>(`${this.url}/${id}`, req);
  }

  deactivate(id: string): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}
