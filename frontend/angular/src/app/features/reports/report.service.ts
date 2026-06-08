import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AppConfigService } from '../../core/services/app-config.service';
import { InventoryReportItem, OrderReportSummary, OrderStatus, SalesReportItem } from './report.model';

@Injectable({ providedIn: 'root' })
export class ReportService {
  private get baseUrl(): string {
    return `${this.config.apiUrl}/reports`;
  }

  constructor(private http: HttpClient, private config: AppConfigService) {}

  getOrderSummary(from?: string, to?: string, statuses?: OrderStatus[]): Observable<{ data: OrderReportSummary }> {
    let params = new HttpParams();
    if (from) params = params.set('from', from);
    if (to) params = params.set('to', to);
    if (statuses && statuses.length > 0) {
      statuses.forEach(s => { params = params.append('statuses', s); });
    }
    return this.http.get<{ data: OrderReportSummary }>(`${this.baseUrl}/orders`, { params });
  }

  getInventoryReport(): Observable<{ data: InventoryReportItem[] }> {
    return this.http.get<{ data: InventoryReportItem[] }>(`${this.baseUrl}/inventory`);
  }

  getSalesReport(from?: string, to?: string): Observable<{ data: SalesReportItem[] }> {
    let params: Record<string, string> = {};
    if (from) params['from'] = from;
    if (to) params['to'] = to;
    return this.http.get<{ data: SalesReportItem[] }>(`${this.baseUrl}/sales`, { params });
  }

  downloadCsv(url: string, filename: string): void {
    this.http.get(url, { responseType: 'blob' }).subscribe(blob => {
      const objectUrl = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = objectUrl;
      a.download = filename;
      a.click();
      window.URL.revokeObjectURL(objectUrl);
    });
  }

  exportOrdersCsv(from?: string, to?: string, statuses?: OrderStatus[]): void {
    let params = new HttpParams();
    if (from) params = params.set('from', from);
    if (to) params = params.set('to', to);
    if (statuses && statuses.length > 0) {
      statuses.forEach(s => { params = params.append('statuses', s); });
    }
    const queryString = params.toString();
    const url = queryString
      ? `${this.baseUrl}/orders/export?${queryString}`
      : `${this.baseUrl}/orders/export`;
    this.downloadCsv(url, 'orders-report.csv');
  }

  exportInventoryCsv(): void {
    this.downloadCsv(`${this.baseUrl}/inventory/export`, 'inventory-report.csv');
  }

  exportSalesCsv(from?: string, to?: string): void {
    let url = `${this.baseUrl}/sales/export`;
    const parts: string[] = [];
    if (from) parts.push(`from=${encodeURIComponent(from)}`);
    if (to) parts.push(`to=${encodeURIComponent(to)}`);
    if (parts.length) url += '?' + parts.join('&');
    this.downloadCsv(url, 'sales-report.csv');
  }
}
