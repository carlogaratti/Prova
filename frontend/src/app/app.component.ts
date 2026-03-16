import { Component, OnInit, inject } from '@angular/core';
import { Router, RouterOutlet, NavigationEnd } from '@angular/router';
import { TokenService } from './core/auth/token.service';
import { filter } from 'rxjs/operators';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet],
  template: '<router-outlet />'
})
export class AppComponent implements OnInit {
  private tokenService = inject(TokenService);
  private router       = inject(Router);

  ngOnInit(): void {
    this.applyTenantTheme();
    this.router.events.pipe(filter(e => e instanceof NavigationEnd)).subscribe(() => {
      this.applyTenantTheme();
    });
  }

  private applyTenantTheme(): void {
    const code = this.tokenService.getTenantCode()?.toLowerCase();
    document.body.classList.forEach(c => {
      if (c.startsWith('theme-')) document.body.classList.remove(c);
    });
    if (code) document.body.classList.add(`theme-${code}`);
  }
}
