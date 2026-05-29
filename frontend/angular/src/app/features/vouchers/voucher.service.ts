import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Voucher, VoucherApplication, VoucherRequest, ApplyVoucherRequest, GiftCategory } from './voucher.model';

@Injectable({ providedIn: 'root' })
export class VoucherService {
  private readonly baseUrl = `${environment.apiUrl}/vouchers`;
  private readonly basketUrl = `${environment.apiUrl}/baskets`;

  constructor(private http: HttpClient) {}

  getAll(code?: string, status?: string, giftCategory?: GiftCategory): Observable<{ data: Voucher[] }> {
    let params = new HttpParams();
    if (code) params = params.set('code', code);
    if (status) params = params.set('status', status);
    if (giftCategory) params = params.set('giftCategory', giftCategory);
    return this.http.get<{ data: Voucher[] }>(this.baseUrl, { params });
  }

  getById(id: string): Observable<{ data: Voucher }> {
    return this.http.get<{ data: Voucher }>(`${this.baseUrl}/${id}`);
  }

  getByCode(code: string): Observable<{ data: Voucher }> {
    return this.http.get<{ data: Voucher }>(`${this.baseUrl}/${code}`);
  }

  create(request: VoucherRequest): Observable<{ data: Voucher }> {
    return this.http.post<{ data: Voucher }>(this.baseUrl, request);
  }

  update(id: string, request: Partial<VoucherRequest>): Observable<{ data: Voucher }> {
    return this.http.put<{ data: Voucher }>(`${this.baseUrl}/${id}`, request);
  }

  deactivate(id: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  applyToBasketItem(basketItemId: string, request: ApplyVoucherRequest): Observable<{ data: VoucherApplication }> {
    return this.http.post<{ data: VoucherApplication }>(
      `${this.basketUrl}/${basketItemId}/voucher`,
      request
    );
  }

  removeFromBasketItem(basketItemId: string): Observable<void> {
    return this.http.delete<void>(`${this.basketUrl}/${basketItemId}/voucher`);
  }
}
