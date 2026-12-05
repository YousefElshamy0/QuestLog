import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { map } from 'rxjs';
import { AuthService } from './auth.service';

/** Hides admin pages from members. The backend enforces the same rule. */
export const adminGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  return auth.loadCurrentUser().pipe(
    map(user => (user?.role === 'ADMIN' ? true : router.createUrlTree(['/tasks'])))
  );
};
