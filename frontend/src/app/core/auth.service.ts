import {Injectable, signal} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable, tap} from 'rxjs';

/** Owns login state and the current user's branch-scoped access token. */
@Injectable({providedIn: 'root'})
export class AuthService {
    readonly user = signal<any>(this.readUser());

    constructor(private http: HttpClient) {
    }

    /** Authenticates a user and persists the short-lived access token. */ login(username: string, password: string, branchId?: number): Observable<any> {
        return this.http.post<any>('/api/auth/login', {
            username,
            password,
            branchId: branchId || undefined
        }).pipe(tap(r => {
            localStorage.setItem('restaurant_token', r.accessToken);
            localStorage.setItem('restaurant_user', JSON.stringify(r.user));
            this.user.set(r.user);
        }));
    }

    /** Removes local authentication state. */ logout(): void {
        localStorage.removeItem('restaurant_token');
        localStorage.removeItem('restaurant_user');
        this.user.set(null);
    }

    /** Returns whether an access token is available. */ isLoggedIn(): boolean {
        return !!localStorage.getItem('restaurant_token');
    }

    private readUser(): any {
        try {
            return JSON.parse(localStorage.getItem('restaurant_user') || 'null')
        } catch {
            return null
        }
    }
}