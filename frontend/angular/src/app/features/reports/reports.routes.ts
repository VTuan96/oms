import { Routes } from '@angular/router';
import { authGuard } from '../../core/guards/auth.guard';
import { ReportsComponent } from './reports.component';

export const reportsRoutes: Routes = [
  {
    path: 'reports',
    component: ReportsComponent,
    canActivate: [authGuard],
  },
];
