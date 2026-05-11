import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { PagedResponse } from '../customers/customer.model';
import { OrderSummary, OrderStatusEvent, ProductStockEvent } from './history.model';

@Injectable({ providedIn: 'root' })
export class HistoryService {
  private readonly baseUrl = environment.apiUrl;

  constructor(private http: HttpClient) {}

  getCustomerOrders(customerId: string, page: number, size: number): Observable<PagedResponse<OrderSummary>> {
    const params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());
    return this.http.get<PagedResponse<OrderSummary>>(`${this.baseUrl}/customers/${customerId}/orders`, { params });
  }

  getOrderStatusHistory(orderId: string, page: number, size: number): Observable<PagedResponse<OrderStatusEvent>> {
    const params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());
    return this.http.get<PagedResponse<OrderStatusEvent>>(`${this.baseUrl}/orders/${orderId}/history`, { params });
  }

  getProductInventoryHistory(productId: string, variantId: string | null, page: number, size: number): Observable<PagedResponse<ProductStockEvent>> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());
    if (variantId !== null) {
      params = params.set('variantId', variantId);
    }
    return this.http.get<PagedResponse<ProductStockEvent>>(`${this.baseUrl}/products/${productId}/history`, { params });
  }
}
