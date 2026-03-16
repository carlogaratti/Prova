import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-forbidden',
  standalone: true,
  imports: [RouterLink],
  template: `
    <div class="forbidden">
      <h1>403</h1>
      <p>You do not have permission to access this page.</p>
      <a routerLink="/dashboard" class="btn btn-primary">Back to Dashboard</a>
    </div>
  `,
  styles: [`
    .forbidden {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      height: 100vh;
      gap: 1rem;
      text-align: center;
      h1 { font-size: 5rem; margin: 0; color: var(--danger); }
      p  { color: var(--text-secondary); }
    }
  `]
})
export class ForbiddenComponent {}
