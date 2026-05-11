import { Component, OnInit, inject, signal, ChangeDetectionStrategy } from '@angular/core';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';

import { VoucherService } from '../voucher.service';
import { Voucher } from '../voucher.model';
import { TranslatePipe } from '../../../shared/pipes/translate.pipe';
import { TranslationService } from '../../../core/services/translation.service';
import { ToastService } from '../../../core/services/toast.service';

@Component({
  selector: 'app-voucher-list',
  standalone: true,
  imports: [
    CommonModule,
    MatTableModule,
    MatButtonModule,
    MatIconModule,
    MatProgressSpinnerModule,
    TranslatePipe,
  ],
  templateUrl: './voucher-list.component.html',
  styleUrl: './voucher-list.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class VoucherListComponent implements OnInit {
  private voucherService = inject(VoucherService);
  private toastService = inject(ToastService);
  private translationService = inject(TranslationService);
  private router = inject(Router);

  vouchers = signal<Voucher[]>([]);
  isLoading = signal(false);

  displayedColumns = ['code', 'type', 'status', 'validFrom', 'validUntil', 'actions'];

  ngOnInit(): void {
    this.loadVouchers();
  }

  loadVouchers(): void {
    this.isLoading.set(true);
    this.voucherService.getAll().subscribe({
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
}
