import { HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, switchMap, throwError } from 'rxjs';
import { TokenService } from '../auth/token.service';
import { AuthService } from '../auth/auth.service';
import { Router } from '@angular/router';

export const apiInterceptor: HttpInterceptorFn = (req, next) => {
  const tokenService = inject(TokenService);
  const authService  = inject(AuthService);
  const router       = inject(Router);

  const headers: Record<string, string> = {};
  const token = tokenService.getAccessToken();
  const code  = tokenService.getTenantCode();
  if (token) headers['Authorization'] = `Bearer ${token}`;
  if (code)  headers['X-Tenant-Code'] = code;

  const authReq = Object.keys(headers).length
    ? req.clone({ setHeaders: headers })
    : req;

  return next(authReq).pipe(
    catchError((error: HttpErrorResponse) => {
      if (error.status === 401 && tokenService.getRefreshToken()) {
        return authService.refreshToken().pipe(
          switchMap(tokens => {
            const retryHeaders: Record<string, string> = { 'Authorization': `Bearer ${tokens.accessToken}` };
            if (tokens.tenantCode) retryHeaders['X-Tenant-Code'] = tokens.tenantCode;
            return next(req.clone({ setHeaders: retryHeaders }));
          }),
          catchError(() => { authService.logout(); return throwError(() => error); })
        );
      }
      if (error.status === 403) router.navigate(['/forbidden']);
      return throwError(() => error);
    })
  );
};
