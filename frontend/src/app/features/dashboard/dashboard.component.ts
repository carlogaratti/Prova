import { Component, OnInit, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { RouterLink } from '@angular/router';
import { SlicePipe } from '@angular/common';
import { AuthService } from '../../core/auth/auth.service';
import { environment } from '../../../environments/environment';
import { Page, Site, User } from '../../core/models';

interface DashboardStats {
  totalSites: number;
  totalUsers: number;
  tenantCode: string;
  roles: string[];
}

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [RouterLink, SlicePipe],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.scss']
})
export class DashboardComponent implements OnInit {
  private http = inject(HttpClient);
  private auth = inject(AuthService);

  stats   = signal<DashboardStats | null>(null);
  loading = signal(true);

  ngOnInit(): void {
    const user = this.auth.currentUser();
    Promise.all([
      this.http.get<Page<Site>>(`${environment.apiUrl}/sites?size=1`).toPromise(),
      this.http.get<Page<User>>(`${environment.apiUrl}/users?size=1`).toPromise().catch(() => null)
    ]).then(([sitesPage, usersPage]) => {
      this.stats.set({
        totalSites: sitesPage?.totalElements ?? 0,
        totalUsers: usersPage?.totalElements ?? 0,
        tenantCode: user?.tenantCode ?? '',
        roles:      user?.roles ?? []
      });
    }).finally(() => this.loading.set(false));
  }
}
