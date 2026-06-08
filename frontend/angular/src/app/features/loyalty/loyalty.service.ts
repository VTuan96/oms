import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AppConfigService } from '../../core/services/app-config.service';
import { PagedResponse } from '../customers/customer.model';
import { AdjustPointsRequest, PointTransaction } from './loyalty.model';

@Injectable({ providedIn: 'root' })
export class LoyaltyService {
  private get baseUrl(): string {
    return this.config.apiUrl;
  }

  constructor(private http: HttpClient, private config: AppConfigService) {}

  getTransactionHistory(customerId: string, page: number, size: number): Observable<PagedResponse<PointTransaction>> {
    const params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());
    return this.http.get<PagedResponse<PointTransaction>>(
      `${this.baseUrl}/customers/${customerId}/points/transactions`,
      { params }
    );
  }

  adjustPoints(customerId: string, request: AdjustPointsRequest): Observable<{ data: PointTransaction }> {
    return this.http.post<{ data: PointTransaction }>(
      `${this.baseUrl}/customers/${customerId}/points/adjust`,
      request
    );
  }
}
