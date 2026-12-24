import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { from, switchMap } from 'rxjs';
import { AuthService } from './auth.service';

export const authInterceptor: HttpInterceptorFn = (req, next) => {

  const authService = inject(AuthService);

  // Ne pas ajouter le token aux appels externes
  if (!req.url.startsWith('http://localhost:9999/')) {
    return next(req);
  }

  if (!authService.isAuthenticated()) {
    return next(req);
  }

  return from(authService.updateToken()).pipe(
    switchMap(() => {

      const token = authService.getToken();

      if (!token) {
        return next(req);
      }

      const authenticatedRequest = req.clone({
        setHeaders: {
          Authorization: `Bearer ${token}`
        }
      });

      return next(authenticatedRequest);
    })
  );
};
