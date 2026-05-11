import { Component, OnInit, inject, signal, computed, DestroyRef, ChangeDetectionStrategy } from '@angular/core';
import { FormControl, FormsModule, ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { debounceTime, distinctUntilChanged, switchMap } from 'rxjs/operators';
import { of } from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';

import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatAutocompleteModule } from '@angular/material/autocomplete';
import { MatListModule } from '@angular/material/list';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatDividerModule } from '@angular/material/divider';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatSelectModule } from '@angular/material/select';

import { BasketService } from './basket.service';
import { BasketItem } from './basket.model';
import { CustomerService } from '../customers/customer.service';
import { Customer } from '../customers/customer.model';
import { ProductService } from '../products/product.service';
import { Product, ProductVariant } from '../products/product.model';
import { VoucherService } from '../vouchers/voucher.service';
import { Voucher } from '../vouchers/voucher.model';
import { ToastService } from '../../core/services/toast.service';
import { TranslationService } from '../../core/services/translation.service';
import { CommonModule } from '@angular/common';
import { AddCustomerDialogComponent } from './add-customer-dialog/add-customer-dialog.component';
import { TranslatePipe } from '../../shared/pipes/translate.pipe';
import { VndCurrencyPipe } from '../../shared/pipes/vnd-currency.pipe';

/** State for deferred gift product selection dialog */
interface DeferredGiftState {
  basketItemId: string;
  voucher: Voucher;
  filteredProducts: Product[];
  selectedProductId: string | null;
  selectedVariantId: string | null;
  selectedProduct: Product | null;
}

