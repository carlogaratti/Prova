import { Component, OnInit, Input, inject, signal } from '@angular/core';
import { FormBuilder, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { LocationService } from '../location.service';

function ean13CheckDigit(code: string): string {
  if (code.length !== 12) return '';
  let tot = 0;
  for (let i = 0; i < 12; i++) {
    tot += parseInt(code[i], 10) * (i % 2 === 0 ? 1 : 3);
  }
  return tot % 10 === 0 ? '0' : String(10 - (tot % 10));
}

@Component({
  selector: 'app-location-form',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './location-form.component.html'
})
export class LocationFormComponent implements OnInit {
  @Input() siteId!: string;
  @Input() id?: string;

  private fb              = inject(FormBuilder);
  private router          = inject(Router);
  private locationService = inject(LocationService);

  sides        = signal<string[]>([]);
  loading      = signal(false);
  error        = signal('');
  newSide      = signal('');
  barcodeInput = signal('');
  isEdit       = false;

  form = this.fb.group({
    side:       ['', Validators.required],
    lane:       [1, [Validators.required, Validators.min(1)]],
    col:        [1, [Validators.required, Validators.min(1)]],
    checkDigit: ['']
  });

  ngOnInit(): void {
    this.isEdit = !!this.id;
    this.loadSides();
    if (this.isEdit) {
      this.locationService.getById(this.siteId, this.id!).subscribe({
        next: loc => {
          this.form.patchValue({ side: loc.side, lane: loc.lane, col: loc.col, checkDigit: loc.checkDigit ?? '' });
        },
        error: () => this.error.set('Failed to load location')
      });
    }
  }

  loadSides(): void {
    this.locationService.listSides(this.siteId).subscribe({
      next: s => this.sides.set(s),
      error: () => {}
    });
  }

  addSide(): void {
    const v = this.newSide().trim();
    if (!v) return;
    this.locationService.addSide(this.siteId, v).subscribe({
      next: added => {
        this.sides.update(s => [...s, added].sort());
        this.form.patchValue({ side: added });
        this.newSide.set('');
      },
      error: () => this.error.set('Failed to add side')
    });
  }

  calculateCheckDigit(): void {
    const code = this.barcodeInput().trim();
    const digit = ean13CheckDigit(code);
    if (digit) {
      this.form.patchValue({ checkDigit: digit });
    } else {
      this.error.set('Barcode input must be exactly 12 numeric characters');
    }
  }

  onSubmit(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.loading.set(true);
    this.error.set('');
    const req = {
      side:       this.form.value.side!,
      lane:       this.form.value.lane!,
      col:        this.form.value.col!,
      checkDigit: this.form.value.checkDigit || undefined
    };
    const op = this.isEdit
      ? this.locationService.update(this.siteId, this.id!, req)
      : this.locationService.create(this.siteId, req);
    op.subscribe({
      next: () => this.router.navigate(['/sites', this.siteId, 'locations']),
      error: err => {
        this.error.set(err?.error?.detail ?? 'Save failed');
        this.loading.set(false);
      }
    });
  }

  isInvalid(f: string): boolean {
    const c = this.form.get(f);
    return !!(c?.invalid && c?.touched);
  }
}
