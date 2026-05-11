import { Routes } from '@angular/router';
import { authGuard } from '../../core/guards/auth.guard';
import { BasketComponent } from './basket.component';

export const basketRoutes: Routes = [
  {
    path: 'basket',
    component: BasketComponent,
    canActivate: [authGuard],
  },
];