@Component({
  selector: 'app-basket',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    MatCardModule,
    MatButtonModule,
    MatInputModule,
    MatFormFieldModule,
    MatAutocompleteModule,
    MatListModule,
    MatIconModule,
    MatProgressSpinnerModule,
    MatDividerModule,
    MatDialogModule,
    MatSelectModule,
    TranslatePipe,
    VndCurrencyPipe
  ],
  providers: [VndCurrencyPipe],
  templateUrl: './basket.component.html',
  styleUrl: './basket.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BasketComponent implements OnInit {
  private basketService = inject(BasketService);
  private customerService = inject(CustomerService);
  private productService = inject(ProductService);
  private voucherService = inject(VoucherService);
  private toastService = inject(ToastService);
  private t = inject(TranslationService);
  private vndCurrency = inject(VndCurrencyPipe);
  private router = inject(Router);
  private destroyRef = inject(DestroyRef);
  private dialog = inject(MatDialog);

  items = signal<BasketItem[]>([]);
  isLoading = signal(false);
  isConverting = signal(false);
  searchResults = signal<Product[]>([]);
  selectedCustomerId = signal<string | null>(null);
  customerSuggestions = signal<Customer[]>([]);
  isSearching = signal(false);
  noteValue = '';
  dateValue = '';
  selectedProductForVariant = signal<Product | null>(null);

  // Voucher signals
  activeVouchers = signal<Voucher[]>([]);
  applyingVoucherId = signal<string | null>(null);
  openVoucherPickerId = signal<string | null>(null);

  // Deferred gift selection state
  deferredGiftState = signal<DeferredGiftState | null>(null);
  deferredGiftError = signal<string | null>(null);

  totalSavings = computed(() =>
    this.items()
      .filter(i => i.voucherApplication?.voucherType === 'DISCOUNT' && i.voucherApplication.discountAmount != null)
      .reduce((sum, i) => sum + (i.voucherApplication!.discountAmount ?? 0), 0)
  );

  searchControl = new FormControl('');
  phoneSearchControl = new FormControl<string>('');

  ngOnInit(): void {
    this.loadItems();
    this.loadActiveVouchers();

    this.searchControl.valueChanges.pipe(
      debounceTime(300),
      distinctUntilChanged(),
      switchMap(term => {
        if (!term || term.trim().length === 0) {
          this.searchResults.set([]);
          return of(null);
        }
        return this.productService.getAll({ name: term.trim() });
      }),
      takeUntilDestroyed(this.destroyRef)
    ).subscribe(response => {
      if (response) {
        this.searchResults.set(response.data);
      }
    });

    this.phoneSearchControl.valueChanges.pipe(
      debounceTime(300),
      distinctUntilChanged(),
      switchMap(term => {
        if (!term || term.trim().length < 3) {
          this.customerSuggestions.set([]);
          this.isSearching.set(false);
          if (!term || term.trim().length === 0) {
            this.selectedCustomerId.set(null);
          }
          return of(null);
        }
        this.isSearching.set(true);
        return this.customerService.searchByPhone(term.trim());
      }),
      takeUntilDestroyed(this.destroyRef)
    ).subscribe({
      next: response => {
        this.isSearching.set(false);
        if (response) {
          this.customerSuggestions.set(response.data);
        }
      },
      error: () => {
        this.isSearching.set(false);
        this.customerSuggestions.set([]);
        this.toastService.showError(this.t.translate('basket.error_search_customer'));
      }
    });
  }

  loadItems(): void {
    this.isLoading.set(true);
    this.basketService.getItems().subscribe({
      next: res => {
        this.items.set(res.data);
        this.isLoading.set(false);
      },
      error: () => {
        this.toastService.showError(this.t.translate('basket.error_load_items'));
        this.isLoading.set(false);
      }
    });
  }

  loadActiveVouchers(): void {
    this.voucherService.getAll().subscribe({
      next: res => {
        this.activeVouchers.set(res.data.filter(v => v.status !== 'EXPIRED'));
      },
      error: () => {
        // Non-critical — silently fail
      }
    });
  }

  openVoucherPicker(itemId: string): void {
    this.openVoucherPickerId.set(itemId);
  }

  applyVoucher(basketItemId: string, voucher: Voucher): void {
    this.openVoucherPickerId.set(null);

    // Deferred gift voucher — need product/variant selection first
    if (voucher.type === 'FREE_PRODUCT' && voucher.giftCategory) {
      const categoryType = voucher.giftCategory === 'CONTACT_LENS' ? 'CONTACT_LENS' : 'ACCESSORIES';
      this.productService.getAll({ size: 200 }).subscribe({
        next: res => {
          const filtered = res.data.filter(p => p.type === categoryType);
          this.deferredGiftState.set({
            basketItemId,
            voucher,
            filteredProducts: filtered,
            selectedProductId: null,
            selectedVariantId: null,
            selectedProduct: null,
          });
          this.deferredGiftError.set(null);
        },
        error: () => this.toastService.showError(this.t.translate('basket.voucher_error'))
      });
      return;
    }

    // Pre-selected gift or discount voucher — apply directly
    this.applyingVoucherId.set(basketItemId);
    this.voucherService.applyToBasketItem(basketItemId, { code: voucher.code }).subscribe({
      next: () => {
        this.applyingVoucherId.set(null);
        this.toastService.showSuccess(this.t.translate('basket.voucher_applied'));
        this.loadItems();
        this.loadActiveVouchers();
      },
      error: (err) => {
        this.applyingVoucherId.set(null);
        const msg = err?.error?.message ?? this.t.translate('basket.voucher_error');
        this.toastService.showError(msg);
      }
    });
  }

  onDeferredProductSelected(productId: string): void {
    const state = this.deferredGiftState();
    if (!state) return;
    const product = state.filteredProducts.find(p => p.id === productId) ?? null;
    this.deferredGiftState.set({
      ...state,
      selectedProductId: productId,
      selectedVariantId: null,
      selectedProduct: product,
    });
    this.deferredGiftError.set(null);
  }

  onDeferredVariantSelected(variantId: string): void {
    const state = this.deferredGiftState();
    if (!state) return;
    this.deferredGiftState.set({ ...state, selectedVariantId: variantId });
    this.deferredGiftError.set(null);
  }

  submitDeferredGift(): void {
    const state = this.deferredGiftState();
    if (!state) return;

    if (!state.selectedProductId) {
      this.deferredGiftError.set(this.t.translate('basket.deferred_gift_select_product'));
      return;
    }
    if (state.selectedProduct?.type === 'CONTACT_LENS' && !state.selectedVariantId) {
      this.deferredGiftError.set(this.t.translate('basket.deferred_gift_select_variant'));
      return;
    }

    this.applyingVoucherId.set(state.basketItemId);
    this.deferredGiftState.set(null);
    this.deferredGiftError.set(null);

    this.voucherService.applyToBasketItem(state.basketItemId, {
      code: state.voucher.code,
      selectedProductId: state.selectedProductId,
      selectedVariantId: state.selectedVariantId ?? undefined,
    }).subscribe({
      next: () => {
        this.applyingVoucherId.set(null);
        this.toastService.showSuccess(this.t.translate('basket.voucher_applied'));
        this.loadItems();
        this.loadActiveVouchers();
      },
      error: (err) => {
        this.applyingVoucherId.set(null);
        const msg = err?.error?.message ?? this.t.translate('basket.voucher_error');
        this.toastService.showError(msg);
      }
    });
  }

  cancelDeferredGift(): void {
    this.deferredGiftState.set(null);
    this.deferredGiftError.set(null);
  }

  removeVoucher(basketItemId: string): void {
    this.voucherService.removeFromBasketItem(basketItemId).subscribe({
      next: () => {
        this.toastService.showSuccess(this.t.translate('basket.remove_voucher'));
        this.loadItems();
        this.loadActiveVouchers();
      },
      error: () => this.toastService.showError(this.t.translate('basket.voucher_error'))
    });
  }

  selectCustomer(customer: Customer): void {
    this.selectedCustomerId.set(customer.id);
    this.phoneSearchControl.setValue(customer.name, { emitEvent: false });
    this.customerSuggestions.set([]);
  }

  openAddCustomerDialog(): void {
    const dialogRef = this.dialog.open(AddCustomerDialogComponent, {
      data: { prefillPhone: this.phoneSearchControl.value ?? '' },
    });
    dialogRef.afterClosed().subscribe(result => {
      if (result) {
        this.selectCustomer(result);
      }
    });
  }

  addProduct(product: Product): void {
    if (product.type === 'CONTACT_LENS') {
      this.selectedProductForVariant.set(product);
    } else {
      // ACCESSORIES — add directly without variant
      this.basketService.addItem(product.id).subscribe({
        next: () => {
          this.searchControl.setValue('');
          this.searchResults.set([]);
          this.loadItems();
        },
        error: () => this.toastService.showError(this.t.translate('basket.error_add_product'))
      });
    }
  }

  selectVariant(product: Product, variant: ProductVariant): void {
    this.basketService.addItem(product.id, variant.id).subscribe({
      next: () => {
        this.searchControl.setValue('');
        this.searchResults.set([]);
        this.selectedProductForVariant.set(null);
        this.loadItems();
      },
      error: () => this.toastService.showError(this.t.translate('basket.error_add_product'))
    });
  }

  cancelVariantSelection(): void {
    this.selectedProductForVariant.set(null);
  }

  removeItem(id: string): void {
    this.basketService.removeItem(id).subscribe({
      next: () => this.loadItems(),
      error: () => this.toastService.showError(this.t.translate('basket.error_remove_item'))
    });
  }

  clearBasket(): void {
    this.basketService.clearBasket().subscribe({
      next: () => this.loadItems(),
      error: () => this.toastService.showError(this.t.translate('basket.error_clear'))
    });
  }

  createOrder(): void {
    const customerId = this.selectedCustomerId();
    if (!customerId) return;

    this.isConverting.set(true);
    this.basketService.convertToOrder(customerId, this.noteValue || undefined, this.dateValue || undefined).subscribe({
      next: res => {
        this.isConverting.set(false);
        this.toastService.showSuccess(this.t.translate('basket.order_created'));
        this.router.navigate(['/orders', res.data.id]);
      },
      error: () => {
        this.isConverting.set(false);
        this.toastService.showError(this.t.translate('basket.error_create_order'));
      }
    });
  }

  voucherBenefitSummary(voucher: Voucher): string {
    if (voucher.type === 'DISCOUNT') {
      if (voucher.discountType === 'PERCENTAGE') return `-${voucher.discountValue}%`;
      return `-${this.vndCurrency.transform(voucher.discountValue ?? 0)}`;
    }
    if (voucher.giftCategory) {
      return `${this.t.translate('basket.free_product')} (${voucher.giftCategoryLabel ?? voucher.giftCategory})`;
    }
    return this.t.translate('basket.free_product');
  }

  isComplimentaryGift(item: BasketItem): boolean {
    return this.items().some(
      i => i.voucherApplication?.freeItemId === item.id
    );
  }

  get isCreateDisabled(): boolean {
    return !this.selectedCustomerId() || this.items().length === 0 || this.isConverting();
  }
}
