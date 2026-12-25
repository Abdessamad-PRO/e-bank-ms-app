import { HttpContextToken, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { LoadingService } from '../services/loading.service';
import { finalize } from 'rxjs';

// Les actualisations en arriere-plan n'affichent pas le chargement
export const SILENCIEUX = new HttpContextToken(() => false);

export const loadingInterceptorInterceptor: HttpInterceptorFn = (req, next) => {
  if (req.context.get(SILENCIEUX)) return next(req);
  const loading = inject(LoadingService);
  loading.setLoading(true);
  return next(req).pipe(finalize(() => loading.setLoading(false)));
};
