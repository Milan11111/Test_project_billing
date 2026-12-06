import {HttpInterceptorFn} from '@angular/common/http';

/** Attaches the current bearer access token to API requests. */
export const apiInterceptor: HttpInterceptorFn = (req, next) => {
    const token = localStorage.getItem('restaurant_token');
    return next(token ? req.clone({setHeaders: {Authorization: `Bearer ${token}`}}) : req);
};