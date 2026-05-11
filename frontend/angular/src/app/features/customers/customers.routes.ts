import { Routes } from '@angular/router';
import { authGuard } from '../../core/guards/auth.guard';
import { CustomerListComponent } from './customer-list/customer-list.component';
import { CustomerDetailComponent } from './customer-detail/customer-detail.component';
import { CustomerFormComponent } from './customer-form/customer-form.component';

export const customersRoutes: Routes = [
  {
    path: 'customers',
    component: CustomerListComponent,
    canActivate: [authGuard],
  },
  {
    path: 'customers/new',
    component: CustomerFormComponent,
    canActivate: [authGuard],
  },
  {
    path: 'customers/:id',
    component: CustomerDetailComponent,
    canActivate: [authGuard],
  },
  {
    path: 'customers/:id/edit',
    component: CustomerFormComponent,
    canActivate: [authGuard],
  },
];
