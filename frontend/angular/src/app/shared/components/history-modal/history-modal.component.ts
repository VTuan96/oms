import { Component, Inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatDialogModule, MatDialogRef, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { Router } from '@angular/router';
import { Observable } from 'rxjs';
import { PagedResponse } from '../../../features/customers/customer.model';
import { TranslatePipe } from '../../pipes/translate.pipe';
import { TranslationService } from '../../../core/services/translation.service';

export interface HistoryColumn {
  key: string;
  label: string;
}

export interface HistoryModalConfig {
  title: string;
  columns: HistoryColumn[];
  emptyMessage: string;
  /** Column keys whose values should be rendered as order-status badges */
  statusKeys?: string[];
  fetchFn: (page: number, size: number) => Observable<PagedResponse<any>>;
  /** Key on each row item whose value is checked against navigableValues */
  orderNavigationKey?: string;
  /** Key on each row item whose value is used as the order ID for navigation */
  orderIdKey?: string;
  /** Values of orderNavigationKey that trigger showing the "View Order" button */
  navigableValues?: string[];
}

@Component({
  selector: 'app-history-modal',
  standalone: true,
  imports: [CommonModule, MatDialogModule, MatButtonModule, MatIconModule, MatProgressSpinnerModule, TranslatePipe],
  templateUrl: './history-modal.component.html',
  styleUrl: './history-modal.component.scss'
})
export class HistoryModalComponent implements OnInit {
  currentPage = 0;
  pageSize = 20;
  totalItems = 0;
  items: any[] = [];
  isLoading = true;
  error: string | null = null;

  constructor(
    public dialogRef: MatDialogRef<HistoryModalComponent>,
    @Inject(MAT_DIALOG_DATA) public data: HistoryModalConfig,
    private translationService: TranslationService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadPage(0);
  }

  get totalPages(): number {
    return Math.ceil(this.totalItems / this.pageSize);
  }

  loadPage(page: number): void {
    this.isLoading = true;
    this.error = null;
    this.data.fetchFn(page, this.pageSize).subscribe({
      next: (response) => {
        this.items = response.data;
        this.totalItems = response.total;
        this.currentPage = response.page;
        this.isLoading = false;
      },
      error: () => {
        this.error = 'Failed to load history. Please try again.';
        this.isLoading = false;
      }
    });
  }

  prevPage(): void {
    if (this.currentPage > 0) {
      this.loadPage(this.currentPage - 1);
    }
  }

  nextPage(): void {
    if (this.currentPage < this.totalPages - 1) {
      this.loadPage(this.currentPage + 1);
    }
  }

  isStatusKey(key: string): boolean {
    return (this.data.statusKeys ?? []).includes(key);
  }

  statusClass(value: string | null): string {
    switch (value) {
      case 'DRAFT':     return 'status-badge status-draft';
      case 'CONFIRMED': return 'status-badge status-confirmed';
      case 'CANCELLED': return 'status-badge status-cancel';
      case 'RETURNED':  return 'status-badge status-returned';
      default:          return 'status-badge status-draft';
    }
  }

  getTranslatedValue(key: string, value: any): string {
    if (!value) return '—';
    
    // Handle status values
    if (key === 'status' || key === 'fromStatus' || key === 'toStatus' || key === 'col_status' || key === 'col_from' || key === 'col_to') {
      const statusMap: { [key: string]: string } = {
        'DRAFT': 'history.status_draft',
        'CONFIRMED': 'history.status_confirmed',
        'CANCELLED': 'history.status_cancelled',
        'RETURNED': 'history.status_returned'
      };
      const translationKey = statusMap[value];
      return translationKey ? this.translationService.translate(translationKey) : value;
    }
    
    // Handle source values
    if (key === 'col_source' || key === 'source') {
      const sourceMap: { [key: string]: string } = {
        'IMPORT': 'history.source_import',
        'EXPORT': 'history.source_export',
        'ORDER': 'history.source_order',
        'ADJUSTMENT': 'history.source_adjustment',
        'INVENTORY_IMPORT': 'history.source_import',
        'INVENTORY_EXPORT': 'history.source_export',
        'INVENTORY_ORDER': 'history.source_order',
        'INVENTORY_ADJUSTMENT': 'history.source_adjustment'
      };
      const translationKey = sourceMap[value];
      return translationKey ? this.translationService.translate(translationKey) : value;
    }
    
    return value;
  }

  isCurrencyColumn(key: string): boolean {
    return key === 'totalPrice' || key === 'price' || key === 'costPrice';
  }

  formatCurrency(value: any): string {
    if (!value || typeof value !== 'number') return '—';
    // Format as Vietnamese Dong (VND)
    return new Intl.NumberFormat('vi-VN', {
      style: 'currency',
      currency: 'VND',
      minimumFractionDigits: 0,
      maximumFractionDigits: 0,
    }).format(value);
  }

  shouldShowViewOrder(item: any): boolean {
    if (!this.data.orderNavigationKey) return false;
    if (!this.data.navigableValues) return false;
    if (!this.data.orderIdKey) return false;
    const navValue = item[this.data.orderNavigationKey];
    if (!this.data.navigableValues.includes(navValue)) return false;
    const orderId = item[this.data.orderIdKey];
    return orderId !== null && orderId !== undefined && orderId !== '';
  }

  navigateToOrder(item: any): void {
    this.dialogRef.close();
    this.router.navigate(['/orders', item[this.data.orderIdKey!]]);
  }
}
