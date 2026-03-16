import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Item, CreateItemRequest, ItemImportResult, Page } from '../../core/models';

@Injectable({ providedIn: 'root' })
export class ItemService {
  private http = inject(HttpClient);
  private url  = `${environment.apiUrl}/items`;

  list(page = 0, size = 20): Observable<Page<Item>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<Page<Item>>(this.url, { params });
  }

  getById(id: string): Observable<Item> {
    return this.http.get<Item>(`${this.url}/${id}`);
  }

  create(req: CreateItemRequest): Observable<Item> {
    return this.http.post<Item>(this.url, req);
  }

  update(id: string, req: CreateItemRequest): Observable<Item> {
    return this.http.put<Item>(`${this.url}/${id}`, req);
  }

  delete(id: string): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }

  importItems(): Observable<ItemImportResult[]> {
    return this.http.post<ItemImportResult[]>(`${this.url}/import`, {});
  }
}
