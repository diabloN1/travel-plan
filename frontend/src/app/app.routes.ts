import { Routes } from '@angular/router';
import { roleGuard } from './core/guard/role.guard';
import { guestGuard } from './core/guard/guest.guard';

export const routes: Routes = [
  {
    path: '',
    pathMatch: 'full',
    loadComponent: () => import('./feature/home/home.component').then((m) => m.HomeComponent),
  },
  {
    path: 'auth',
    canActivate: [guestGuard],
    loadComponent: () => import('./feature/auth/auth.component').then((m) => m.AuthComponent),
  },
  {
    path: 'manager',
    canActivateChild: [roleGuard(['TRAVEL_MANAGER'])],
    children: [
      {
        path: '',
        redirectTo: 'dashboard',
        pathMatch: 'full',
      },
      {
        path: 'dashboard',
        loadComponent: () =>
          import('./feature/manager/dashboard/manager-dashboard.component').then(
            (m) => m.ManagerDashboardComponent,
          ),
      },
      {
        path: 'profile',
        loadComponent: () =>
          import('./feature/manager/profile/manager-profile.component').then(
            (m) => m.ManagerProfileComponent,
          ),
      },
      {
        path: 'destinations',
        loadComponent: () =>
          import('./feature/manager/destinations/manager-destinations.component').then(
            (m) => m.ManagerDestinationsComponent,
          ),
      },
    ],
  },
];
