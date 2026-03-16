import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { RouterLink } from '@angular/router';
import { SlicePipe } from '@angular/common';
import { ItemService } from '../item.service';
import { Item, ItemImportResult } from '../../../core/models';

@Component({
  selector: 'app-item-list',
  standalone: true,
  imports: [RouterLink, SlicePipe],
  templateUrl: './item-list.component.html'
})
export class ItemListComponent implements OnInit {
  private itemService = inject(ItemService);
  objectKeys = Object.keys;

  items      = signal<Item[]>([]);
  loading    = signal(true);
  error      = signal('');
  totalPages = signal(0);
  page       = signal(0);

  importing      = signal(false);
  importResults  = signal<ItemImportResult[] | null>(null);
  importError    = signal('');
  showLog        = signal<string | null>(null);   // fileName of the log being displayed
  hasSkipped     = computed(() => (this.importResults() ?? []).some(r => r.skipped > 0));

  ngOnInit(): void { this.loadItems(); }

  loadItems(page = 0): void {
    this.loading.set(true);
    this.itemService.list(page).subscribe({
      next: res => {
        this.items.set(res.content);
        this.totalPages.set(res.totalPages);
        this.page.set(res.number);
        this.loading.set(false);
      },
      error: () => { this.error.set('Failed to load items'); this.loading.set(false); }
    });
  }

  deleteItem(item: Item): void {
    if (!confirm(`Delete item "${item.name}" (${item.sku})?`)) return;
    this.itemService.delete(item.id).subscribe({
      next: () => this.loadItems(this.page()),
      error: () => this.error.set('Failed to delete item')
    });
  }

  startImport(): void {
    this.importing.set(true);
    this.importResults.set(null);
    this.importError.set('');
    this.showLog.set(null);

    this.itemService.importItems().subscribe({
      next: results => {
        this.importResults.set(results);
        this.importing.set(false);
        this.loadItems(0);   // refresh list after import
      },
      error: err => {
        this.importError.set(err?.error?.detail ?? err?.error?.message ?? 'Import failed');
        this.importing.set(false);
      }
    });
  }

  toggleLog(fileName: string): void {
    this.showLog.set(this.showLog() === fileName ? null : fileName);
  }

  closeImportPanel(): void {
    this.importResults.set(null);
    this.importError.set('');
    this.showLog.set(null);
  }

  prevPage(): void { if (this.page() > 0) this.loadItems(this.page() - 1); }
  nextPage(): void { if (this.page() < this.totalPages() - 1) this.loadItems(this.page() + 1); }
}
