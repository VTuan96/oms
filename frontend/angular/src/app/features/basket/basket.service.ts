import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { BasketItem } from './basket.model';

export interface OrderResponse {
  id: string;
  customerId: string;
  totalPrice: number;
  totalQuantity: number;
  status: string;
}

@Injectable({ providedIn: 'root' })
export class BasketService {
  private readonly baseUrl = `${environment.apiUrl}/baskets`;

  constructor(private http: HttpClient) {}

  getItems(): Observable<{ data: BasketItem[] }> {
    return this.http.get<{ data: BasketItem[] }>(this.baseUrl);
  }

  addItem(productId: string, variantId?: string): Observable<{ data: BasketItem }> {
    return this.http.post<{ data: BasketItem }>(this.baseUrl, { productId, variantId: variantId ?? null });
  }

  removeItem(id: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  clearBasket(): Observable<void> {
    return this.http.delete<void>(this.baseUrl);
  }

  convertToOrder(customerId: string, note?: string, date?: string): Observable<{ data: OrderResponse }> {
    return this.http.post<{ data: OrderResponse }>(`${this.baseUrl}/convert`, {
      customerId,
      note,
      date: date || undefined,
    });
  }
}
