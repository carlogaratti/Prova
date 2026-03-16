import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { SlicePipe } from '@angular/common';
import { TenantService } from '../tenant.service';
import { Tenant } from '../../../core/models';

@Component({
  selector: 'app-tenant-list',
  standalone: true,
  imports: [RouterLink, SlicePipe],
  templateUrl: './tenant-list.component.html',
  styleUrls: ['./tenant-list.component.scss']
})
export class TenantListComponent implements OnInit {
  private service = inject(TenantService);

  tenants    = signal<Tenant[]>([]);
  loading    = signal(true);
  error      = signal('');
  totalPages = signal(0);
  page       = signal(0);

  ngOnInit(): void { this.loadTenants(); }

  loadTenants(page = 0): void {
    this.loading.set(true);
    this.service.list(page).subscribe({
      next: res => {
        this.tenants.set(res.content);
        this.totalPages.set(res.totalPages);
        this.page.set(res.number);
        this.loading.set(false);
      },
      error: () => { this.error.set('Failed to load tenants'); this.loading.set(false); }
    });
  }

  deleteTenant(tenant: Tenant): void {
    if (!confirm(`Delete tenant "${tenant.name}"?`)) return;
    this.service.deactivate(tenant.id).subscribe({
      next: () => this.loadTenants(this.page()),
      error: () => this.error.set('Failed to delete tenant')
    });
  }

  prevPage(): void { if (this.page() > 0) this.loadTenants(this.page() - 1); }
  nextPage(): void { if (this.page() < this.totalPages() - 1) this.loadTenants(this.page() + 1); }
}
