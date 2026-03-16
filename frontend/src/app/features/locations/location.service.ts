import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Location, CreateLocationRequest } from '../../core/models';

@Injectable({ providedIn: 'root' })
export class LocationService {
  private http = inject(HttpClient);
  private api  = environment.apiUrl;

  list(siteId: string, page = 0): Observable<any> {
    return this.http.get(`${this.api}/sites/${siteId}/locations?page=${page}&size=50&sort=side,lane,col`);
  }

  getById(siteId: string, id: string): Observable<Location> {
    return this.http.get<Location>(`${this.api}/sites/${siteId}/locations/${id}`);
  }

  create(siteId: string, req: CreateLocationRequest): Observable<Location> {
    return this.http.post<Location>(`${this.api}/sites/${siteId}/locations`, req);
  }

  update(siteId: string, id: string, req: CreateLocationRequest): Observable<Location> {
    return this.http.put<Location>(`${this.api}/sites/${siteId}/locations/${id}`, req);
  }

  delete(siteId: string, id: string): Observable<void> {
    return this.http.delete<void>(`${this.api}/sites/${siteId}/locations/${id}`);
  }

  listSides(siteId: string): Observable<string[]> {
    return this.http.get<string[]>(`${this.api}/sites/${siteId}/locations/sides`);
  }

  addSide(siteId: string, value: string): Observable<string> {
    return this.http.post(`${this.api}/sites/${siteId}/locations/sides`, value,
      { headers: { 'Content-Type': 'text/plain' }, responseType: 'text' });
  }
}
