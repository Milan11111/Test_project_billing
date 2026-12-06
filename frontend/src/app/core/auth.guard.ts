import {CanActivateFn, Router} from '@angular/router';
import {inject} from '@angular/core';
import {AuthService} from './auth.service';

/** Redirects unauthenticated users to the sign-in screen. */ export const authGuard: CanActivateFn = () => {
    const auth = inject(AuthService);
    return auth.isLoggedIn() || inject(Router).createUrlTree(['/login']);
};