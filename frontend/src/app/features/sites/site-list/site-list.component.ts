import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { SlicePipe } from '@angular/common';
import { SiteService } from '../site.service';
import { AuthService } from '../../../core/auth/auth.service';
import { Site } from '../../../core/models';

@Component({
  selector: 'app-site-list',
  standalone: true,
  imports: [RouterLink, SlicePipe],
  templateUrl: './site-list.component.html',
  styleUrls: ['./site-list.component.scss']
})
export class SiteListComponent implements OnInit {
  private siteService = inject(SiteService);
  private auth        = inject(AuthService);

  sites      = signal<Site[]>([]);
  loading    = signal(true);
  error      = signal('');
  totalPages = signal(0);
  page       = signal(0);

  canManage = this.auth.hasRole('ADMIN_TENANT');

  ngOnInit(): void { this.loadSites(); }

  loadSites(page = 0): void {
    this.loading.set(true);
    this.siteService.list(page).subscribe({
      next: (res) => {
        this.sites.set(res.content);
        this.totalPages.set(res.totalPages);
        this.page.set(res.number);
        this.loading.set(false);
      },
      error: () => { this.error.set('Failed to load sites'); this.loading.set(false); }
    });
  }

  deleteSite(site: Site): void {
    if (!confirm(`Delete site "${site.name}"?`)) return;
    this.siteService.deactivate(site.id).subscribe({
      next: () => this.loadSites(this.page()),
      error: () => this.error.set('Failed to delete site')
    });
  }

  prevPage(): void { if (this.page() > 0) this.loadSites(this.page() - 1); }
  nextPage(): void { if (this.page() < this.totalPages() - 1) this.loadSites(this.page() + 1); }
}
