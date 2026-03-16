import { Component, Input, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { SiteService } from '../site.service';

@Component({
  selector: 'app-site-form',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './site-form.component.html'
})
export class SiteFormComponent implements OnInit {
  @Input() id?: string;

  private fb      = inject(FormBuilder);
  private service = inject(SiteService);
  private router  = inject(Router);

  loading  = signal(false);
  error    = signal('');
  editMode = false;

  form = this.fb.group({
    code:         ['', [Validators.required, Validators.pattern('^[a-zA-Z0-9_-]+$')]],
    name:         ['', Validators.required],
    addressLine1: [''],
    addressLine2: [''],
    city:         [''],
    postalCode:   [''],
    countryCode:  ['', Validators.maxLength(2)]
  });

  ngOnInit(): void {
    if (this.id) {
      this.editMode = true;
      this.form.get('code')!.disable();
      this.loading.set(true);
      this.service.getById(this.id).subscribe({
        next: site => {
          this.form.patchValue({
            code:         site.code,
            name:         site.name,
            addressLine1: site.addressLine1 ?? '',
            addressLine2: site.addressLine2 ?? '',
            city:         site.city ?? '',
            postalCode:   site.postalCode ?? '',
            countryCode:  site.countryCode ?? ''
          });
          this.loading.set(false);
        },
        error: () => { this.error.set('Failed to load site'); this.loading.set(false); }
      });
    }
  }

  onSubmit(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.loading.set(true);
    this.error.set('');

    const v = this.form.getRawValue();
    const req = {
      code:         v.code!,
      name:         v.name!,
      addressLine1: v.addressLine1 || undefined,
      addressLine2: v.addressLine2 || undefined,
      city:         v.city || undefined,
      postalCode:   v.postalCode || undefined,
      countryCode:  v.countryCode || undefined
    };

    const op = this.editMode
      ? this.service.update(this.id!, req)
      : this.service.create(req);

    op.subscribe({
      next: site => this.router.navigate(['/sites', site.id]),
      error: err => {
        this.error.set(err?.error?.detail ?? (this.editMode ? 'Failed to update site' : 'Failed to create site'));
        this.loading.set(false);
      }
    });
  }

  isInvalid(f: string): boolean {
    const c = this.form.get(f);
    return !!(c?.invalid && c?.touched);
  }
}
