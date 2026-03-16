import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { roleGuard } from './core/guards/role.guard';

export const APP_ROUTES: Routes = [
  {
    path: 'login',
    loadComponent: () =>
      import('./features/auth/login/login.component').then(m => m.LoginComponent)
  },
  {
    path: 'forbidden',
    loadComponent: () =>
      import('./shared/pages/forbidden/forbidden.component').then(m => m.ForbiddenComponent)
  },
  {
    path: '',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./shared/layout/main-layout.component').then(m => m.MainLayoutComponent),
    children: [
      {
        path: '',
        redirectTo: 'dashboard',
        pathMatch: 'full'
      },
      {
        path: 'dashboard',
        loadComponent: () =>
          import('./features/dashboard/dashboard.component').then(m => m.DashboardComponent)
      },
      {
        path: 'sites',
        children: [
          {
            path: '',
            loadComponent: () =>
              import('./features/sites/site-list/site-list.component').then(m => m.SiteListComponent)
          },
          {
            path: 'new',
            canActivate: [roleGuard],
            data: { roles: ['ADMIN_TENANT'] },
            loadComponent: () =>
              import('./features/sites/site-form/site-form.component').then(m => m.SiteFormComponent)
          },
          {
            path: ':id/edit',
            canActivate: [roleGuard],
            data: { roles: ['ADMIN_TENANT'] },
            loadComponent: () =>
              import('./features/sites/site-form/site-form.component').then(m => m.SiteFormComponent)
          },
          {
            path: ':siteId/locations',
            canActivate: [roleGuard],
            data: { roles: ['ADMIN_TENANT'] },
            children: [
              {
                path: '',
                loadComponent: () =>
                  import('./features/locations/location-list/location-list.component').then(m => m.LocationListComponent)
              },
              {
                path: 'new',
                loadComponent: () =>
                  import('./features/locations/location-form/location-form.component').then(m => m.LocationFormComponent)
              },
              {
                path: ':id/edit',
                loadComponent: () =>
                  import('./features/locations/location-form/location-form.component').then(m => m.LocationFormComponent)
              }
            ]
          },
          {
            path: ':id',
            loadComponent: () =>
              import('./features/sites/site-detail/site-detail.component').then(m => m.SiteDetailComponent)
          }
        ]
      },
      {
        path: 'users',
        canActivate: [roleGuard],
        data: { roles: ['ADMIN_TENANT', 'SUPER_ADMIN'] },
        children: [
          {
            path: '',
            loadComponent: () =>
              import('./features/users/user-list/user-list.component').then(m => m.UserListComponent)
          },
          {
            path: 'new',
            loadComponent: () =>
              import('./features/users/user-form/user-form.component').then(m => m.UserFormComponent)
          }
        ]
      },
      {
        path: 'customers',
        canActivate: [roleGuard],
        data: { roles: ['ADMIN_TENANT'] },
        children: [
          {
            path: '',
            loadComponent: () =>
              import('./features/customers/customer-list/customer-list.component').then(m => m.CustomerListComponent)
          },
          {
            path: 'new',
            loadComponent: () =>
              import('./features/customers/customer-form/customer-form.component').then(m => m.CustomerFormComponent)
          },
          {
            path: ':id/edit',
            loadComponent: () =>
              import('./features/customers/customer-form/customer-form.component').then(m => m.CustomerFormComponent)
          },
          {
            path: ':id',
            loadComponent: () =>
              import('./features/customers/customer-detail/customer-detail.component').then(m => m.CustomerDetailComponent)
          }
        ]
      },
      {
        path: 'items',
        canActivate: [roleGuard],
        data: { roles: ['ADMIN_TENANT'] },
        children: [
          {
            path: '',
            loadComponent: () =>
              import('./features/items/item-list/item-list.component').then(m => m.ItemListComponent)
          },
          {
            path: 'new',
            loadComponent: () =>
              import('./features/items/item-form/item-form.component').then(m => m.ItemFormComponent)
          },
          {
            path: ':id/edit',
            loadComponent: () =>
              import('./features/items/item-form/item-form.component').then(m => m.ItemFormComponent)
          },
          {
            path: ':id',
            loadComponent: () =>
              import('./features/items/item-detail/item-detail.component').then(m => m.ItemDetailComponent)
          }
        ]
      },
      {
        path: 'tenants',
        canActivate: [roleGuard],
        data: { roles: ['SUPER_ADMIN'] },
        children: [
          {
            path: '',
            loadComponent: () =>
              import('./features/tenants/tenant-list/tenant-list.component').then(m => m.TenantListComponent)
          },
          {
            path: 'new',
            loadComponent: () =>
              import('./features/tenants/tenant-form/tenant-form.component').then(m => m.TenantFormComponent)
          }
        ]
      }
    ]
  },
  { path: '**', redirectTo: '' }
];
