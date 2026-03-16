import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Customer, CreateCustomerRequest, CustomerImportResult, Page } from '../../core/models';

@Injectable({ providedIn: 'root' })
export class CustomerService {
  private http = inject(HttpClient);
  private url  = `${environment.apiUrl}/customers`;

  list(page = 0, size = 20): Observable<Page<Customer>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<Page<Customer>>(this.url, { params });
  }

  getById(id: string): Observable<Customer> {
    return this.http.get<Customer>(`${this.url}/${id}`);
  }

  create(req: CreateCustomerRequest): Observable<Customer> {
    return this.http.post<Customer>(this.url, req);
  }

  update(id: string, req: CreateCustomerRequest): Observable<Customer> {
    return this.http.put<Customer>(`${this.url}/${id}`, req);
  }

  delete(id: string): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }

  importCustomers(): Observable<CustomerImportResult[]> {
    return this.http.post<CustomerImportResult[]>(`${this.url}/import`, {});
  }

  search(params: { code?: string; type?: string; address?: string; attrKey?: string; attrValue?: string }, page = 0, size = 20): Observable<Page<Customer>> {
    let p = new HttpParams().set('page', page).set('size', size);
    if (params.code?.trim())      p = p.set('code', params.code.trim());
    if (params.type)              p = p.set('type', params.type);
    if (params.address?.trim())   p = p.set('address', params.address.trim());
    if (params.attrKey?.trim())   p = p.set('attrKey', params.attrKey.trim());
    if (params.attrValue?.trim()) p = p.set('attrValue', params.attrValue.trim());
    return this.http.get<Page<Customer>>(this.url, { params: p });
  }

  getAttributeKeys(): Observable<string[]> {
    return this.http.get<string[]>(`${this.url}/attribute-keys`);
  }

  getCustomerTypes(): Observable<string[]> {
    return this.http.get<string[]>(`${this.url}/types`);
  }
}
