import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AppConfigService } from '../../core/services/app-config.service';
import { Product, PagedResponse, VariantListItem, ProductType, GDiaType } from './product.model';

export interface VariantRequest {
  id: string | null;
  power: number;
  quantity: number;
}

export interface ProductRequest {
  name: string;
  code: string;
  price: number;
  type: ProductType;
  totalQuantity?: number;
  variants: VariantRequest[];
  metadata: Record<string, string>;
  attributes: Record<string, string>;
  dia?: number;
  gdia?: number;
  gdiaType?: GDiaType;
}

@Injectable({ providedIn: 'root' })
export class ProductService {
  private get baseUrl(): string {
    return `${this.config.apiUrl}/products`;
  }

  constructor(private http: HttpClient, private config: AppConfigService) {}

  getAll(params?: {
    name?: string;
    code?: string;
    inStock?: boolean;
    power?: number[];
    type?: ProductType;
    dia?: number;
    gdia?: number;
    gdiaType?: GDiaType;
    page?: number;
    size?: number;
  }): Observable<PagedResponse<Product>> {
    let httpParams = new HttpParams();
    if (params?.name) httpParams = httpParams.set('name', params.name);
    if (params?.code) httpParams = httpParams.set('code', params.code);
    if (params?.inStock !== undefined) httpParams = httpParams.set('inStock', params.inStock.toString());
    if (params?.power && params.power.length > 0) {
      for (const p of params.power) {
        httpParams = httpParams.append('power', p.toString());
      }
    }
    if (params?.type) httpParams = httpParams.set('type', params.type);
    if (params?.dia !== undefined) httpParams = httpParams.set('dia', params.dia.toString());
    if (params?.gdia !== undefined) httpParams = httpParams.set('gdia', params.gdia.toString());
    if (params?.gdiaType) httpParams = httpParams.set('gdiaType', params.gdiaType);
    if (params?.page !== undefined) httpParams = httpParams.set('page', params.page.toString());
    if (params?.size !== undefined) httpParams = httpParams.set('size', params.size.toString());
    return this.http.get<PagedResponse<Product>>(this.baseUrl, { params: httpParams });
  }

  getVariants(params?: {
    name?: string;
    code?: string;
    inStock?: boolean;
    power?: number[];
    page?: number;
    size?: number;
  }): Observable<PagedResponse<VariantListItem>> {
    let httpParams = new HttpParams();
    if (params?.name) httpParams = httpParams.set('name', params.name);
    if (params?.code) httpParams = httpParams.set('code', params.code);
    if (params?.inStock !== undefined) httpParams = httpParams.set('inStock', params.inStock.toString());
    if (params?.power && params.power.length > 0) {
      for (const p of params.power) {
        httpParams = httpParams.append('power', p.toString());
      }
    }
    if (params?.page !== undefined) httpParams = httpParams.set('page', params.page.toString());
    if (params?.size !== undefined) httpParams = httpParams.set('size', params.size.toString());
    return this.http.get<PagedResponse<VariantListItem>>(`${this.baseUrl}/variants`, { params: httpParams });
  }

  getById(id: string): Observable<{ data: Product }> {
    return this.http.get<{ data: Product }>(`${this.baseUrl}/${id}`);
  }

  create(data: ProductRequest): Observable<{ data: Product }> {
    return this.http.post<{ data: Product }>(this.baseUrl, data);
  }

  update(id: string, data: ProductRequest): Observable<{ data: Product }> {
    return this.http.put<{ data: Product }>(`${this.baseUrl}/${id}`, data);
  }

  delete(id: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
