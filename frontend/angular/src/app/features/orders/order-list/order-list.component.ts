import { Component, OnInit, OnDestroy, signal, ChangeDetectionStrategy } from '@angular/core';
import { Router, RouterModule } from '@angular/router';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { Subject } from 'rxjs';
import { debounceTime, distinctUntilChanged, takeUntil } from 'rxjs/operators';
import { MatTableModule } from '@angular/material/table';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';

import { OrderService } from '../order.service';
import { Order } from '../order.model';
import { LoadingSpinnerComponent } from '../../../shared/components/loading-spinner/loading-spinner.component';
import { CommonModule, DatePipe } from '@angular/common';
import { TranslatePipe } from '../../../shared/pipes/translate.pipe';
import { VndCurrencyPipe } from '../../../shared/pipes/vnd-currency.pipe';
import { FilterStateService } from '../../../core/services/filter-state.service';
import { BrokenOrderRepairComponent } from '../broken-order-repair/broken-order-repair.component';

@Component({
  selector: 'app-order-list',
  standalone: true,
  imports: [
    CommonModule,
    DatePipe,
    ReactiveFormsModule,
    RouterModule,
    MatTableModule,
    MatPaginatorModule,
    MatInputModule,
    MatFormFieldModule,
    LoadingSpinnerComponent,
    TranslatePipe,
    VndCurrencyPipe,
    BrokenOrderRepairComponent,
  ],
  templateUrl: './order-list.component.html',
  styleUrl: './order-list.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class OrderListComponent implements OnInit, OnDestroy {
  orders = signal<Order[]>([]);
  totalOrders = signal(0);
  isLoading = signal(false);
  currentPage = signal(0);
  pageSize = signal(20);

  searchControl = new FormControl('');
  fromDateControl = new FormControl('');
  toDateControl = new FormControl('');
  orderIdControl = new FormControl('');

  displayedColumns = ['id', 'customerName', 'date', 'totalPrice', 'totalQuantity', 'status', 'note'];

  private destroy$ = new Subject<void>();
  private readonly STATE_KEY = 'order-list';

  constructor(
    private orderService: OrderService,
    private router: Router,
    private filterStateService: FilterStateService,
  ) {}

  ngOnInit(): void {
    // Restore saved filter state if available
    const saved = this.filterStateService.load(this.STATE_KEY);
    if (saved) {
      const f = saved.filters;
      if (f['search'] != null) this.searchControl.setValue(f['search'] as string, { emitEvent: false });
      if (f['fromDate'] != null) this.fromDateControl.setValue(f['fromDate'] as string, { emitEvent: false });
      if (f['toDate'] != null) this.toDateControl.setValue(f['toDate'] as string, { emitEvent: false });
      if (f['orderId'] != null) this.orderIdControl.setValue(f['orderId'] as string, { emitEvent: false });
      this.currentPage.set(saved.page);
    }

    this.loadOrders();

    this.searchControl.valueChanges.pipe(
      debounceTime(300),
      distinctUntilChanged(),
      takeUntil(this.destroy$),
    ).subscribe(() => {
      this.currentPage.set(0);
      this.loadOrders();
    });

    this.fromDateControl.valueChanges.pipe(
      debounceTime(300),
      takeUntil(this.destroy$),
    ).subscribe(() => {
      this.currentPage.set(0);
      this.loadOrders();
    });

    this.toDateControl.valueChanges.pipe(
      debounceTime(300),
      takeUntil(this.destroy$),
    ).subscribe(() => {
      this.currentPage.set(0);
      this.loadOrders();
    });

    this.orderIdControl.valueChanges.pipe(
      debounceTime(300),
      takeUntil(this.destroy$),
    ).subscribe(() => {
      this.currentPage.set(0);
      this.loadOrders();
    });
  }

  ngOnDestroy(): void {
    this.filterStateService.save(this.STATE_KEY, {
      filters: {
        search: this.searchControl.value,
        fromDate: this.fromDateControl.value,
        toDate: this.toDateControl.value,
        orderId: this.orderIdControl.value,
      },
      page: this.currentPage(),
    });
    this.destroy$.next();
    this.destroy$.complete();
  }

  loadOrders(): void {
    this.isLoading.set(true);
    const customerName = this.searchControl.value || undefined;
    const from = this.fromDateControl.value || undefined;
    const to = this.toDateControl.value || undefined;
    const orderId = this.orderIdControl.value || undefined;

    this.orderService.getAll({
      customerName,
      from,
      to,
      orderId,
      page: this.currentPage(),
      size: this.pageSize(),
    }).subscribe({
      next: (response) => {
        this.orders.set(response.data);
        this.totalOrders.set(response.total);
        this.isLoading.set(false);
      },
      error: () => {
        this.isLoading.set(false);
      },
    });
  }

  onPageChange(event: PageEvent): void {
    this.currentPage.set(event.pageIndex);
    this.pageSize.set(event.pageSize);
    this.loadOrders();
  }

  onRowClick(id: number): void {
    this.filterStateService.save(this.STATE_KEY, {
      filters: {
        search: this.searchControl.value,
        fromDate: this.fromDateControl.value,
        toDate: this.toDateControl.value,
        orderId: this.orderIdControl.value,
      },
      page: this.currentPage(),
    });
    this.router.navigate(['/orders', id]);
  }
}
