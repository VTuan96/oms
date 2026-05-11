import { Component, OnInit, inject, signal, ChangeDetectionStrategy } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormControl, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';

import { VoucherService } from '../voucher.service';
import { VoucherRequest, VoucherType, DiscountType, GiftCategory, GiftMode } from '../voucher.model';
import { ProductService } from '../../products/product.service';
import { Product, ProductVariant } from '../../products/product.model';
import { TranslatePipe } from '../../../shared/pipes/translate.pipe';
import { TranslationService } from '../../../core/services/translation.service';
import { ToastService } from '../../../core/services/toast.service';

@Component({
  selector: 'app-voucher-form',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatButtonToggleModule,
    MatProgressSpinnerModule,
    TranslatePipe,
  ],
  templateUrl: './voucher-form.component.html',
  styleUrl: './voucher-form.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class VoucherFormComponent implements OnInit {
  private fb = inject(FormBuilder);
  private route = inject(ActivatedRoute);
  private voucherService = inject(VoucherService);
  private productService = inject(ProductService);
  private toastService = inject(ToastService);
  private translationService = inject(TranslationService);
  private router = inject(Router);

  form!: FormGroup;
  /** Mode control for FREE_PRODUCT vouchers: 'pre-selected' or 'deferred' */
  modeControl = new FormControl<GiftMode>('pre-selected');
  isSubmitting = signal(false);
  isLoading = signal(false);
  isEditMode = false;
  voucherId: string | null = null;
  products = signal<Product[]>([]);
  selectedProduct = signal<Product | null>(null);

  ngOnInit(): void {
    this.form = this.fb.group({
      code: ['', Validators.required],
      type: ['DISCOUNT' as VoucherType, Validators.required],
      validFrom: [null],
      validUntil: [null],
      discountType: [null as DiscountType | null],
      discountValue: [null as number | null],
      // Pre-selected gift fields
      freeProductId: [null as string | null],
      freeVariantId: [null as string | null],
      freeProductQuantity: [null as number | null],
      // Deferred gift fields
      giftCategory: [null as GiftCategory | null],
    });

    this.loadProducts();

    // Check for edit mode
    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      this.isEditMode = true;
      this.voucherId = idParam;
      this.isLoading.set(true);
      this.voucherService.getById(this.voucherId).subscribe({
        next: res => {
          const v = res.data;
          this.form.patchValue({
            code: v.code,
            type: v.type,
            validFrom: v.validFrom,
            validUntil: v.validUntil,
            discountType: v.discountType,
            discountValue: v.discountValue,
            freeProductId: v.freeProductId,
            freeVariantId: v.freeVariantId,
            freeProductQuantity: v.freeProductQuantity,
            giftCategory: v.giftCategory,
          });
          this.form.get('code')!.disable();
          this.form.get('type')!.disable();
          // Set mode based on voucher type
          if (v.type === 'FREE_PRODUCT') {
            this.modeControl.setValue(v.giftCategory ? 'deferred' : 'pre-selected');
          }
          if (v.freeProductId) {
            this.onProductSelected(v.freeProductId);
          }
          this.isLoading.set(false);
        },
        error: () => {
          this.toastService.showError(this.translationService.translate('vouchers.toast.error_load'));
          this.isLoading.set(false);
          this.router.navigate(['/vouchers']);
        }
      });
    }

    this.form.get('type')!.valueChanges.subscribe(() => {
      if (!this.isEditMode) {
        this.clearBranchFields();
        this.modeControl.setValue('pre-selected');
      }
    });

    this.form.get('freeProductId')!.valueChanges.subscribe((productId: string | null) => {
      this.onProductSelected(productId);
    });

    // When mode switches, clear the fields for the unselected mode
    this.modeControl.valueChanges.subscribe(mode => {
      if (mode === 'deferred') {
        this.form.patchValue({ freeProductId: null, freeVariantId: null });
        this.selectedProduct.set(null);
      } else {
        this.form.patchValue({ giftCategory: null });
      }
    });
  }

  get voucherType(): VoucherType {
    return this.form.get('type')!.value;
  }

  get giftMode(): GiftMode {
    return this.modeControl.value ?? 'pre-selected';
  }

  get isContactLens(): boolean {
    return this.selectedProduct()?.type === 'CONTACT_LENS';
  }

  get variants(): ProductVariant[] {
    return this.selectedProduct()?.variants ?? [];
  }

  private loadProducts(): void {
    this.productService.getAll({ size: 200 }).subscribe({
      next: res => {
        this.products.set(res.data);
        const pendingId = this.form.get('freeProductId')!.value as string | null;
        if (pendingId != null && this.selectedProduct() == null) {
          this.onProductSelected(pendingId);
        }
      },
      error: () => this.toastService.showError(this.translationService.translate('vouchers.toast.error_load_products'))
    });
  }

  private clearBranchFields(): void {
    this.form.patchValue({
      discountType: null,
      discountValue: null,
      freeProductId: null,
      freeVariantId: null,
      freeProductQuantity: null,
      giftCategory: null,
    });
    this.selectedProduct.set(null);
  }

  private onProductSelected(productId: string | null): void {
    if (productId == null) {
      this.selectedProduct.set(null);
      return;
    }
    const found = this.products().find(p => p.id === productId) ?? null;
    this.selectedProduct.set(found);
    if (!this.isEditMode) {
      this.form.patchValue({ freeVariantId: null });
    }
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const v = this.form.getRawValue();

    // Validate FREE_PRODUCT fields based on mode
    if (v.type === 'FREE_PRODUCT') {
      if (this.giftMode === 'pre-selected') {
        if (!v.freeProductId) {
          this.toastService.showError(this.translationService.translate('vouchers.form.error_product_required'));
          return;
        }
        if (this.isContactLens && !v.freeVariantId) {
          this.toastService.showError(this.translationService.translate('vouchers.form.error_variant_required'));
          return;
        }
      } else {
        // deferred
        if (!v.giftCategory) {
          this.toastService.showError(this.translationService.translate('vouchers.form.error_gift_category_required'));
          return;
        }
        if (!v.freeProductQuantity || v.freeProductQuantity < 1) {
          this.toastService.showError(this.translationService.translate('vouchers.form.error_quantity_required'));
          return;
        }
      }
    }

    this.isSubmitting.set(true);

    if (this.isEditMode && this.voucherId != null) {
      const updateRequest: Partial<VoucherRequest> = {
        validFrom: v.validFrom,
        validUntil: v.validUntil,
        discountType: v.discountType,
        discountValue: v.discountValue,
        freeProductId: v.freeProductId,
        freeVariantId: v.freeVariantId,
        freeProductQuantity: v.freeProductQuantity,
        giftCategory: v.giftCategory,
      };
      this.voucherService.update(this.voucherId, updateRequest).subscribe({
        next: () => {
          this.toastService.showSuccess(this.translationService.translate('vouchers.toast.updated'));
          this.router.navigate(['/vouchers']);
        },
        error: () => {
          this.toastService.showError(this.translationService.translate('vouchers.toast.error_update'));
          this.isSubmitting.set(false);
        }
      });
    } else {
      const request: VoucherRequest = {
        code: v.code,
        type: v.type,
        ...(v.validFrom ? { validFrom: v.validFrom } : {}),
        ...(v.validUntil ? { validUntil: v.validUntil } : {}),
        ...(v.type === 'DISCOUNT' ? {
          discountType: v.discountType,
          discountValue: v.discountValue,
        } : {}),
        ...(v.type === 'FREE_PRODUCT' && this.giftMode === 'pre-selected' ? {
          freeProductId: v.freeProductId,
          ...(v.freeVariantId ? { freeVariantId: v.freeVariantId } : {}),
          freeProductQuantity: v.freeProductQuantity,
        } : {}),
        ...(v.type === 'FREE_PRODUCT' && this.giftMode === 'deferred' ? {
          giftCategory: v.giftCategory,
          freeProductQuantity: v.freeProductQuantity,
        } : {}),
      };
      this.voucherService.create(request).subscribe({
        next: () => {
          this.toastService.showSuccess(this.translationService.translate('vouchers.toast.created'));
          this.router.navigate(['/vouchers']);
        },
        error: () => {
          this.toastService.showError(this.translationService.translate('vouchers.toast.error_create'));
          this.isSubmitting.set(false);
        }
      });
    }
  }

  cancel(): void {
    this.router.navigate(['/vouchers']);
  }
}
