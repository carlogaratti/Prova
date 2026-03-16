import { Component, Input, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { SlicePipe, JsonPipe } from '@angular/common';
import { CustomerService } from '../customer.service';
import { Customer } from '../../../core/models';

@Component({
  selector: 'app-customer-detail',
  standalone: true,
  imports: [RouterLink, SlicePipe, JsonPipe],
  template: `
    <div class="page-header">
      <div>
        <h1>{{ customer()?.name ?? 'Customer Details' }}</h1>
        <p><code>{{ customer()?.code }}</code></p>
      </div>
      <div style="display:flex;gap:0.5rem">
        <a [routerLink]="['/customers', id, 'edit']" class="btn btn-primary">Edit</a>
        <a routerLink="/customers" class="btn btn-secondary">← Back</a>
      </div>
    </div>

    @if (loading()) {
      <div style="display:flex;align-items:center;gap:1rem;color:var(--text-secondary)">
        <div class="spinner"></div> Loading...
      </div>
    } @else {
      @if (customer(); as c) {
        <div class="card" style="max-width:640px">
          <dl class="detail-list">
            <dt>ID</dt>           <dd><code>{{ c.id }}</code></dd>
            <dt>Code</dt>         <dd><code>{{ c.code }}</code></dd>
            <dt>Name</dt>         <dd>{{ c.name }}</dd>
            <dt>Type</dt>         <dd><span class="customer-type-badge type-{{ c.customerType }}">{{ c.customerType }}</span></dd>
            <dt>Address</dt>      <dd style="white-space:pre-line">{{ c.address ?? '—' }}</dd>
            <dt>Contacts</dt>
            <dd>
              @if (c.contacts) {
                <pre class="json-preview">{{ c.contacts | json }}</pre>
              } @else { — }
            </dd>
            <dt>Created</dt>      <dd>{{ c.createdAt | slice:0:10 }}</dd>
            <dt>Updated</dt>      <dd>{{ c.updatedAt | slice:0:10 }}</dd>
            @if (c.customAttributes && objectKeys(c.customAttributes).length > 0) {
              @for (key of objectKeys(c.customAttributes); track key) {
                <dt>{{ key }}</dt>
                <dd>{{ c.customAttributes[key] }}</dd>
              }
            }
          </dl>
        </div>
      }
    }
  `,
  styles: [`
    .detail-list {
      display: grid; grid-template-columns: 130px 1fr; gap: 0.75rem 1rem; margin: 0;
    }
    dt { font-weight: 600; color: var(--text-secondary); font-size: 0.8rem; text-transform: uppercase; }
    dd { margin: 0; }
    code { background: var(--bg-base); padding: .15rem .4rem; border-radius: 4px; font-size: .8rem; word-break: break-all; }
    .json-preview {
      background: var(--bg-base); padding: .5rem .75rem; border-radius: 4px;
      font-size: .78rem; margin: 0; white-space: pre-wrap; word-break: break-all;
    }
  `]
})
export class CustomerDetailComponent implements OnInit {
  @Input() id!: string;

  private customerService = inject(CustomerService);
  customer   = signal<Customer | null>(null);
  loading    = signal(true);
  objectKeys = Object.keys;

  ngOnInit(): void {
    this.customerService.getById(this.id).subscribe({
      next: c => { this.customer.set(c); this.loading.set(false); },
      error: () => this.loading.set(false)
    });
  }
}
