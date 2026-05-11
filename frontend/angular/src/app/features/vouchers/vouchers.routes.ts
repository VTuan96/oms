import { Routes } from '@angular/router';
import { authGuard } from '../../core/guards/auth.guard';
import { VoucherListComponent } from './voucher-list/voucher-list.component';
import { VoucherFormComponent } from './voucher-form/voucher-form.component';

export const vouchersRoutes: Routes = [
  {
    path: 'vouchers',
    component: VoucherListComponent,
    canActivate: [authGuard],
  },
  {
    path: 'vouchers/new',
    component: VoucherFormComponent,
    canActivate: [authGuard],
  },
  {
    path: 'vouchers/:id/edit',
    component: VoucherFormComponent,
    canActivate: [authGuard],
  },
];
