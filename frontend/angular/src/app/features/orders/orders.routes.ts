import { Routes } from '@angular/router';
import { authGuard } from '../../core/guards/auth.guard';
import { OrderListComponent } from './order-list/order-list.component';
import { OrderDetailComponent } from './order-detail/order-detail.component';

export const ordersRoutes: Routes = [
  {
    path: 'orders',
    component: OrderListComponent,
    canActivate: [authGuard],
  },
  {
    path: 'orders/:id',
    component: OrderDetailComponent,
    canActivate: [authGuard],
  },
];
