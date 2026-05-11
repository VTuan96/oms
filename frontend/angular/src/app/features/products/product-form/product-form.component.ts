import { Component, OnInit, signal, ChangeDetectionStrategy } from '@angular/core';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { FormArray, FormBuilder, FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatIconModule } from '@angular/material/icon';
import { MatDialog } from '@angular/material/dialog';
import { CommonModule } from '@angular/common';

import { ProductService } from '../product.service';
import type { ProductRequest } from '../product.service';
import { GDiaType, ProductType } from '../product.model';
import { ToastService } from '../../../core/services/toast.service';
import { TranslationService } from '../../../core/services/translation.service';
import { ConfirmDialogComponent, ConfirmDialogData } from '../../../shared/components/confirm-dialog/confirm-dialog.component';
import { VALID_POWERS } from './product-form.constants';
import { minLengthArray, noDuplicatePowers } from './product-form.validators';
import { TranslatePipe } from '../../../shared/pipes/translate.pipe';
import { GDiaTypeLabelPipe } from '../gdia-type-label.pipe';

@Component({
  selector: 'app-product-form',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    RouterModule,
    MatButtonModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatIconModule,
    TranslatePipe,
    GDiaTypeLabelPipe,
  ],
  templateUrl: './product-form.component.html',
  styleUrl: './product-form.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ProductFormComponent implements OnInit {
  form!: FormGroup;
  typeControl = new FormControl<ProductType>('CONTACT_LENS', { nonNullable: true });
  diaControl = new FormControl<number | null>(null);
  gdiaControl = new FormControl<number | null>(null);
  gdiaTypeControl = new FormControl<GDiaType | null>(null);
  isLoading = signal(false);
  isEditMode = false;
  productId: string | null = null;
  readonly validPowers = VALID_POWERS;
  readonly DIA_OPTIONS = [14.0, 14.2, 14.5];
  readonly GDIA_OPTIONS = [12.6, 12.7, 12.9, 13.0, 13.1, 13.2, 13.3, 13.6, 13.65, 13.9];
  readonly GDIA_TYPE_OPTIONS: GDiaType[] = ['NON_ENLARGING', 'SLIGHTLY_ENLARGING', 'MEDIUM_ENLARGING', 'LARGE_ENLARGING'];

  constructor(
    private fb: FormBuilder,
    private route: ActivatedRoute,
    private router: Router,
    private productService: ProductService,
    private toastService: ToastService,
    private t: TranslationService,
    private dialog: MatDialog,
  ) {}

  ngOnInit(): void {
    this.form = this.fb.group({
      name: ['', Validators.required],
      code: ['', Validators.required],
      price: [null, [Validators.required, Validators.min(0)]],
      variants: this.fb.array([], [minLengthArray(1), noDuplicatePowers()]),
      totalQuantity: [null as number | null],
      packagingColor: ['#000000', [Validators.pattern(/^#[0-9A-Fa-f]{6}$/)]],
    });

    // Update validators when type changes
    this.typeControl.valueChanges.subscribe(type => {
      this.onTypeChange(type);
    });

    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.isEditMode = true;
      this.productId = id;
      this.isLoading.set(true);
      this.productService.getById(this.productId).subscribe({
        next: (response) => {
          const product = response.data;
          this.typeControl.setValue(product.type ?? 'CONTACT_LENS');
          this.form.patchValue({
            name: product.name,
            code: product.code,
            price: product.price,
            totalQuantity: product.totalQuantity ?? null,
            packagingColor: product.metadata?.['packaging_color'] ?? '#000000',
          });

          this.diaControl.setValue(product.dia ?? null);
          this.gdiaControl.setValue(product.gdia ?? null);
          this.gdiaTypeControl.setValue(product.gdiaType ?? null);

          const variantsArray = this.variantsArray;
          variantsArray.clear();
          (product.variants ?? []).forEach(v => {
            this.addVariant(v.id, v.power, v.quantity);
          });

          this.isLoading.set(false);
        },
        error: () => {
          this.isLoading.set(false);
        },
      });
    }
  }

  onTypeChange(type: ProductType): void {
    if (type === 'CONTACT_LENS') {
      // Clear totalQuantity, restore variant validation
      this.form.get('totalQuantity')?.setValue(null);
      this.form.get('totalQuantity')?.clearValidators();
      this.form.get('totalQuantity')?.updateValueAndValidity();
      const variantsArray = this.variantsArray;
      variantsArray.setValidators([minLengthArray(1), noDuplicatePowers()]);
      variantsArray.updateValueAndValidity();
    } else {
      // ACCESSORIES: clear variants, set totalQuantity validators
      this.variantsArray.clear();
      this.variantsArray.clearValidators();
      this.variantsArray.updateValueAndValidity();
      this.form.get('totalQuantity')?.setValidators([Validators.required, Validators.min(0), Validators.pattern(/^\d+$/)]);
      this.form.get('totalQuantity')?.updateValueAndValidity();
    }
  }

  get variantsArray(): FormArray {
    return this.form.get('variants') as FormArray;
  }

  get totalQuantity(): number {
    return (this.variantsArray.value as Array<{ quantity: number | null }>)
      .reduce((sum, v) => sum + (Number(v.quantity) || 0), 0);
  }

  addVariant(id?: string, power?: number, quantity?: number): void {
    const group = this.fb.group({
      id: [id ?? null],
      power: [power ?? null, Validators.required],
      quantity: [quantity ?? null, [Validators.required, Validators.min(0)]],
    });
    this.variantsArray.push(group);
  }

  removeVariant(index: number): void {
    this.variantsArray.removeAt(index);
  }

  onSubmit(): void {
    if (this.form.invalid) return;

    this.isLoading.set(true);
    const raw = this.form.value;
    const type = this.typeControl.value;
    const data: ProductRequest = {
      name: raw.name,
      code: raw.code,
      price: parseInt(raw.price, 10),
      type,
      variants: type === 'CONTACT_LENS'
        ? (raw.variants as Array<{ id: string | null; power: number; quantity: number }>).map(v => ({
            id: v.id || null,
            power: v.power,
            quantity: v.quantity,
          }))
        : [],
      totalQuantity: type === 'ACCESSORIES' ? parseInt(raw.totalQuantity, 10) : undefined,
      metadata: { packaging_color: raw.packagingColor },
      attributes: {},
      dia: this.diaControl.value ?? undefined,
      gdia: this.gdiaControl.value ?? undefined,
      gdiaType: this.gdiaTypeControl.value ?? undefined,
    };

    const request$ = this.isEditMode && this.productId
      ? this.productService.update(this.productId, data)
      : this.productService.create(data);

    request$.subscribe({
      next: () => {
        this.isLoading.set(false);
        this.toastService.showSuccess(this.t.translate('products.toast.saved'));
        this.router.navigate(['/products']);
      },
      error: (err: HttpErrorResponse) => {
        this.isLoading.set(false);
        if (err.status === 400 && err.error?.message?.includes('Product code already exists')) {
          this.form.get('code')?.setErrors({ serverError: 'Product code already exists' });
        } else {
          this.toastService.showError(this.t.translate('products.toast.error_save'));
        }
      },
    });
  }

  onDelete(): void {
    const dialogRef = this.dialog.open(ConfirmDialogComponent, {
      data: {
        title: 'Delete Product',
        message: 'Are you sure you want to delete this product? This action cannot be undone.',
      } as ConfirmDialogData,
    });

    dialogRef.afterClosed().subscribe((confirmed: boolean) => {
      if (confirmed && this.productId) {
        this.isLoading.set(true);
        this.productService.delete(this.productId).subscribe({
          next: () => {
            this.isLoading.set(false);
            this.toastService.showSuccess(this.t.translate('products.toast.deleted'));
            this.router.navigate(['/products']);
          },
          error: () => {
            this.isLoading.set(false);
            this.toastService.showError(this.t.translate('products.toast.error_delete'));
          },
        });
      }
    });
  }
}
