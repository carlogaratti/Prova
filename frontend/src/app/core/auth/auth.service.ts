import { Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { LoginRequest, LoginResponse } from '../models';
import { TokenService } from './token.service';

@Injectable({ providedIn: 'root' })
export class AuthService {

  private readonly apiUrl = environment.apiUrl;
  readonly currentUser = signal<LoginResponse | null>(null);

  constructor(
    private http: HttpClient,
    private tokenService: TokenService,
    private router: Router
  ) {
    const user = this.tokenService.getUser();
    if (user && this.tokenService.isAuthenticated()) {
      this.currentUser.set({
        accessToken:  this.tokenService.getAccessToken()!,
        refreshToken: this.tokenService.getRefreshToken()!,
        tokenType:    'Bearer',
        expiresIn:    3600,
        userId:     user.userId,
        tenantId:   user.tenantId,
        tenantCode: user.tenantCode,
        email:      user.email,
        fullName:   user.fullName,
        roles:      user.roles
      });
    }
  }

  login(credentials: LoginRequest, tenantCode?: string): Observable<LoginResponse> {
    const headers: Record<string, string> = {};
    if (tenantCode?.trim()) headers['X-Tenant-Code'] = tenantCode.trim();
    return this.http.post<LoginResponse>(`${this.apiUrl}/auth/login`, credentials, { headers }).pipe(
      tap(response => {
        this.tokenService.saveTokens(response);
        this.currentUser.set(response);
      })
    );
  }

  logout(): void {
    this.tokenService.clear();
    this.currentUser.set(null);
    this.router.navigate(['/login']);
  }

  refreshToken(): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(`${this.apiUrl}/auth/refresh`, {}, {
      headers: {
        'X-Refresh-Token': this.tokenService.getRefreshToken() ?? '',
        'X-Tenant-Code':   this.tokenService.getTenantCode() ?? ''
      }
    }).pipe(
      tap(response => {
        this.tokenService.saveTokens(response);
        this.currentUser.set(response);
      })
    );
  }

  isAuthenticated(): boolean { return this.tokenService.isAuthenticated(); }
  hasRole(role: string): boolean { return this.tokenService.hasRole(role); }
}
