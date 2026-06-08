import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AppConfigService } from '../../core/services/app-config.service';
import { Customer, PagedResponse } from './customer.model';

@Injectable({ providedIn: 'root' })
export class CustomerService {
  private get baseUrl(): string {
    return `${this.config.apiUrl}/customers`;
  }

  constructor(private http: HttpClient, private config: AppConfigService) {}

  getAll(params?: { name?: string; type?: string; page?: number; size?: number }): Observable<PagedResponse<Customer>> {
    let httpParams = new HttpParams();
    if (params?.name) httpParams = httpParams.set('name', params.name);
    if (params?.type) httpParams = httpParams.set('type', params.type);
    if (params?.page !== undefined) httpParams = httpParams.set('page', params.page.toString());
    if (params?.size !== undefined) httpParams = httpParams.set('size', params.size.toString());
    return this.http.get<PagedResponse<Customer>>(this.baseUrl, { params: httpParams });
  }

  getById(id: string): Observable<{ data: Customer }> {
    return this.http.get<{ data: Customer }>(`${this.baseUrl}/${id}`);
  }

  create(data: Partial<Customer>): Observable<{ data: Customer }> {
    return this.http.post<{ data: Customer }>(this.baseUrl, data);
  }

  update(id: string, data: Partial<Customer>): Observable<{ data: Customer }> {
    return this.http.put<{ data: Customer }>(`${this.baseUrl}/${id}`, data);
  }

  delete(id: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  searchByPhone(term: string): Observable<PagedResponse<Customer>> {
    const params = new HttpParams().set('phone', term).set('size', '10');
    return this.http.get<PagedResponse<Customer>>(this.baseUrl, { params });
  }
}
