import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';
import { RoleName } from './models';

/** Guards only improve navigation. The backend checks every request again. */
export const authGuard: CanActivateFn = (_route, state) =>
  inject(AuthService).user() !== null
  || inject(Router).createUrlTree(['/login'], { queryParams: state.url === '/' ? {} : { returnUrl: state.url } });

export const guestGuard: CanActivateFn = () =>
  inject(AuthService).user() === null || inject(Router).createUrlTree(['/dashboard']);

export const roleGuard = (...roles: RoleName[]): CanActivateFn => () => {
  const role = inject(AuthService).role();
  return (role !== null && roles.includes(role)) || inject(Router).createUrlTree(['/no-access']);
};
