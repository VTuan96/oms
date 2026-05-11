import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Order, OrderDetail, OrderStatus, PagedResponse } from './order.model';

export interface BrokenCartItemInfo {
  cartItemId: string;
  productId: string;
  productName: string;
  variantId: string | null;
  quantity: number;
  voucherCode: string;
  reason: string;
}

export interface BrokenOrderResult {
  orderId: string;
  customerId: string;
  customerName: string;
  orderDate: string;
  brokenItems: BrokenCartItemInfo[];
}

export interface RepairResult {
  repairedCount: number;
  skippedCount: number;
  repairedItems: string[];
  skippedItems: string[];
}

@Injectable({ providedIn: 'root' })
export class OrderService {
  private readonly baseUrl = `${environment.apiUrl}/orders`;

  constructor(private http: HttpClient) {}

  getAll(params?: {
    customerName?: string;
    from?: string;
    to?: string;
    orderId?: string;
    page?: number;
    size?: number;
  }): Observable<PagedResponse<Order>> {
    let httpParams = new HttpParams();
    if (params?.customerName) httpParams = httpParams.set('customerName', params.customerName);
    if (params?.from) httpParams = httpParams.set('from', params.from);
    if (params?.to) httpParams = httpParams.set('to', params.to);
    if (params?.orderId) httpParams = httpParams.set('orderId', params.orderId);
    if (params?.page !== undefined) httpParams = httpParams.set('page', params.page.toString());
    if (params?.size !== undefined) httpParams = httpParams.set('size', params.size.toString());
    return this.http.get<PagedResponse<Order>>(this.baseUrl, { params: httpParams });
  }

  getById(id: string): Observable<{ data: OrderDetail }> {
    return this.http.get<{ data: OrderDetail }>(`${this.baseUrl}/${id}`);
  }

  updateStatus(id: string, status: OrderStatus, reason?: string): Observable<{ data: Order }> {
    return this.http.patch<{ data: Order }>(`${this.baseUrl}/${id}/status`, { status, reason });
  }

  scanBrokenOrders(): Observable<{ data: BrokenOrderResult[] }> {
    return this.http.get<{ data: BrokenOrderResult[] }>(`${environment.apiUrl}/admin/orders/broken-stock`);
  }

  repairOrders(orderIds: string[]): Observable<{ data: RepairResult }> {
    return this.http.post<{ data: RepairResult }>(`${environment.apiUrl}/admin/orders/repair-stock`, { orderIds });
  }
}
