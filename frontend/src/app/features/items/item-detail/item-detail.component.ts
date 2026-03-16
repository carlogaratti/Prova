import { Component, Input, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { SlicePipe } from '@angular/common';
import { ItemService } from '../item.service';
import { Item } from '../../../core/models';

@Component({
  selector: 'app-item-detail',
  standalone: true,
  imports: [RouterLink, SlicePipe],
  template: `
    <div class="page-header">
      <div>
        <h1>{{ item()?.name ?? 'Item Details' }}</h1>
        <p><code>{{ item()?.sku }}</code></p>
      </div>
      <div style="display:flex;gap:0.5rem">
        <a [routerLink]="['/items', id, 'edit']" class="btn btn-primary">Edit</a>
        <a routerLink="/items" class="btn btn-secondary">← Back</a>
      </div>
    </div>

    @if (loading()) {
      <div style="display:flex;align-items:center;gap:1rem;color:var(--text-secondary)">
        <div class="spinner"></div> Loading...
      </div>
    } @else {
      @if (item(); as i) {
        <div class="card" style="max-width:600px">
          <dl class="detail-list">
            <dt>ID</dt>          <dd><code>{{ i.id }}</code></dd>
            <dt>SKU</dt>         <dd><code>{{ i.sku }}</code></dd>
            <dt>Name</dt>        <dd>{{ i.name }}</dd>
            <dt>Description</dt> <dd>{{ i.description ?? '—' }}</dd>
            <dt>Categories</dt>
            <dd>
              @if ((i.categories ?? []).length > 0) {
                @for (cat of i.categories!; track cat) {
                  <span class="category-badge">{{ cat }}</span>
                }
              } @else { — }
            </dd>
            <dt>Status</dt>      <dd><span class="status-badge status-{{ i.status }}">{{ i.status }}</span></dd>
            <dt>Created</dt>     <dd>{{ i.createdAt | slice:0:10 }}</dd>
            <dt>Updated</dt>     <dd>{{ i.updatedAt | slice:0:10 }}</dd>
            @if (i.customAttributes && objectKeys(i.customAttributes).length > 0) {
              @for (key of objectKeys(i.customAttributes); track key) {
                <dt>{{ key }}</dt>
                <dd>{{ i.customAttributes[key] }}</dd>
              }
            }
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
  `]
})
export class ItemDetailComponent implements OnInit {
  @Input() id!: string;

  private itemService = inject(ItemService);
  item    = signal<Item | null>(null);
  loading = signal(true);
  objectKeys = Object.keys;

  ngOnInit(): void {
    this.itemService.getById(this.id).subscribe({
      next: i => { this.item.set(i); this.loading.set(false); },
      error: () => this.loading.set(false)
    });
  }
}
