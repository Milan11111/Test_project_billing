import {Component} from '@angular/core';
import {CommonModule} from '@angular/common';
import {Router, RouterLink, RouterLinkActive, RouterOutlet} from '@angular/router';
import {MatToolbarModule} from '@angular/material/toolbar';
import {MatSidenavModule} from '@angular/material/sidenav';
import {MatListModule} from '@angular/material/list';
import {MatIconModule} from '@angular/material/icon';
import {MatButtonModule} from '@angular/material/button';
import {AuthService} from './core/auth.service';

/** Root application shell with role-aware navigation and responsive layout. */
@Component({
    selector: 'app-root',
    standalone: true,
    imports: [CommonModule, RouterOutlet, RouterLink, RouterLinkActive, MatToolbarModule, MatSidenavModule, MatListModule, MatIconModule, MatButtonModule],
    template: `
        <ng-container *ngIf="auth.isLoggedIn();else publicView">
            <mat-toolbar class="topbar">
                <button mat-icon-button class="mobile-menu" (click)="opened=!opened">
                    <mat-icon>menu</mat-icon>
                </button>
                <strong>Restaurant<span>OS</span></strong><span class="spacer"></span><span
                    class="branch">{{ auth.user()?.displayName || auth.user()?.username }}
                · Branch {{ auth.user()?.branchId }}</span>
                <button mat-button (click)="logout()">Sign out</button>
            </mat-toolbar>
            <mat-sidenav-container class="layout">
                <mat-sidenav [mode]="mobile?'over':'side'" [opened]="!mobile||opened">
                    <div class="nav-caption">WORKSPACE</div>
                    <mat-nav-list><a mat-list-item *ngFor="let item of visibleLinks" [routerLink]="item.path"
                                     routerLinkActive="active" (click)="opened=false">
                        <mat-icon matListItemIcon>{{ item.icon }}</mat-icon>
                        <span matListItemTitle>{{ item.label }}</span></a></mat-nav-list>
                    <div class="nav-foot">Restaurant Management<br><small>Branch-aware POS</small></div>
                </mat-sidenav>
                <mat-sidenav-content>
                    <router-outlet/>
                </mat-sidenav-content>
            </mat-sidenav-container>
        </ng-container>
        <ng-template #publicView>
            <router-outlet/>
        </ng-template>`,
    styles: [`.topbar {
        background: #17243a;
        color: #fff;
        height: 62px
    }

    .topbar strong {
        font-size: 20px
    }

    .topbar strong span {
        color: #7dd3fc
    }

    .topbar button {
        color: #fff
    }

    .topbar button:hover {
        background: rgba(255, 255, 255, .12)
    }

    .spacer {
        flex: 1
    }

    .branch {
        font-size: 13px;
        color: #d7deea;
        margin-right: 18px
    }

    .layout {
        height: calc(100vh - 62px)
    }

    mat-sidenav {
        width: 245px;
        background: #fff;
        border-right: 1px solid #e8edf3
    }

    .nav-caption {
        padding: 24px 18px 8px;
        color: #94a3b8;
        font-size: 11px;
        font-weight: 700;
        letter-spacing: 1px
    }

    .active {
        background: #eaf2ff;
        color: #1d4ed8;
        border-radius: 8px
    }

    .nav-foot {
        position: absolute;
        bottom: 20px;
        left: 20px;
        color: #475569;
        font-size: 13px
    }

    .nav-foot small {
        color: #94a3b8
    }

    .mobile-menu {
        display: none
    }

    @media (max-width: 700px) {
        .mobile-menu {
            display: inline-flex
        }

        .branch {
            display: none
        }

        mat-sidenav {
            width: 260px
        }
    }`]
})
export class AppComponent {
    opened = false;
    mobile = window.innerWidth < 700;
    links = [{path: '/dashboard', label: 'Dashboard', icon: 'dashboard'}, {
        path: '/orders',
        label: 'Orders & POS',
        icon: 'receipt_long'
    }, {path: '/kitchen', label: 'Kitchen queue', icon: 'soup_kitchen'}, {
        path: '/menu',
        label: 'Menu',
        icon: 'restaurant_menu'
    }, {path: '/tables', label: 'Tables', icon: 'table_restaurant'}, {
        path: '/reservations',
        label: 'Reservations',
        icon: 'event'
    }, {path: '/customers', label: 'Customers', icon: 'groups'}, {
        path: '/billing',
        label: 'Billing & invoices',
        icon: 'request_quote'
    }, {path: '/payments', label: 'Payments', icon: 'payments'}, {
        path: '/inventory',
        label: 'Inventory',
        icon: 'inventory_2'
    }, {path: '/reports', label: 'Reports', icon: 'analytics'}, {
        path: '/staff',
        label: 'Staff & roles',
        icon: 'badge'
    }, {path: '/branches', label: 'Branches', icon: 'store'}, {path: '/admin', label: 'Settings', icon: 'settings'}];

    constructor(public auth: AuthService, private router: Router) {
        window.addEventListener('resize', () => this.mobile = window.innerWidth < 700);
    }

    get visibleLinks() {
        const roles = this.auth.user()?.roles || [];
        if (roles.includes('ROLE_ADMIN')) return this.links;
        if (roles.includes('ROLE_WAITER')) return this.links.filter(x => !['/staff', '/branches', '/admin', '/reports'].includes(x.path));
        return this.links.filter(x => ['/kitchen', '/menu', '/orders', '/tables'].includes(x.path));
    }

    /** Clears local session and navigates to sign in. */
    logout() {
        this.auth.logout();
        this.router.navigateByUrl('/login');
    }
}