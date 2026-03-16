import { Component, OnInit, inject, signal, Input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { SlicePipe } from '@angular/common';
import { SiteService } from '../site.service';
import { AuthService } from '../../../core/auth/auth.service';
import { Site } from '../../../core/models';

@Component({
  selector: 'app-site-detail',
  standalone: true,
  imports: [RouterLink, SlicePipe],
  template: `
    <div class="page-header">
      <div>
        <h1>{{ site()?.name ?? 'Site Details' }}</h1>
        <p>{{ site()?.code }}</p>
      </div>
      <div style="display:flex;gap:0.5rem">
        <a [routerLink]="['/sites', id, 'locations']" class="btn btn-secondary">&#9647; Locations</a>
        @if (canManage) {
          <a [routerLink]="['/sites', id, 'edit']" class="btn btn-primary">Edit</a>
        }
        <a routerLink="/sites" class="btn btn-secondary">← Back</a>
      </div>
    </div>

    @if (loading()) {
      <div style="display:flex;align-items:center;gap:1rem;color:var(--text-secondary)">
        <div class="spinner"></div> Loading...
      </div>
    } @else {
      @if (site(); as s) {
        <div class="card" style="max-width:600px">
          <dl class="detail-list">
            <dt>ID</dt>           <dd><code>{{ s.id }}</code></dd>
            <dt>Tenant</dt>       <dd><span class="tenant-badge">{{ s.tenantCode }}</span> {{ s.tenantName }}</dd>
            <dt>Code</dt>         <dd><code>{{ s.code }}</code></dd>
            <dt>Name</dt>         <dd>{{ s.name }}</dd>
            <dt>Address Line 1</dt><dd>{{ s.addressLine1 ?? '—' }}</dd>
            <dt>Address Line 2</dt><dd>{{ s.addressLine2 ?? '—' }}</dd>
            <dt>City</dt>         <dd>{{ s.city ?? '—' }}</dd>
            <dt>Postal Code</dt>  <dd>{{ s.postalCode ?? '—' }}</dd>
            <dt>Country</dt>      <dd>{{ s.countryCode ?? '—' }}</dd>
            <dt>Created</dt>      <dd>{{ s.createdAt | slice:0:10 }}</dd>
            <dt>Updated</dt>      <dd>{{ s.updatedAt | slice:0:10 }}</dd>
          </dl>
        </div>
      }
    }
  `,
  styles: [`
    .detail-list {
      display: grid; grid-template-columns: 140px 1fr; gap: 0.75rem 1rem; margin: 0;
    }
    dt { font-weight: 600; color: var(--text-secondary); font-size: 0.8rem; text-transform: uppercase; }
    dd { margin: 0; }
    code { background: var(--bg-base); padding: .15rem .4rem; border-radius: 4px; font-size: .8rem; word-break: break-all; }
    .tenant-badge { display: inline-block; background: var(--primary); color: #fff; font-size: 0.7rem; font-weight: 600; padding: .1rem .45rem; border-radius: 4px; margin-right: .4rem; letter-spacing: .03em; }
  `]
})
export class SiteDetailComponent implements OnInit {
  @Input() id!: string;

  private siteService = inject(SiteService);
  private auth        = inject(AuthService);
  canManage = this.auth.hasRole('ADMIN_TENANT');
  site    = signal<Site | null>(null);
  loading = signal(true);

  ngOnInit(): void {
    this.siteService.getById(this.id).subscribe({
      next: s => { this.site.set(s); this.loading.set(false); },
      error: () => this.loading.set(false)
    });
  }
}
