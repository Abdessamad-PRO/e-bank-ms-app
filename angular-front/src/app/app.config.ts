import {
  ApplicationConfig,
  provideAppInitializer,
  inject
} from '@angular/core';

import {
  provideRouter
} from '@angular/router';

import {
  provideHttpClient,
  withInterceptors
} from '@angular/common/http';

import { routes } from './app.routes';
import { AuthService } from './core/auth/auth.service';
import { authInterceptor } from './core/auth/auth.interceptor';
import {loadingInterceptorInterceptor} from './interceptors/loading-interceptor.interceptor';
import {provideMarkdown} from 'ngx-markdown';

export const appConfig: ApplicationConfig = {
  providers: [
    provideRouter(routes),

    provideHttpClient(
      withInterceptors([authInterceptor, loadingInterceptorInterceptor])
    ),

    provideAppInitializer(() => {
      return inject(AuthService).init();
    }),

    provideMarkdown()
  ]
};
