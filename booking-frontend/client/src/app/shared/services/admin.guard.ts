import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { TokenStorage } from './token.storage';

export const adminGuard: CanActivateFn = () => {
  const tokenStorage = inject(TokenStorage);
  if (tokenStorage.isAuthenticated() && tokenStorage.isAdmin()) {
    return true;
  }
  return inject(Router).createUrlTree(['/trip-search']);
};
