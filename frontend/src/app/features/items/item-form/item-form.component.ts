import { Component, Input, OnInit, inject, signal, computed } from '@angular/core';
import { FormBuilder, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { ItemService } from '../item.service';
import { ItemStatus } from '../../../core/models';

@Component({
  selector: 'app-item-form',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './item-form.component.html'
})
export class ItemFormComponent implements OnInit {
  @Input() id?: string;

  private fb      = inject(FormBuilder);
  private service = inject(ItemService);
  private router  = inject(Router);

  loading          = signal(false);
  error            = signal('');
  editMode         = false;
  customAttributes = signal<Record<string, string>>({});
  objectKeys       = Object.keys;

  readonly statuses: ItemStatus[] = ['active', 'discontinued', 'blocked', 'pending'];

  form = this.fb.group({
    sku:         ['', [Validators.required, Validators.pattern('^[a-zA-Z0-9_.\\-]+$')]],
    name:        ['', Validators.required],
    description: [''],
    categories:  [''],   // comma-separated input
    status:      ['active' as ItemStatus]
  });

  ngOnInit(): void {
    if (this.id) {
      this.editMode = true;
      this.form.get('sku')!.disable();
      this.loading.set(true);
      this.service.getById(this.id).subscribe({
        next: item => {
          this.form.patchValue({
            sku:         item.sku,
            name:        item.name,
            description: item.description ?? '',
            categories:  (item.categories ?? []).join(', '),
            status:      item.status
          });
          if (item.customAttributes) this.customAttributes.set(item.customAttributes);
          this.loading.set(false);
        },
        error: () => { this.error.set('Failed to load item'); this.loading.set(false); }
      });
    }
  }

  onSubmit(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.loading.set(true);
    this.error.set('');

    const v = this.form.getRawValue();
    const categories = (v.categories ?? '')
      .split(',')
      .map((c: string) => c.trim())
      .filter((c: string) => c.length > 0);

    const req = {
      sku:              v.sku!,
      name:             v.name!,
      description:      v.description || undefined,
      categories:       categories.length > 0 ? categories : undefined,
      status:           v.status as ItemStatus,
      customAttributes: this.customAttributes()
    };

    const op = this.editMode
      ? this.service.update(this.id!, req)
      : this.service.create(req);

    op.subscribe({
      next: item => this.router.navigate(['/items', item.id]),
      error: err => {
        this.error.set(err?.error?.detail ?? (this.editMode ? 'Failed to update item' : 'Failed to create item'));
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
