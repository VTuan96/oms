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
import { MatButtonToggleModule } from '@angular/material/button-toggle';

import { ProductService } from '../product.service';
import { Product, ProductType, GDiaType, VariantListItem } from '../product.model';
import { LoadingSpinnerComponent } from '../../../shared/components/loading-spinner/loading-spinner.component';
import { CommonModule } from '@angular/common';
import { VALID_POWERS } from '../product-form/product-form.constants';
import { TranslatePipe } from '../../../shared/pipes/translate.pipe';
import { VndCurrencyPipe } from '../../../shared/pipes/vnd-currency.pipe';
import { ProductTypeLabelPipe } from '../product-type-label.pipe';
import { GDiaTypeLabelPipe } from '../gdia-type-label.pipe';
import { FilterStateService } from '../../../core/services/filter-state.service';

@Component({
  selector: 'app-product-list',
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
    MatButtonToggleModule,
    LoadingSpinnerComponent,
    TranslatePipe,
    VndCurrencyPipe,
    ProductTypeLabelPipe,
    GDiaTypeLabelPipe,
  ],
  templateUrl: './product-list.component.html',
  styleUrl: './product-list.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ProductListComponent implements OnInit, OnDestroy {
  products = signal<Product[]>([]);
  variants = signal<VariantListItem[]>([]);
  totalProducts = signal(0);
  isLoading = signal(false);
  currentPage = signal(0);
  pageSize = signal(20);
  stockFilter = signal<string>('true'); // default: in stock only
  viewMode = signal<'product' | 'variant'>('product');

  nameControl = new FormControl('');
  codeControl = new FormControl('');
  powerControl = new FormControl<number[] | null>(null);
  typeControl = new FormControl<ProductType | ''>('');
  diaControl = new FormControl<number | null>(null);
  gdiaControl = new FormControl<number | null>(null);
  gdiaTypeControl = new FormControl<GDiaType | null>(null);

  readonly DIA_OPTIONS = [14.0, 14.2, 14.5];
  readonly GDIA_OPTIONS = [12.6, 12.7, 12.9, 13.0, 13.1, 13.2, 13.3, 13.6, 13.65, 13.9];
  readonly GDIA_TYPE_OPTIONS: GDiaType[] = ['NON_ENLARGING', 'SLIGHTLY_ENLARGING', 'MEDIUM_ENLARGING', 'LARGE_ENLARGING'];

  productColumns = ['name', 'code', 'price', 'type', 'dia', 'gdia', 'gdiaType', 'stock', 'packagingColor', 'actions'];
  variantColumns = ['name', 'code', 'power', 'stock', 'price', 'packagingColor', 'actions'];

  readonly validPowers = VALID_POWERS;

  private destroy$ = new Subject<void>();
  private readonly STATE_KEY = 'product-list';

  constructor(
    private productService: ProductService,
    private router: Router,
    private filterStateService: FilterStateService,
  ) {}

  ngOnInit(): void {
    // Restore saved filter state if available
    const saved = this.filterStateService.load(this.STATE_KEY);
    if (saved) {
      const f = saved.filters;
      if (f['name'] != null) this.nameControl.setValue(f['name'] as string, { emitEvent: false });
      if (f['code'] != null) this.codeControl.setValue(f['code'] as string, { emitEvent: false });
      if (f['power'] != null) this.powerControl.setValue(f['power'] as number[], { emitEvent: false });
      if (f['type'] != null) this.typeControl.setValue(f['type'] as ProductType | '', { emitEvent: false });
      if (f['dia'] != null) this.diaControl.setValue(f['dia'] as number, { emitEvent: false });
      if (f['gdia'] != null) this.gdiaControl.setValue(f['gdia'] as number, { emitEvent: false });
      if (f['gdiaType'] != null) this.gdiaTypeControl.setValue(f['gdiaType'] as GDiaType, { emitEvent: false });
      if (f['stockFilter'] != null) this.stockFilter.set(f['stockFilter'] as string);
      if (f['viewMode'] != null) this.viewMode.set(f['viewMode'] as 'product' | 'variant');
      this.currentPage.set(saved.page);
    }

    this.loadProducts();

    this.nameControl.valueChanges.pipe(
      debounceTime(300),
      distinctUntilChanged(),
      takeUntil(this.destroy$),
    ).subscribe(() => {
      this.currentPage.set(0);
      this.loadProducts();
    });

    this.codeControl.valueChanges.pipe(
      debounceTime(300),
      distinctUntilChanged(),
      takeUntil(this.destroy$),
    ).subscribe(() => {
      this.currentPage.set(0);
      this.loadProducts();
    });

    this.powerControl.valueChanges.pipe(
      debounceTime(300),
      distinctUntilChanged(),
      takeUntil(this.destroy$),
    ).subscribe(() => {
      this.currentPage.set(0);
      this.loadProducts();
    });

    this.typeControl.valueChanges.pipe(
      debounceTime(300),
      distinctUntilChanged(),
      takeUntil(this.destroy$),
    ).subscribe(() => {
      this.currentPage.set(0);
      this.loadProducts();
    });

    this.diaControl.valueChanges.pipe(
      debounceTime(300),
      distinctUntilChanged(),
      takeUntil(this.destroy$),
    ).subscribe(() => {
      this.currentPage.set(0);
      this.loadProducts();
    });

    this.gdiaControl.valueChanges.pipe(
      debounceTime(300),
      distinctUntilChanged(),
      takeUntil(this.destroy$),
    ).subscribe(() => {
      this.currentPage.set(0);
      this.loadProducts();
    });

    this.gdiaTypeControl.valueChanges.pipe(
      debounceTime(300),
      distinctUntilChanged(),
      takeUntil(this.destroy$),
    ).subscribe(() => {
      this.currentPage.set(0);
      this.loadProducts();
    });
  }

  ngOnDestroy(): void {
    this.saveFilterState();
    this.destroy$.next();
    this.destroy$.complete();
  }

  private saveFilterState(): void {
    this.filterStateService.save(this.STATE_KEY, {
      filters: {
        name: this.nameControl.value,
        code: this.codeControl.value,
        power: this.powerControl.value,
        type: this.typeControl.value,
        dia: this.diaControl.value,
        gdia: this.gdiaControl.value,
        gdiaType: this.gdiaTypeControl.value,
        stockFilter: this.stockFilter(),
        viewMode: this.viewMode(),
      },
      page: this.currentPage(),
    });
  }

  loadProducts(): void {
    this.isLoading.set(true);
    const name = this.nameControl.value || undefined;
    const code = this.codeControl.value || undefined;
    const stockFilterValue = this.stockFilter();
    const inStock = stockFilterValue === 'true' ? true : stockFilterValue === 'false' ? false : undefined;
    const powerValue = this.powerControl.value;
    const power = powerValue && powerValue.length > 0 ? powerValue : undefined;
    const typeValue = this.typeControl.value;
    const type = typeValue ? (typeValue as ProductType) : undefined;
    const dia = this.diaControl.value ?? undefined;
    const gdia = this.gdiaControl.value ?? undefined;
    const gdiaTypeValue = this.gdiaTypeControl.value;
    const gdiaType = gdiaTypeValue ?? undefined;

    if (this.viewMode() === 'variant') {
      this.productService.getVariants({
        name,
        code,
        inStock,
        power,
        page: this.currentPage(),
        size: this.pageSize(),
      }).subscribe({
        next: (response) => {
          this.variants.set(response.data);
          this.totalProducts.set(response.total);
          this.isLoading.set(false);
        },
        error: () => {
          this.isLoading.set(false);
        },
      });
    } else {
      this.productService.getAll({
        name,
        code,
        inStock,
        power,
        type,
        dia,
        gdia,
        gdiaType,
        page: this.currentPage(),
        size: this.pageSize(),
      }).subscribe({
        next: (response) => {
          this.products.set(response.data);
          this.totalProducts.set(response.total);
          this.isLoading.set(false);
        },
        error: () => {
          this.isLoading.set(false);
        },
      });
    }
  }

  onStockFilterChange(value: string): void {
    this.stockFilter.set(value);
    this.currentPage.set(0);
    this.loadProducts();
  }

  clearFilters(): void {
    this.nameControl.setValue('', { emitEvent: false });
    this.codeControl.setValue('', { emitEvent: false });
    this.powerControl.setValue(null, { emitEvent: false });
    this.typeControl.setValue('', { emitEvent: false });
    this.diaControl.setValue(null, { emitEvent: false });
    this.gdiaControl.setValue(null, { emitEvent: false });
    this.gdiaTypeControl.setValue(null, { emitEvent: false });
    this.stockFilter.set('true');
    this.currentPage.set(0);
    this.filterStateService.clear(this.STATE_KEY);
    this.loadProducts();
  }

  onViewModeChange(mode: 'product' | 'variant'): void {
    this.viewMode.set(mode);
    this.currentPage.set(0);
    this.loadProducts();
  }

  onPageChange(event: PageEvent): void {
    this.currentPage.set(event.pageIndex);
    this.pageSize.set(event.pageSize);
    this.loadProducts();
  }

  onRowClick(id: number): void {
    this.saveFilterState();
    this.router.navigate(['/products', id, 'edit']);
  }

  viewDetail(id: number): void {
    this.saveFilterState();
    this.router.navigate(['/products', id, 'detail']);
  }
}
