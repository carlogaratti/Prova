import { Component, inject, signal } from '@angular/core';
import { FormBuilder, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { TenantService } from '../tenant.service';

@Component({
  selector: 'app-tenant-form',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  template: `
    <div class="page-header">
      <div><h1>New Tenant</h1><p>Create a new tenant</p></div>
    </div>
    <div class="card" style="max-width:540px">
      @if (error()) { <div class="alert alert-error">{{ error() }}</div> }
      <form [formGroup]="form" (ngSubmit)="onSubmit()" novalidate>
        <div class="form-group">
          <label>Code <span style="color:var(--danger)">*</span></label>
          <input formControlName="code" placeholder="ACME" [class.error]="isInvalid('code')">
          @if (isInvalid('code')) { <span class="error-msg">Alphanumeric code required (min 2)</span> }
        </div>
        <div class="form-group">
          <label>Name <span style="color:var(--danger)">*</span></label>
          <input formControlName="name" placeholder="Acme Corporation" [class.error]="isInvalid('name')">
          @if (isInvalid('name')) { <span class="error-msg">Name is required</span> }
        </div>
        <div class="form-group">
          <label>Legal Name</label>
          <input formControlName="legalName" placeholder="Acme Corp S.p.A.">
        </div>
        <div style="display:grid;grid-template-columns:1fr 1fr;gap:1rem">
          <div class="form-group">
            <label>Country Code</label>
            <input formControlName="countryCode" placeholder="IT" maxlength="2">
          </div>
          <div class="form-group">
            <label>Locale</label>
            <input formControlName="locale" placeholder="en">
          </div>
        </div>
        <div style="display:flex;gap:.75rem;margin-top:1rem">
          <button type="submit" class="btn btn-primary" [disabled]="loading()">
            @if (loading()) { <span class="spinner"></span> } Create Tenant
          </button>
          <a routerLink="/tenants" class="btn btn-secondary">Cancel</a>
        </div>
      </form>
    </div>
  `
})
export class TenantFormComponent {
  private fb      = inject(FormBuilder);
  private service = inject(TenantService);
  private router  = inject(Router);

  loading = signal(false);
  error   = signal('');

  form = this.fb.group({
    code:        ['', [Validators.required, Validators.minLength(2),
                       Validators.pattern('^[a-zA-Z0-9_-]+$')]],
    name:        ['', [Validators.required, Validators.minLength(2)]],
    legalName:   [''],
    countryCode: ['', [Validators.maxLength(2)]],
    locale:      ['en']
  });

  onSubmit(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.loading.set(true);
    const v = this.form.value;
    this.service.create({
      code:        v.code!,
      name:        v.name!,
      legalName:   v.legalName || undefined,
      countryCode: v.countryCode || undefined,
      locale:      v.locale || 'en'
    }).subscribe({
      next: () => this.router.navigate(['/tenants']),
      error: err => {
        this.error.set(err?.error?.detail ?? 'Failed to create tenant');
        this.loading.set(false);
      }
    });
  }

  isInvalid(f: string): boolean {
    const c = this.form.get(f);
    return !!(c?.invalid && c?.touched);
  }
}
