import { Component, Input, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { CustomerService } from '../customer.service';

@Component({
  selector: 'app-customer-form',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './customer-form.component.html'
})
export class CustomerFormComponent implements OnInit {
  @Input() id?: string;

  private fb      = inject(FormBuilder);
  private service = inject(CustomerService);
  private router  = inject(Router);

  loading          = signal(false);
  error            = signal('');
  editMode         = false;
  contactsError    = signal('');
  customAttributes = signal<Record<string, string>>({});
  customerTypes    = signal<string[]>([]);
  objectKeys       = Object.keys;

  form = this.fb.group({
    code:         ['', [Validators.required, Validators.pattern('^[a-zA-Z0-9_.\\-]+$')]],
    name:         ['', Validators.required],
    address:      [''],
    contacts:     [''],
    customerType: ['b2b']
  });

  ngOnInit(): void {
    this.service.getCustomerTypes().subscribe({
      next: types => this.customerTypes.set(types.length ? types : ['b2b']),
      error: () => this.customerTypes.set(['b2b'])
    });

    if (this.id) {
      this.editMode = true;
      this.form.get('code')!.disable();
      this.loading.set(true);
      this.service.getById(this.id).subscribe({
        next: c => {
          this.form.patchValue({
            code:         c.code,
            name:         c.name,
            address:      c.address ?? '',
            contacts:     c.contacts ? JSON.stringify(c.contacts, null, 2) : '',
            customerType: c.customerType
          });
          // Load attribute keys, then merge with existing values
          this.service.getAttributeKeys().subscribe({
            next: keys => this.initAttributes(keys, c.customAttributes ?? {}),
            error: () => { if (c.customAttributes) this.customAttributes.set(c.customAttributes); }
          });
          this.loading.set(false);
        },
        error: () => { this.error.set('Failed to load customer'); this.loading.set(false); }
      });
    } else {
      // New customer: load attribute keys to show empty inputs
      this.service.getAttributeKeys().subscribe({
        next: keys => this.initAttributes(keys, {}),
        error: () => {}
      });
    }
  }

  private initAttributes(keys: string[], existing: Record<string, string>): void {
    const attrs: Record<string, string> = {};
    keys.forEach(k => attrs[k] = existing[k] ?? '');
    // Keep any extra keys already on the customer that aren't in the tenant keys list
    Object.keys(existing).forEach(k => { if (!(k in attrs)) attrs[k] = existing[k]; });
    this.customAttributes.set(attrs);
  }

  onSubmit(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }

    const contactsRaw = this.form.getRawValue().contacts?.trim();
    let contacts: unknown = undefined;
    if (contactsRaw) {
      try {
        contacts = JSON.parse(contactsRaw);
        this.contactsError.set('');
      } catch {
        this.contactsError.set('Contacts must be valid JSON');
        return;
      }
    }

    this.loading.set(true);
    this.error.set('');

    const v = this.form.getRawValue();
    // Only send non-empty custom attributes
    const customAttributes: Record<string, string> = {};
    Object.entries(this.customAttributes()).forEach(([k, val]) => {
      if (val.trim()) customAttributes[k] = val.trim();
    });

    const req = {
      code:             v.code!,
      name:             v.name!,
      address:          v.address || undefined,
      contacts,
      customerType:     v.customerType ?? 'b2b',
      customAttributes: Object.keys(customAttributes).length ? customAttributes : undefined
    };

    const op = this.editMode
      ? this.service.update(this.id!, req)
      : this.service.create(req);

    op.subscribe({
      next: c => this.router.navigate(['/customers', c.id]),
      error: err => {
        this.error.set(err?.error?.detail ?? (this.editMode ? 'Failed to update customer' : 'Failed to create customer'));
        this.loading.set(false);
      }
    });
  }

  isInvalid(f: string): boolean {
    const c = this.form.get(f);
    return !!(c?.invalid && c?.touched);
  }

  updateCustomAttribute(key: string, value: string): void {
    this.customAttributes.update(attrs => ({ ...attrs, [key]: value }));
  }
}
