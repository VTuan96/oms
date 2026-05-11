import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: '',
    redirectTo: '/orders',
    pathMatch: 'full'
  },
  {
    path: '',
    loadChildren: () => import('./features/auth/auth.routes').then(m => m.authRoutes)
  },
  {
    path: '',
    loadChildren: () => import('./features/dashboard/dashboard.routes').then(m => m.dashboardRoutes)
  },
  {
    path: '',
    loadChildren: () => import('./features/customers/customers.routes').then(m => m.customersRoutes)
  },
  {
    path: '',
    loadChildren: () => import('./features/products/products.routes').then(m => m.productsRoutes)
  },
  {
    path: '',
    loadChildren: () => import('./features/orders/orders.routes').then(m => m.ordersRoutes)
  },
  {
    path: '',
    loadChildren: () => import('./features/basket/basket.routes').then(m => m.basketRoutes)
  },
  {
    path: '',
    loadChildren: () => import('./features/reports/reports.routes').then(m => m.reportsRoutes)
  },
  {
    path: '',
    loadChildren: () => import('./features/inventory/inventory.routes').then(m => m.inventoryRoutes)
  },
  {
    path: '',
    loadChildren: () => import('./features/vouchers/vouchers.routes').then(m => m.vouchersRoutes)
  },
  {
    path: '**',
    redirectTo: '/login'
  }
];
