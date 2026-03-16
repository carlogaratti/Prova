import { inject } from '@angular/core';
import { CanActivateFn, Router, ActivatedRouteSnapshot } from '@angular/router';
import { AuthService } from '../auth/auth.service';

/**
 * Usage in routes:
 *   canActivate: [roleGuard],
 *   data: { roles: ['ADMIN', 'SUPER_ADMIN'] }
 */
export const roleGuard: CanActivateFn = (route: ActivatedRouteSnapshot) => {
  const auth   = inject(AuthService);
  const router = inject(Router);

  const requiredRoles: string[] = route.data['roles'] ?? [];
  if (requiredRoles.length === 0) return true;

  const hasRole = requiredRoles.some(role => auth.hasRole(role));
  if (hasRole) return true;

  return router.createUrlTree(['/forbidden']);
};
