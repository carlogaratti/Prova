import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { UserService } from '../user.service';
import { TenantService } from '../../tenants/tenant.service';
import { AuthService } from '../../../core/auth/auth.service';
import { Tenant } from '../../../core/models';

@Component({
  selector: 'app-user-form',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './user-form.component.html',
  styleUrls: ['./user-form.component.scss']
})
export class UserFormComponent implements OnInit {
  private fb            = inject(FormBuilder);
  private service       = inject(UserService);
  private tenantService = inject(TenantService);
  private auth          = inject(AuthService);
  private router        = inject(Router);

  loading  = signal(false);
  error    = signal('');
  tenants  = signal<Tenant[]>([]);

  isSuperAdmin = this.auth.hasRole('SUPER_ADMIN');

  form = this.fb.group({
    role:     ['ADMIN_TENANT', [Validators.required]],
    tenantId: [''],
    email:    ['', [Validators.required]],
    password: ['', [Validators.required]],
    fullName: ['']
  });

  get selectedRole(): string { return this.form.get('role')!.value ?? ''; }

  ngOnInit(): void {
    if (this.isSuperAdmin) {
      this.tenantService.list(0, 100).subscribe({
        next: res => this.tenants.set(res.content)
      });
    }
  }

  onSubmit(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }

    const { role, tenantId, email, password, fullName } = this.form.value;

    if (this.isSuperAdmin) {
      if (role === 'ADMIN_TENANT' && !tenantId) {
        this.form.get('tenantId')!.setErrors({ required: true });
        this.form.get('tenantId')!.markAsTouched();
        return;
      }
      this.loading.set(true);
      this.service.createAdminUser({
        role: role as 'SUPER_ADMIN' | 'ADMIN_TENANT',
        tenantId: role === 'ADMIN_TENANT' ? tenantId! : undefined,
        email: email!,
        password: password!,
        fullName: fullName || undefined
      }).subscribe({
        next: () => this.router.navigate(['/users']),
        error: (err) => {
          this.error.set(err?.error?.detail ?? 'Failed to create user');
          this.loading.set(false);
        }
      });
    } else {
      this.loading.set(true);
      this.service.create({
        email: email!,
        password: password!,
        fullName: fullName || undefined
      }).subscribe({
        next: () => this.router.navigate(['/users']),
        error: (err) => {
          this.error.set(err?.error?.detail ?? 'Failed to create user');
          this.loading.set(false);
        }
      });
    }
  }

  isInvalid(f: string): boolean {
    const c = this.form.get(f);
    return !!(c?.invalid && c?.touched);
  }
}
