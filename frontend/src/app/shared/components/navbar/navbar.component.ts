import { Component, Input, Output, EventEmitter, inject } from '@angular/core';
import { AuthService } from '../../../core/auth/auth.service';

@Component({
  selector: 'app-navbar',
  standalone: true,
  template: `
    <header class="navbar">
      <div class="navbar__left">
        <button class="navbar__toggle" (click)="toggleSidebar.emit()">
          ☰
        </button>
      </div>

      <div class="navbar__right">
        <span class="navbar__user">{{ userEmail }}</span>
        <button class="btn btn-secondary btn-sm" (click)="logout()">
          Logout
        </button>
      </div>
    </header>
  `,
  styles: [`
    .navbar {
      height: var(--header-height);
      background: var(--bg-surface);
      border-bottom: 1px solid var(--border);
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 0 1.5rem;
      flex-shrink: 0;
      box-shadow: var(--shadow-sm);
    }
    .navbar__toggle {
      background: none;
      border: none;
      font-size: 1.25rem;
      cursor: pointer;
      color: var(--text-secondary);
      padding: 0.375rem;
      border-radius: var(--radius-sm);
      &:hover { background: var(--bg-base); }
    }
    .navbar__right {
      display: flex;
      align-items: center;
      gap: 1rem;
    }
    .navbar__user {
      font-size: 0.875rem;
      color: var(--text-secondary);
    }
  `]
})
export class NavbarComponent {
  @Input() sidebarCollapsed = false;
  @Output() toggleSidebar = new EventEmitter<void>();

  private auth = inject(AuthService);

  get userEmail(): string {
    return this.auth.currentUser()?.email ?? '';
  }

  logout(): void {
    this.auth.logout();
  }
}
