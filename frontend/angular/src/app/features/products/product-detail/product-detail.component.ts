import { Component, OnInit, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { CommonModule } from '@angular/common';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatTableModule } from '@angular/material/table';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatDialog } from '@angular/material/dialog';

import { ProductService } from '../product.service';
import { Product } from '../product.model';
import { VndCurrencyPipe } from '../../../shared/pipes/vnd-currency.pipe';
import { TranslatePipe } from '../../../shared/pipes/translate.pipe';
import { GDiaTypeLabelPipe } from '../gdia-type-label.pipe';
import { TranslationService } from '../../../core/services/translation.service';
import { HistoryService } from '../../history/history.service';
import { HistoryModalComponent, HistoryModalConfig } from '../../../shared/components/history-modal/history-modal.component';

@Component({
  selector: 'app-product-detail',
  standalone: true,
  imports: [
    CommonModule,
    MatProgressSpinnerModule,
    MatTableModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    VndCurrencyPipe,
    TranslatePipe,
    GDiaTypeLabelPipe,
  ],
  templateUrl: './product-detail.component.html',
  styleUrl: './product-detail.component.scss',
})
export class ProductDetailComponent implements OnInit {
  product = signal<Product | null>(null);
  loading = signal(true);
  error = signal(false);
  displayedColumns = ['power', 'quantity', 'actions'];

  constructor(
    private route: ActivatedRoute,
    private productService: ProductService,
    private dialog: MatDialog,
    private historyService: HistoryService,
    private t: TranslationService,
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.loadProduct(id);
    } else {
      this.error.set(true);
      this.loading.set(false);
    }
  }

  private loadProduct(id: string): void {
    this.loading.set(true);
    this.error.set(false);

    this.productService.getById(id).subscribe({
      next: (response) => {
        this.product.set(response.data);
        this.loading.set(false);
      },
      error: () => {
        this.error.set(true);
        this.loading.set(false);
      },
    });
  }

  viewVariantHistory(variant: any): void {
    const productId = this.route.snapshot.paramMap.get('id')!;
    const config: HistoryModalConfig = {
      title: this.t.translate('history.inventory.title') + ' — ' + this.t.translate('products.detail.column_power') + ' ' + variant.power,
      emptyMessage: this.t.translate('history.inventory.empty'),
      columns: [
        { key: 'delta',          label: this.t.translate('history.inventory.col_delta') },
        { key: 'quantityBefore', label: this.t.translate('history.inventory.col_before') },
        { key: 'quantityAfter',  label: this.t.translate('history.inventory.col_after') },
        { key: 'source',         label: this.t.translate('history.inventory.col_source') },
        { key: 'sourceReferenceId', label: this.t.translate('history.inventory.col_ref') },
        { key: 'createdAt',      label: this.t.translate('history.inventory.col_date') },
      ],
      fetchFn: (page, size) => this.historyService.getProductInventoryHistory(productId, variant.id, page, size),
      orderNavigationKey: 'source',
      orderIdKey: 'sourceReferenceId',
      navigableValues: ['ORDER_DEDUCTION', 'ORDER_CANCELLATION'],
    };
    this.dialog.open(HistoryModalComponent, { data: config, width: '800px' });
  }

  viewProductHistory(): void {
    const productId = this.route.snapshot.paramMap.get('id')!;
    const product = this.product()!;
    const config: HistoryModalConfig = {
      title: this.t.translate('history.inventory.title') + ' — ' + product.name,
      emptyMessage: this.t.translate('history.inventory.empty'),
      columns: [
        { key: 'delta',          label: this.t.translate('history.inventory.col_delta') },
        { key: 'quantityBefore', label: this.t.translate('history.inventory.col_before') },
        { key: 'quantityAfter',  label: this.t.translate('history.inventory.col_after') },
        { key: 'source',         label: this.t.translate('history.inventory.col_source') },
        { key: 'sourceReferenceId', label: this.t.translate('history.inventory.col_ref') },
        { key: 'createdAt',      label: this.t.translate('history.inventory.col_date') },
      ],
      fetchFn: (page, size) => this.historyService.getProductInventoryHistory(productId, null, page, size),
      orderNavigationKey: 'source',
      orderIdKey: 'sourceReferenceId',
      navigableValues: ['ORDER_DEDUCTION', 'ORDER_CANCELLATION'],
    };
    this.dialog.open(HistoryModalComponent, { data: config, width: '800px' });
  }
}
