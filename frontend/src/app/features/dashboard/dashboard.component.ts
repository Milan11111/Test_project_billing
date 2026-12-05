import { Component } from '@angular/core';
import { MatCardModule } from '@angular/material/card';

/** Displays the initial branch dashboard shell. */
@Component({
  standalone: true,
  selector: 'app-dashboard',
  imports: [MatCardModule],
  template: `
    <h1>Branch dashboard</h1>
    <p class="subtitle">Operational overview will appear here as dashboard APIs are implemented.</p>
    <section class="cards">
      <mat-card><mat-card-title>Today's sales</mat-card-title><mat-card-content>—</mat-card-content></mat-card>
      <mat-card><mat-card-title>Orders</mat-card-title><mat-card-content>—</mat-card-content></mat-card>
      <mat-card><mat-card-title>Pending kitchen</mat-card-title><mat-card-content>—</mat-card-content></mat-card>
      <mat-card><mat-card-title>Average order value</mat-card-title><mat-card-content>—</mat-card-content></mat-card>
    </section>
  `
})
export class DashboardComponent {}
