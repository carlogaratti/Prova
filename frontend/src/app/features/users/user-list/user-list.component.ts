import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { SlicePipe } from '@angular/common';
import { UserService } from '../user.service';
import { AuthService } from '../../../core/auth/auth.service';
import { TokenService } from '../../../core/auth/token.service';
import { User } from '../../../core/models';

@Component({
  selector: 'app-user-list',
  standalone: true,
  imports: [RouterLink, SlicePipe],
  templateUrl: './user-list.component.html',
  styleUrls: ['./user-list.component.scss']
})
export class UserListComponent implements OnInit {
  private service      = inject(UserService);
  private auth         = inject(AuthService);
  private tokenService = inject(TokenService);

  platformUsers    = signal<User[]>([]);
  adminTenantUsers = signal<User[]>([]);
  users            = signal<User[]>([]);
  loading          = signal(true);
  error            = signal('');
  totalPages       = signal(0);
  page             = signal(0);

  isSuperAdmin = this.auth.hasRole('SUPER_ADMIN');
  hasTenant    = !!this.tokenService.getTenantCode();

  ngOnInit(): void {
    if (this.isSuperAdmin) {
      this.loadPlatformUsers();
      this.loadAdminTenantUsers();
    }
    if (this.hasTenant) {
      this.loadUsers();
    } else {
      this.loading.set(false);
    }
  }

  loadPlatformUsers(): void {
    this.service.listPlatformUsers().subscribe({
      next: res => this.platformUsers.set(res.content),
      error: () => {}
    });
  }

  loadAdminTenantUsers(): void {
    this.service.listAdminTenantUsers().subscribe({
      next: res => this.adminTenantUsers.set(res.content),
      error: () => {}
    });
  }

  loadUsers(page = 0): void {
    this.loading.set(true);
    this.service.list(page).subscribe({
      next: res => {
        this.users.set(res.content);
        this.totalPages.set(res.totalPages);
        this.page.set(res.number);
        this.loading.set(false);
      },
      error: () => { this.error.set('Failed to load users'); this.loading.set(false); }
    });
  }

  deleteUser(user: User): void {
    if (!confirm(`Delete user "${user.email}"?`)) return;
    this.service.deactivate(user.id).subscribe({
      next: () => this.loadUsers(this.page()),
      error: () => this.error.set('Failed to delete user')
    });
  }

  prevPage(): void { if (this.page() > 0) this.loadUsers(this.page() - 1); }
  nextPage(): void { if (this.page() < this.totalPages() - 1) this.loadUsers(this.page() + 1); }
}
