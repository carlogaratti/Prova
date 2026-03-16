import { Component, OnInit, Input, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { SlicePipe } from '@angular/common';
import { LocationService } from '../location.service';
import { Location } from '../../../core/models';
import { AuthService } from '../../../core/auth/auth.service';

@Component({
  selector: 'app-location-list',
  standalone: true,
  imports: [RouterLink, SlicePipe],
  templateUrl: './location-list.component.html'
})
export class LocationListComponent implements OnInit {
  @Input() siteId!: string;

  private locationService = inject(LocationService);
  private auth            = inject(AuthService);

  locations  = signal<Location[]>([]);
  loading    = signal(true);
  error      = signal('');
  totalPages = signal(0);
  page       = signal(0);
  canManage  = this.auth.hasRole('ADMIN_TENANT');

  ngOnInit(): void { this.load(); }

  load(page = 0): void {
    this.loading.set(true);
    this.locationService.list(this.siteId, page).subscribe({
      next: res => {
        this.locations.set(res.content);
        this.totalPages.set(res.totalPages);
        this.page.set(res.number);
        this.loading.set(false);
      },
      error: () => { this.error.set('Failed to load locations'); this.loading.set(false); }
    });
  }

  delete(loc: Location): void {
    if (!confirm(`Delete location ${loc.side}-${loc.lane}-${loc.col}?`)) return;
    this.locationService.delete(this.siteId, loc.id).subscribe({
      next: () => this.load(this.page()),
      error: () => this.error.set('Failed to delete location')
    });
  }

  prevPage(): void { if (this.page() > 0) this.load(this.page() - 1); }
  nextPage(): void { if (this.page() < this.totalPages() - 1) this.load(this.page() + 1); }
}
