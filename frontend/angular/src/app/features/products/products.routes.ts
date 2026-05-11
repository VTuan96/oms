import { Routes } from '@angular/router';
import { authGuard } from '../../core/guards/auth.guard';
import { ProductListComponent } from './product-list/product-list.component';
import { ProductFormComponent } from './product-form/product-form.component';
import { ProductDetailComponent } from './product-detail/product-detail.component';

export const productsRoutes: Routes = [
  {
    path: 'products',
    component: ProductListComponent,
    canActivate: [authGuard],
  },
  {
    path: 'products/new',
    component: ProductFormComponent,
    canActivate: [authGuard],
  },
  {
    path: 'products/:id/edit',
    component: ProductFormComponent,
    canActivate: [authGuard],
  },
  {
    path: 'products/:id/detail',
    component: ProductDetailComponent,
    canActivate: [authGuard],
  },
];
