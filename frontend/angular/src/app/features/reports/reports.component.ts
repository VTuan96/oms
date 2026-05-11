import { Component, inject, signal, ChangeDetectionStrategy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatTabsModule } from '@angular/material/tabs';
import { MatButtonModule } from '@angular/material/button';
import { MatTableModule } from '@angular/material/table';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { ReportService } from './report.service';
import { ToastService } from '../../core/services/toast.service';
import { CustomerOrderSummary, DisplayMode, IndividualOrderRow, InventoryReportItem, OrderReportSummary, OrderStatus, SalesReportItem } from './report.model';
import { DateRangeFilterComponent } from './date-range-filter.component';
import { TranslatePipe } from '../../shared/pipes/translate.pipe';
import { VndCurrencyPipe } from '../../shared/pipes/vnd-currency.pipe';

@Component({
  selector: 'app-reports',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatTabsModule,
    MatButtonModule,
    MatTableModule,
    MatProgressSpinnerModule,
    MatFormFieldModule,
    MatInputModule,
    DateRangeFilterComponent,
    TranslatePipe,
    VndCurrencyPipe,
  ],
  templateUrl: './reports.component.html',
  styleUrl: './reports.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ReportsComponent {
  private reportService = inject(ReportService);
  private toast = inject(ToastService);

  // Orders tab state
  fromDate = signal('');
  toDate = signal('');
  ordersActiveFilter = signal<string | null>(null);
  ordersSelectedYear = signal(new Date().getFullYear());
  orderSummary = signal<OrderReportSummary | null>(null);
  ordersLoading = signal(false);
  selectedStatuses = signal<OrderStatus[]>([]);
  displayMode = signal<DisplayMode>('CUSTOMERS');

  readonly statusChips: OrderStatus[] = ['CONFIRMED', 'CANCELLED', 'RETURNED'];
  readonly orderDetailColumns = ['orderId', 'customerName', 'status', 'date', 'totalPrice'];

  // Inventory tab state
  inventoryItems = signal<InventoryReportItem[]>([]);
  inventoryLoading = signal(false);

  // Sales tab state
  salesFromDate = signal('');
  salesToDate = signal('');
  salesActiveFilter = signal<string | null>(null);
  salesSelectedYear = signal(new Date().getFullYear());
  salesItems = signal<SalesReportItem[]>([]);
  salesLoading = signal(false);

  readonly orderColumns = ['customerName', 'orderCount', 'totalRevenue'];
  readonly inventoryColumns = ['name', 'code', 'price', 'stock'];
  readonly salesColumns = ['name', 'code', 'totalSold'];

  generateOrderReport(): void {
    this.ordersLoading.set(true);
    this.orderSummary.set(null);
    this.reportService.getOrderSummary(this.fromDate() || undefined, this.toDate() || undefined, this.selectedStatuses()).subscribe({
      next: res => {
        this.orderSummary.set(res.data);
        this.ordersLoading.set(false);
      },
      error: () => {
        this.toast.showError('Failed to load order report');
        this.ordersLoading.set(false);
      }
    });
  }

  onOrdersFilterSelected(range: { from: string; to: string; filterName: string }): void {
    this.ordersActiveFilter.set(range.filterName);
    if (range.filterName === 'custom' || range.filterName === 'customYear') {
      return; // just show the input, don't trigger report
    }
    this.fromDate.set(range.from);
    this.toDate.set(range.to);
    this.generateOrderReport();
  }

  onOrdersCustomDatesChanged(range: { from: string; to: string }): void {
    this.fromDate.set(range.from);
    this.toDate.set(range.to);
    this.ordersActiveFilter.set(null);
  }

  onOrdersYearSelected(year: number): void {
    const range = { from: `${year}-01-01`, to: `${year}-12-31` };
    this.ordersSelectedYear.set(year);
    this.fromDate.set(range.from);
    this.toDate.set(range.to);
    this.ordersActiveFilter.set('customYear');
    this.generateOrderReport();
  }

  loadInventory(): void {
    this.inventoryLoading.set(true);
    this.inventoryItems.set([]);
    this.reportService.getInventoryReport().subscribe({
      next: res => {
        this.inventoryItems.set(res.data);
        this.inventoryLoading.set(false);
      },
      error: () => {
        this.toast.showError('Failed to load inventory report');
        this.inventoryLoading.set(false);
      }
    });
  }

  exportOrders(): void {
    this.reportService.exportOrdersCsv(this.fromDate() || undefined, this.toDate() || undefined, this.selectedStatuses());
  }

  exportInventory(): void {
    this.reportService.exportInventoryCsv();
  }

  loadSales(): void {
    this.salesLoading.set(true);
    this.salesItems.set([]);
    this.reportService.getSalesReport(this.salesFromDate() || undefined, this.salesToDate() || undefined).subscribe({
      next: res => {
        this.salesItems.set(res.data);
        this.salesLoading.set(false);
      },
      error: () => {
        this.toast.showError('Failed to load sales report');
        this.salesLoading.set(false);
      }
    });
  }

  onSalesFilterSelected(range: { from: string; to: string; filterName: string }): void {
    this.salesActiveFilter.set(range.filterName);
    if (range.filterName === 'custom' || range.filterName === 'customYear') {
      return; // just show the input, don't trigger load
    }
    this.salesFromDate.set(range.from);
    this.salesToDate.set(range.to);
    this.loadSales();
  }

  onSalesCustomDatesChanged(range: { from: string; to: string }): void {
    this.salesFromDate.set(range.from);
    this.salesToDate.set(range.to);
    this.salesActiveFilter.set(null);
  }

  onSalesYearSelected(year: number): void {
    const range = { from: `${year}-01-01`, to: `${year}-12-31` };
    this.salesSelectedYear.set(year);
    this.salesFromDate.set(range.from);
    this.salesToDate.set(range.to);
    this.salesActiveFilter.set('customYear');
    this.loadSales();
  }

  exportSales(): void {
    this.reportService.exportSalesCsv(this.salesFromDate() || undefined, this.salesToDate() || undefined);
  }

  get orderRows(): CustomerOrderSummary[] {
    return this.orderSummary()?.byCustomer ?? [];
  }

  get individualOrderRows(): IndividualOrderRow[] {
    return this.orderSummary()?.orders ?? [];
  }

  toggleStatus(status: OrderStatus): void {
    this.selectedStatuses.update(current =>
      current.includes(status)
        ? current.filter(s => s !== status)
        : [...current, status]
    );
  }

  setDisplayMode(mode: DisplayMode): void {
    this.displayMode.set(mode);
  }
}
