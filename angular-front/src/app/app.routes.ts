import { Routes } from '@angular/router';

import { authGuard, roleGuard } from './core/auth/auth.guard';

import { AccountsComponent } from './accounts/accounts.component';
import { BotUiComponent } from './bot-ui/bot-ui.component';
import { LoginComponent } from './core/auth/login.component';
import { MainLayoutComponent } from './layouts/main-layout.component';

export const routes: Routes = [

  {
    path: '',
    redirectTo: 'login',
    pathMatch: 'full'
  },

  {
    path: 'login',
    component: LoginComponent
  },

  {
    path: '',
    component: MainLayoutComponent,
    canActivate: [authGuard],
    children: [
      {
        path: 'accounts',
        canActivate: [roleGuard('CONSEILLER')],
        component: AccountsComponent
      },
      {
        path: 'bot',
        canActivate: [roleGuard('CONSEILLER')],
        component: BotUiComponent
      },
      {
        path: 'client',
        canActivate: [roleGuard('CLIENT')],
        loadComponent: () =>
          import('./credit/client-credit.component').then(m => m.ClientCreditComponent)
      },
      {
        path: 'conseiller',
        canActivate: [roleGuard('CONSEILLER')],
        loadComponent: () =>
          import('./credit/conseiller-credit.component').then(m => m.ConseillerCreditComponent)
      },
      {
        path: 'notifications',
        canActivate: [roleGuard('CLIENT')],
        loadComponent: () =>
          import('./credit/notifications.component').then(m => m.NotificationsComponent)
      }
    ]
  },

  {
    path: 'access-denied',
    loadComponent: () =>
      import('./shared/access-denied.component').then(m => m.AccessDeniedComponent)
  },

  {
    path: '**',
    redirectTo: 'login'
  }
];
