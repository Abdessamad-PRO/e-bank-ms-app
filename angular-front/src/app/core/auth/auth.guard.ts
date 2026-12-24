import { inject } from '@angular/core';
import {
  CanActivateFn,
  Router
} from '@angular/router';

import { AuthService } from './auth.service';

export const authGuard: CanActivateFn = async () => {

  const authService = inject(AuthService);
  const router = inject(Router);

  if (authService.isAuthenticated()) {
    return true;
  }

  await authService.login();

  return false;
};

export function roleGuard(
  expectedRole: string
): CanActivateFn {

  return () => {

    const authService = inject(AuthService);
    const router = inject(Router);

    if (!authService.isAuthenticated()) {
      void authService.login();
      return false;
    }

    if (authService.hasRole(expectedRole)) {
      return true;
    }

    return router.createUrlTree(['/access-denied']);
  };
};
