import { Component, OnInit, OnDestroy, inject, signal, ChangeDetectionStrategy } from '@angular/core';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { Subject } from 'rxjs';
import { debounceTime, distinctUntilChanged, takeUntil } from 'rxjs/operators';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';

import { VoucherService } from '../voucher.service';
import { Voucher, VoucherStatus } from '../voucher.model';
import { TranslatePipe } from '../../../shared/pipes/translate.pipe';
import { TranslationService } from '../../../core/services/translation.service';
import { ToastService } from '../../../core/services/toast.service';

@Component({
  selector: 'app-voucher-list',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatTableModule,
    MatButtonModule,
    MatIconModule,
    MatProgressSpinnerModule,
    MatFormFieldModule,
    MatInputModule,
    TranslatePipe,
  ],
  templateUrl: './voucher-list.component.html',
  styleUrl: './voucher-list.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class VoucherListComponent implements OnInit, OnDestroy {
  private voucherService = inject(VoucherService);
  private toastService = inject(ToastService);
  private translationService = inject(TranslationService);
  private router = inject(Router);

  vouchers = signal<Voucher[]>([]);
  isLoading = signal(false);
  statusFilter = signal<VoucherStatus | null>('ACTIVE');
  searchControl = new FormControl('');

  readonly statusChips: VoucherStatus[] = ['ACTIVE', 'USED', 'EXPIRED'];

  displayedColumns = ['code', 'type', 'status', 'validFrom', 'validUntil', 'actions'];

  private destroy$ = new Subject<void>();

  ngOnInit(): void {
    this.loadVouchers();

    this.searchControl.valueChanges.pipe(
      debounceTime(300),
      distinctUntilChanged(),
      takeUntil(this.destroy$),
    ).subscribe(() => this.loadVouchers());
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  loadVouchers(): void {
    this.isLoading.set(true);
    const code = this.searchControl.value || undefined;
    const status = this.statusFilter() ?? undefined;
    this.voucherService.getAll(code, status).subscribe({
      next: res => {
        this.vouchers.set(res.data);
        this.isLoading.set(false);
      },
      error: () => {
        this.toastService.showError(this.translationService.translate('vouchers.toast.error_load'));
        this.isLoading.set(false);
      }
    });
  }

  toggleStatus(status: VoucherStatus): void {
    this.statusFilter.set(this.statusFilter() === status ? null : status);
    this.loadVouchers();
  }

  navigateToNew(): void {
    this.router.navigate(['/vouchers/new']);
  }

  navigateToEdit(id: string): void {
    this.router.navigate(['/vouchers', id, 'edit']);
  }

  deactivate(id: string): void {
    this.voucherService.deactivate(id).subscribe({
      next: () => {
        this.toastService.showSuccess(this.translationService.translate('vouchers.toast.deactivated'));
        this.loadVouchers();
      },
      error: () => this.toastService.showError(this.translationService.translate('vouchers.toast.error_deactivate'))
    });
  }

  getTranslatedVoucherType(label: string): string {
    const typeMap: { [key: string]: string } = {
      'Discount': 'vouchers.type_discount',
      'Pre-Selected Gift': 'vouchers.form.gift_mode_pre_selected',
      'Deferred Gift': 'vouchers.form.gift_mode_deferred',
      'Free Product': 'vouchers.type_free_product'
    };
    const key = typeMap[label];
    return key ? this.translationService.translate(key) : label;
  }

  getTranslatedGiftCategory(label: string): string {
    const categoryMap: { [key: string]: string } = {
      'Contact Lens': 'vouchers.gift_category_contact_lens',
      'Accessories': 'vouchers.gift_category_accessories'
    };
    const key = categoryMap[label];
    return key ? this.translationService.translate(key) : label;
  }

  getTranslatedStatus(status: string): string {
    const statusMap: { [key: string]: string } = {
      'ACTIVE': 'vouchers.status_active',
      'USED': 'vouchers.status_used',
      'EXPIRED': 'vouchers.status_expired'
    };
    const key = statusMap[status];
    return key ? this.translationService.translate(key) : status;
  }
}
