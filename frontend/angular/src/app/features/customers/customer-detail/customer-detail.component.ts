import { Component, OnInit, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatDialog } from '@angular/material/dialog';

import { CustomerService } from '../customer.service';
import { Customer } from '../customer.model';
import { ToastService } from '../../../core/services/toast.service';
import { TranslationService } from '../../../core/services/translation.service';
import { LoadingSpinnerComponent } from '../../../shared/components/loading-spinner/loading-spinner.component';
import { ConfirmDialogComponent } from '../../../shared/components/confirm-dialog/confirm-dialog.component';
import { TranslatePipe } from '../../../shared/pipes/translate.pipe';
import { HistoryModalComponent, HistoryModalConfig } from '../../../shared/components/history-modal/history-modal.component';
import { HistoryService } from '../../history/history.service';

@Component({
  selector: 'app-customer-detail',
  standalone: true,
  imports: [
    RouterModule,
    MatButtonModule,
    MatCardModule,
    MatIconModule,
    LoadingSpinnerComponent,
    TranslatePipe,
  ],
  templateUrl: './customer-detail.component.html',
  styleUrl: './customer-detail.component.scss',
})
export class CustomerDetailComponent implements OnInit {
  customer = signal<Customer | null>(null);
  isLoading = signal(false);

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private customerService: CustomerService,
    private dialog: MatDialog,
    private toastService: ToastService,
    private t: TranslationService,
    private historyService: HistoryService,
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.isLoading.set(true);
      this.customerService.getById(id).subscribe({
        next: (response) => {
          this.customer.set(response.data);
          this.isLoading.set(false);
        },
        error: () => {
          this.isLoading.set(false);
        },
      });
    }
  }

  goBack(): void {
    this.router.navigate(['/customers']);
  }

  openDeleteDialog(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (!id) return;
    const dialogRef = this.dialog.open(ConfirmDialogComponent, {
      data: {
        title: 'Delete Customer',
        message: 'Are you sure you want to delete this customer? This action cannot be undone.',
      },
    });

    dialogRef.afterClosed().subscribe((confirmed: boolean) => {
      if (confirmed) {
        this.customerService.delete(id).subscribe({
          next: () => {
            this.toastService.showSuccess(this.t.translate('customers.toast.deleted'));
            this.router.navigate(['/customers']);
          },
          error: () => {
            this.toastService.showError(this.t.translate('customers.toast.error_delete'));
          },
        });
      }
    });
  }

  viewOrderHistory(): void {
    const customerId = this.route.snapshot.paramMap.get('id');
    const customer = this.customer();
    if (!customerId || !customer) return;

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
      fetchFn: (page, size) => this.historyService.getCustomerOrders(customerId, page, size),
      orderNavigationKey: 'status',
      orderIdKey: 'id',
      navigableValues: ['CONFIRMED', 'RETURNED', 'CANCELLED'],
    };

    this.dialog.open(HistoryModalComponent, { data: config, width: '800px' });
  }
}
