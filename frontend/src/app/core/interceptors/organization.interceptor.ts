import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { OperatorService } from '../services/operator.service';

export const organizationInterceptor: HttpInterceptorFn = (request, next) => {
  const operatorService = inject(OperatorService);

  return next(request.clone({
    setHeaders: {
      organization: operatorService.selected()
    }
  }));
};