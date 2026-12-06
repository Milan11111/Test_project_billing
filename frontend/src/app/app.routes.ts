import {Routes} from '@angular/router';
import {authGuard} from './core/auth.guard';

/** Defines authenticated feature routes for the restaurant POS workspace. */
export const routes: Routes = [
    {path: 'login', loadComponent: () => import('./features/login/login.component').then(m => m.LoginComponent)},
    {path: '', pathMatch: 'full', redirectTo: 'dashboard'},
    ...['dashboard', 'menu', 'orders', 'kitchen', 'tables', 'reservations', 'customers', 'inventory', 'billing', 'payments', 'reports', 'staff', 'branches', 'admin'].map(section => ({
        path: section,
        canActivate: [authGuard],
        data: {section},
        loadComponent: () => import('./features/workspace/workspace.component').then(m => m.WorkspaceComponent)
    })),
    {path: '**', redirectTo: 'dashboard'}
];
