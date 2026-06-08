import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AppConfigService } from '../../core/services/app-config.service';
import {
  InventoryOperationResponse,
  InventoryRecordDetail,
  InventoryRecordSummary,
  InventoryRequest,
  InventoryType,
  PagedResponse,
} from './inventory.model';

@Injectable({ providedIn: 'root' })
export class InventoryService {
  private get baseUrl(): string {
    return `${this.config.apiUrl}/inventory`;
  }

  constructor(private http: HttpClient, private config: AppConfigService) {}

  submit(
    metadata: InventoryRequest,
    file: File
  ): Observable<{ data: InventoryOperationResponse }> {
    const formData = new FormData();
    formData.append('metadata', new Blob([JSON.stringify(metadata)], { type: 'application/json' }));
    formData.append('file', file);
    return this.http.post<{ data: InventoryOperationResponse }>(this.baseUrl, formData);
  }

  getAll(params?: {
    type?: InventoryType;
    page?: number;
    size?: number;
  }): Observable<PagedResponse<InventoryRecordSummary>> {
    let httpParams = new HttpParams();
    if (params?.type) httpParams = httpParams.set('type', params.type);
    if (params?.page !== undefined) httpParams = httpParams.set('page', params.page.toString());
    if (params?.size !== undefined) httpParams = httpParams.set('size', params.size.toString());
    return this.http.get<PagedResponse<InventoryRecordSummary>>(this.baseUrl, { params: httpParams });
  }

  getById(id: string): Observable<{ data: InventoryRecordDetail }> {
    return this.http.get<{ data: InventoryRecordDetail }>(`${this.baseUrl}/${id}`);
  }

  reupload(id: string, file: File): Observable<{ data: InventoryOperationResponse }> {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.put<{ data: InventoryOperationResponse }>(`${this.baseUrl}/${id}`, formData);
  }
}
