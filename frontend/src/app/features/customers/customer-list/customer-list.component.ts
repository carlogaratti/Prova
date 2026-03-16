import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { SlicePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CustomerService } from '../customer.service';
import { Customer, CustomerImportResult } from '../../../core/models';

@Component({
  selector: 'app-customer-list',
  standalone: true,
  imports: [RouterLink, SlicePipe, FormsModule],
  templateUrl: './customer-list.component.html'
})
export class CustomerListComponent implements OnInit {
  private customerService = inject(CustomerService);
  objectKeys = Object.keys;

  customers     = signal<Customer[]>([]);
  loading       = signal(true);
  error         = signal('');
  totalPages    = signal(0);
  page          = signal(0);

  importing     = signal(false);
  importResults = signal<CustomerImportResult[] | null>(null);
  importError   = signal('');
  showLog       = signal<string | null>(null);

  // Search
  searchCode      = signal('');
  searchType      = signal('');
  searchAddress   = signal('');
  searchAttrKey   = signal('');
  searchAttrValue = signal('');
  attributeKeys   = signal<string[]>([]);
  customerTypes   = signal<string[]>([]);
  private searchTimer: any;

  ngOnInit(): void {
    this.loadCustomers();
    this.customerService.getAttributeKeys().subscribe({
      next: keys => this.attributeKeys.set(keys),
      error: () => {}
    });
    this.customerService.getCustomerTypes().subscribe({
      next: types => this.customerTypes.set(types),
      error: () => {}
    });
  }

  loadCustomers(page = 0): void {
    this.loading.set(true);
    const hasFilter = this.searchCode().trim() || this.searchType() || this.searchAddress().trim() || this.searchAttrKey().trim();
    const obs = hasFilter
      ? this.customerService.search({
          code:     this.searchCode(),
          type:     this.searchType(),
          address:  this.searchAddress(),
          attrKey:  this.searchAttrKey(),
          attrValue: this.searchAttrValue()
        }, page)
      : this.customerService.list(page);

    obs.subscribe({
      next: res => {
        this.customers.set(res.content);
        this.totalPages.set(res.totalPages);
        this.page.set(res.number);
        this.loading.set(false);
      },
      error: () => { this.error.set('Failed to load customers'); this.loading.set(false); }
    });
  }

  onCodeInput(): void {
    clearTimeout(this.searchTimer);
    this.searchTimer = setTimeout(() => this.loadCustomers(0), 300);
  }

  onFilterChange(): void { this.loadCustomers(0); }

  clearSearch(): void {
    this.searchCode.set('');
    this.searchType.set('');
    this.searchAddress.set('');
    this.searchAttrKey.set('');
    this.searchAttrValue.set('');
    this.loadCustomers(0);
  }

  deleteCustomer(customer: Customer): void {
    if (!confirm(`Delete customer "${customer.name}" (${customer.code})?`)) return;
    this.customerService.delete(customer.id).subscribe({
      next: () => this.loadCustomers(this.page()),
      error: () => this.error.set('Failed to delete customer')
    });
  }

  startImport(): void {
    this.importing.set(true);
    this.importResults.set(null);
    this.importError.set('');
    this.showLog.set(null);
    this.customerService.importCustomers().subscribe({
      next: results => {
        this.importResults.set(results);
        this.importing.set(false);
        this.loadCustomers(0);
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

  prevPage(): void { if (this.page() > 0) this.loadCustomers(this.page() - 1); }
  nextPage(): void { if (this.page() < this.totalPages() - 1) this.loadCustomers(this.page() + 1); }
}
