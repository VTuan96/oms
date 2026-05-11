import { Component, OnInit, signal, ChangeDetectionStrategy } from '@angular/core';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatTableModule } from '@angular/material/table';

import { OrderService } from '../order.service';
import { OrderDetail } from '../order.model';
import { ToastService } from '../../../core/services/toast.service';
import { TranslationService } from '../../../core/services/translation.service';
import { LoadingSpinnerComponent } from '../../../shared/components/loading-spinner/loading-spinner.component';
import { CommonModule, DatePipe } from '@angular/common';
import { MatDialog } from '@angular/material/dialog';
import { ConfirmDialogComponent, ConfirmDialogResult } from '../../../shared/components/confirm-dialog/confirm-dialog.component';
import { TranslatePipe } from '../../../shared/pipes/translate.pipe';
import { VndCurrencyPipe } from '../../../shared/pipes/vnd-currency.pipe';
import { HistoryModalComponent, HistoryModalConfig } from '../../../shared/components/history-modal/history-modal.component';
import { HistoryService } from '../../history/history.service';

@Component({
  selector: 'app-order-detail',
  standalone: true,
  imports: [
    CommonModule,
    DatePipe,
    RouterModule,
    MatButtonModule,
    MatCardModule,
    MatIconModule,
    MatTableModule,
    LoadingSpinnerComponent,
    TranslatePipe,
    VndCurrencyPipe,
  ],
  templateUrl: './order-detail.component.html',
  styleUrl: './order-detail.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class OrderDetailComponent implements OnInit {
  order = signal<OrderDetail | null>(null);
  isLoading = signal(false);

  itemColumns = ['productName', 'productCode', 'price', 'quantity'];

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private orderService: OrderService,
    private toastService: ToastService,
    private t: TranslationService,
    private dialog: MatDialog,
    private historyService: HistoryService
  ) { }
  ngOnInit(): void {
    this.loadOrder();
  }

  loadOrder(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.isLoading.set(true);
      this.orderService.getById(id).subscribe({
        next: (response) => {
          this.order.set(response.data);
          this.isLoading.set(false);
        },
        error: () => {
          this.isLoading.set(false);
        },
      });
    }
  }

  confirmOrder(): void {
    const id = this.order()?.id;
    if (!id) return;

    this.orderService.updateStatus(id, 'CONFIRMED').subscribe({
      next: () => {
        this.toastService.showSuccess(this.t.translate('orders.toast.confirmed'));
        this.loadOrder();
      },
      error: () => {
        this.toastService.showError(this.t.translate('orders.toast.error_confirm'));
      },
    });
  }

  goBack(): void {
    this.router.navigate(['/orders']);
  }

  isComplimentaryGift(item: { productId: string; price: number }): boolean {
    const items = this.order()?.items ?? [];
    return item.price === 0 &&
      items.some(i => i.voucherApplication?.voucherType === 'FREE_PRODUCT' &&
                      i.voucherApplication?.freeProductId === item.productId);
  }

  openCancelDialog(): void {
    const id = this.order()?.id;
    if (!id) return;
    const dialogRef = this.dialog.open(ConfirmDialogComponent, {
      data: {
        title: 'orders.detail.cancel_order_title',
        message: 'orders.detail.cancel_order_message',
        showReason: true,
        reasonLabel: 'orders.detail.cancel_reason_label',
        reasonPlaceholder: 'orders.detail.cancel_reason_placeholder',
      },
      width: '400px',
    });

    dialogRef.afterClosed().subscribe((result: ConfirmDialogResult | null) => {
      if (result?.confirmed) {
        this.orderService.updateStatus(id, 'CANCELLED', result.reason).subscribe({
          next: () => {
            this.toastService.showSuccess(this.t.translate('orders.toast.cancelled'));
            this.loadOrder();
          },
          error: () => {
            this.toastService.showError(this.t.translate('orders.toast.error_cancel'));
          },
        });
      }
    });
  }

  openReturnDialog(): void {
    const id = this.order()?.id;
    if (!id) return;
    const dialogRef = this.dialog.open(ConfirmDialogComponent, {
      data: {
        title: 'orders.detail.return_order_title',
        message: 'orders.detail.return_order_message',
        showReason: true,
        reasonLabel: 'orders.detail.return_reason_label',
        reasonPlaceholder: 'orders.detail.return_reason_placeholder',
      },
      width: '400px',
    });

    dialogRef.afterClosed().subscribe((result: ConfirmDialogResult | null) => {
      if (result?.confirmed) {
        this.orderService.updateStatus(id, 'RETURNED', result.reason).subscribe({
          next: () => {
            this.toastService.showSuccess(this.t.translate('orders.toast.returned'));
            this.loadOrder();
          },
          error: () => {
            this.toastService.showError(this.t.translate('orders.toast.error_return'));
          },
        });
      }
    });
  }

  viewOrderHistory(): void {
    const orderId = this.order()?.id;
    if (!orderId) return;

    const config: HistoryModalConfig = {
      title: this.t.translate('history.order_status.title') + ' — #' + orderId,
      emptyMessage: this.t.translate('history.order_status.empty'),
      statusKeys: ['fromStatus', 'toStatus'],
      columns: [
        { key: 'fromStatus', label: this.t.translate('history.order_status.col_from') },
        { key: 'toStatus',   label: this.t.translate('history.order_status.col_to') },
        { key: 'reason',     label: this.t.translate('history.order_status.col_reason') },
        { key: 'occurredAt', label: this.t.translate('history.order_status.col_date') },
      ],
      fetchFn: (page, size) => this.historyService.getOrderStatusHistory(orderId, page, size),
    };

    this.dialog.open(HistoryModalComponent, { data: config, width: '700px' });
  }
}
