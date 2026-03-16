import { Injectable } from '@angular/core';
import { LoginResponse } from '../models';

const ACCESS_KEY  = 'tx_access_token';
const REFRESH_KEY = 'tx_refresh_token';
const USER_KEY    = 'tx_user';
const TENANT_KEY  = 'tx_tenant';

@Injectable({ providedIn: 'root' })
export class TokenService {

  saveTokens(response: LoginResponse): void {
    localStorage.setItem(ACCESS_KEY,  response.accessToken);
    localStorage.setItem(REFRESH_KEY, response.refreshToken);
    if (response.tenantCode) {
      localStorage.setItem(TENANT_KEY, response.tenantCode);
    } else {
      localStorage.removeItem(TENANT_KEY);
    }
    localStorage.setItem(USER_KEY, JSON.stringify({
      userId:     response.userId,
      tenantId:   response.tenantId   ?? null,
      tenantCode: response.tenantCode ?? null,
      email:      response.email,
      fullName:   response.fullName,
      roles:      response.roles
    }));
  }

  getAccessToken(): string | null  { return localStorage.getItem(ACCESS_KEY); }
  getRefreshToken(): string | null { return localStorage.getItem(REFRESH_KEY); }
  getTenantCode(): string | null   { return localStorage.getItem(TENANT_KEY); }

  getUser(): { userId: string; tenantId: string; tenantCode: string; email: string; fullName?: string; roles: string[] } | null {
    const raw = localStorage.getItem(USER_KEY);
    return raw ? JSON.parse(raw) : null;
  }

  hasRole(role: string): boolean {
    return this.getUser()?.roles?.includes('ROLE_' + role) ?? false;
  }

  isAuthenticated(): boolean {
    const token = this.getAccessToken();
    if (!token) return false;
    try {
      const payload = JSON.parse(atob(token.split('.')[1]));
      return payload.exp * 1000 > Date.now();
    } catch {
      return false;
    }
  }

  clear(): void {
    [ACCESS_KEY, REFRESH_KEY, USER_KEY, TENANT_KEY].forEach(k => localStorage.removeItem(k));
  }
}
