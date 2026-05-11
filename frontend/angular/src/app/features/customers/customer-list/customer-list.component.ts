import { Component, OnInit, OnDestroy, signal, ChangeDetectionStrategy } from '@angular/core';
import { Router, RouterModule } from '@angular/router';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { Subject } from 'rxjs';
import { debounceTime, distinctUntilChanged, takeUntil } from 'rxjs/operators';
import { MatTableModule } from '@angular/material/table';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatDialog } from '@angular/material/dialog';

import { CustomerService } from '../customer.service';
import { Customer } from '../customer.model';
import { LoadingSpinnerComponent } from '../../../shared/components/loading-spinner/loading-spinner.component';
import { TranslatePipe } from '../../../shared/pipes/translate.pipe';
import { TranslationService } from '../../../core/services/translation.service';
import { CommonModule } from '@angular/common';
import { HistoryService } from '../../history/history.service';
import { HistoryModalComponent, HistoryModalConfig } from '../../../shared/components/history-modal/history-modal.component';
import { FilterStateService } from '../../../core/services/filter-state.service';

@Component({
  selector: 'app-customer-list',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    RouterModule,
    MatTableModule,
    MatPaginatorModule,
    MatInputModule,
    MatSelectModule,
    MatFormFieldModule,
    MatButtonModule,
    MatIconModule,
    LoadingSpinnerComponent,
    TranslatePipe,
  ],
  templateUrl: './customer-list.component.html',
  styleUrl: './customer-list.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CustomerListComponent implements OnInit, OnDestroy {
  customers = signal<Customer[]>([]);
  totalCustomers = signal(0);
  isLoading = signal(false);
  currentPage = signal(0);
  pageSize = signal(20);
  typeFilter = signal<string>('');

  searchControl = new FormControl('');
  displayedColumns = ['name', 'mail', 'phone', 'type', 'actions'];

  private destroy$ = new Subject<void>();
  private readonly STATE_KEY = 'customer-list';

  constructor(
    private customerService: CustomerService,
    private router: Router,
    private dialog: MatDialog,
    private historyService: HistoryService,
    private t: TranslationService,
    private filterStateService: FilterStateService,
  ) {}

  ngOnInit(): void {
    // Restore saved filter state if available
    const saved = this.filterStateService.load(this.STATE_KEY);
    if (saved) {
      const f = saved.filters;
      if (f['search'] != null) this.searchControl.setValue(f['search'] as string, { emitEvent: false });
      if (f['typeFilter'] != null) this.typeFilter.set(f['typeFilter'] as string);
      this.currentPage.set(saved.page);
    }

    this.loadCustomers();

    this.searchControl.valueChanges.pipe(
      debounceTime(300),
      distinctUntilChanged(),
      takeUntil(this.destroy$),
    ).subscribe(() => {
      this.currentPage.set(0);
      this.loadCustomers();
    });
  }

  ngOnDestroy(): void {
    this.filterStateService.save(this.STATE_KEY, {
      filters: {
        search: this.searchControl.value,
        typeFilter: this.typeFilter(),
      },
      page: this.currentPage(),
    });
    this.destroy$.next();
    this.destroy$.complete();
  }

  loadCustomers(): void {
    this.isLoading.set(true);
    const name = this.searchControl.value || undefined;
    const type = this.typeFilter() || undefined;

    this.customerService.getAll({
      name,
      type,
      page: this.currentPage(),
      size: this.pageSize(),
    }).subscribe({
      next: (response) => {
        this.customers.set(response.data);
        this.totalCustomers.set(response.total);
        this.isLoading.set(false);
      },
      error: () => {
        this.isLoading.set(false);
      },
    });
  }

  onTypeChange(type: string): void {
    this.typeFilter.set(type);
    this.currentPage.set(0);
    this.loadCustomers();
  }

  onPageChange(event: PageEvent): void {
    this.currentPage.set(event.pageIndex);
    this.pageSize.set(event.pageSize);
    this.loadCustomers();
  }

  onRowClick(id: number): void {
    this.router.navigate(['/customers', id]);
  }

  viewOrderHistory(customer: Customer): void {
    const config: HistoryModalConfig = {
      title: this.t.translate('history.customer_orders.title') + ' — ' + customer.name,
      emptyMessage: this.t.translate('history.customer_orders.empty'),
      statusKeys: ['status'],
      columns: [
        { key: 'id',            label: this.t.translate('history.customer_orders.col_id') },
        { key: 'status',        label: this.t.translate('history.customer_orders.col_status') },
        { key: 'totalPrice',    label: this.t.translate('history.customer_orders.col_total_price') },
        { key: 'totalQuantity', label: this.t.translate('history.customer_orders.col_qty') },
        { key: 'date',          label: this.t.translate('history.customer_orders.col_date') },
        { key: 'note',          label: this.t.translate('history.customer_orders.col_note') },
      ],
      fetchFn: (page, size) => this.historyService.getCustomerOrders(String(customer.id), page, size),
      orderNavigationKey: 'status',
      orderIdKey: 'id',
      navigableValues: ['CONFIRMED', 'RETURNED', 'CANCELLED'],
    };
    this.dialog.open(HistoryModalComponent, { data: config, width: '800px' });
  }
}
