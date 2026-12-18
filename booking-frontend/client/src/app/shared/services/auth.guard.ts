import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { TokenStorage } from './token.storage';

export const authGuard: CanActivateFn = () => {
  const tokenStorage = inject(TokenStorage);
  if (tokenStorage.isAuthenticated()) {
    return true;
  }
  return inject(Router).createUrlTree(['/login']);
};
