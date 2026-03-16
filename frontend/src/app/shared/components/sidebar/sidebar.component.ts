import { Component, Input, Output, EventEmitter, computed, inject } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../../core/auth/auth.service';

interface NavItem {
  label: string;
  icon: string;
  route: string;
  roles?: string[];
}

@Component({
  selector: 'app-sidebar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive],
  template: `
    <aside class="sidebar" [class.sidebar--collapsed]="collapsed">
      <!-- Logo -->
      <div class="sidebar__brand">
        <div class="brand-icon">T</div>
        @if (!collapsed) {
          <span class="brand-name">TetrIAx</span>
        }
      </div>

      <!-- Tenant badge -->
      @if (!collapsed) {
        <div class="sidebar__tenant">
          <span class="tenant-label">Tenant</span>
          <span class="tenant-slug">{{ tenantCode }}</span>
        </div>
      }

      <!-- Navigation -->
      <nav class="sidebar__nav">
        @for (item of visibleItems(); track item.route) {
          <a [routerLink]="item.route"
             routerLinkActive="active"
             [routerLinkActiveOptions]="{ exact: item.route === '/' }"
             class="nav-item"
             [title]="collapsed ? item.label : ''">
            <span class="nav-icon">{{ item.icon }}</span>
            @if (!collapsed) {
              <span class="nav-label">{{ item.label }}</span>
            }
          </a>
        }
      </nav>

      <!-- Collapse toggle -->
      <button class="sidebar__collapse-btn" (click)="toggle.emit()">
        {{ collapsed ? '→' : '←' }}
      </button>
    </aside>
  `,
  styles: [`
    .sidebar {
      width: var(--sidebar-width);
      background: var(--bg-sidebar);
      color: var(--text-inverse);
      display: flex;
      flex-direction: column;
      transition: width 0.2s ease;
      position: relative;
      flex-shrink: 0;
    }
    .sidebar--collapsed { width: 64px; }
    .sidebar__brand {
      display: flex; align-items: center; gap: 0.75rem;
      padding: 1.25rem 1rem; border-bottom: 1px solid rgba(255,255,255,.1);
    }
    .brand-icon {
      width: 32px; height: 32px; background: var(--primary); border-radius: var(--radius-md);
      display: flex; align-items: center; justify-content: center;
      font-weight: 700; font-size: 1rem; flex-shrink: 0; color: white;
    }
    .brand-name { font-weight: 700; font-size: 1.1rem; white-space: nowrap; }
    .sidebar__tenant {
      padding: 0.75rem 1rem; border-bottom: 1px solid rgba(255,255,255,.1);
      display: flex; flex-direction: column; gap: 2px;
    }
    .tenant-label { font-size: 0.7rem; color: rgba(255,255,255,.5); text-transform: uppercase; }
    .tenant-slug  { font-size: 0.8rem; font-weight: 600; color: rgba(255,255,255,.9); }
    .sidebar__nav {
      flex: 1; padding: 0.75rem 0.5rem; display: flex; flex-direction: column;
      gap: 2px; overflow-y: auto;
    }
    .nav-item {
      display: flex; align-items: center; gap: 0.75rem;
      padding: 0.65rem 0.75rem; border-radius: var(--radius-md);
      color: rgba(255,255,255,.7); text-decoration: none;
      transition: all var(--transition); white-space: nowrap;
    }
    .nav-item:hover { background: var(--bg-sidebar-hover); color: white; }
    .nav-item.active { background: var(--primary); color: white; }
    .nav-icon { font-size: 1.1rem; width: 1.25rem; text-align: center; flex-shrink: 0; }
    .nav-label { font-size: 0.875rem; font-weight: 500; }
    .sidebar__collapse-btn {
      margin: 1rem 0.5rem; padding: 0.5rem;
      background: rgba(255,255,255,.08); border: none; border-radius: var(--radius-md);
      color: rgba(255,255,255,.7); cursor: pointer; font-size: 0.9rem;
      transition: all var(--transition); align-self: stretch;
    }
    .sidebar__collapse-btn:hover { background: rgba(255,255,255,.15); color: white; }
  `]
})
export class SidebarComponent {
  @Input() collapsed = false;
  @Output() toggle = new EventEmitter<void>();

  private auth = inject(AuthService);

  get tenantCode(): string {
    return this.auth.currentUser()?.tenantCode ?? '—';
  }

  private readonly navItems: NavItem[] = [
    { label: 'Dashboard', icon: '⬡', route: '/dashboard',   roles: ['ADMIN_TENANT'] },
    { label: 'Sites',     icon: '◈', route: '/sites',       roles: ['ADMIN_TENANT'] },
    { label: 'Customers', icon: '◑', route: '/customers',   roles: ['ADMIN_TENANT'] },
    { label: 'Items',     icon: '◻', route: '/items',       roles: ['ADMIN_TENANT'] },
    { label: 'Users',     icon: '◉', route: '/users',     roles: ['ADMIN_TENANT', 'SUPER_ADMIN'] },
    { label: 'Tenants',   icon: '◆', route: '/tenants',   roles: ['SUPER_ADMIN'] }
  ];

  visibleItems = computed(() => {
    return this.navItems.filter(item =>
      !item.roles || item.roles.some(r => this.auth.hasRole(r))
    );
  });
}
