import {Component} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormBuilder, ReactiveFormsModule, Validators} from '@angular/forms';
import {Router} from '@angular/router';
import {MatCardModule} from '@angular/material/card';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatInputModule} from '@angular/material/input';
import {MatButtonModule} from '@angular/material/button';
import {AuthService} from '../../core/auth.service';

/** Presents the restaurant staff sign-in form. */
@Component({
    standalone: true,
    selector: 'app-login',
    imports: [CommonModule, ReactiveFormsModule, MatCardModule, MatFormFieldModule, MatInputModule, MatButtonModule],
    template: `
        <main class="login-wrap">
            <mat-card><h1>Restaurant POS</h1>
                <p>Sign in to your branch workspace</p>
                <form [formGroup]="form" (ngSubmit)="submit()">
                    <mat-form-field appearance="outline">
                        <mat-label>Username</mat-label>
                        <input matInput formControlName="username" autocomplete="username"></mat-form-field>
                    <mat-form-field appearance="outline">
                        <mat-label>Branch ID (optional)</mat-label>
                        <input matInput type="number" formControlName="branchId" placeholder="Default assigned branch">
                    </mat-form-field>
                    <mat-form-field appearance="outline">
                        <mat-label>Password</mat-label>
                        <input matInput type="password" formControlName="password" autocomplete="current-password">
                    </mat-form-field>
                    <p class="error" *ngIf="error">{{ error }}</p>
                    <button mat-flat-button color="primary"
                            [disabled]="form.invalid||busy">{{ busy ? 'Signing in…' : 'Sign in' }}
                    </button>
                </form>
            </mat-card>
        </main>`,
    styles: [`.login-wrap {
        min-height: 100vh;
        display: grid;
        place-items: center;
        padding: 20px;
        background: #f4f6fa
    }

    mat-card {
        width: min(420px, 100%);
        padding: 28px
    }

    form {
        display: grid;
        gap: 8px
    }

    mat-form-field {
        width: 100%
    }

    .error {
        color: #b42318
    }`]
})
export class LoginComponent {
    form: any;
    error='';
    busy=false;

    constructor(
        private fb:FormBuilder,
        private auth:AuthService,
        private router:Router
    ){
        this.form=this.fb.group({
            username:['admin',Validators.required],
            branchId:[null as number|null],
            password:['',Validators.required]
        });
    }

    /** Submits credentials and opens the dashboard after successful authentication. */ submit() {
        if (this.form.invalid) return;
        this.busy = true;
        this.auth.login(this.form.value.username!, this.form.value.password!, this.form.value.branchId || undefined).subscribe({
            next: () => this.router.navigateByUrl('/dashboard'),
            error: e => {
                this.error = e.error?.error || 'Unable to sign in';
                this.busy = false;
            }
        });
    }
}
