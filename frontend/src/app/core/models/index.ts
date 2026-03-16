// ─── Tenant ───────────────────────────────────────────────────────────────────
export interface Tenant {
  id: string;
  code: string;
  name: string;
  legalName?: string;
  countryCode?: string;
  locale: string;
  createdAt: string;
  updatedAt: string;
}

export interface CreateTenantRequest {
  code: string;
  name: string;
  legalName?: string;
  countryCode?: string;
  locale?: string;
}

// ─── Site ─────────────────────────────────────────────────────────────────────
export interface Site {
  id: string;
  tenantId: string;
  tenantCode: string;
  tenantName: string;
  code: string;
  name: string;
  addressLine1?: string;
  addressLine2?: string;
  city?: string;
  postalCode?: string;
  countryCode?: string;
  createdAt: string;
  updatedAt: string;
}

export interface CreateSiteRequest {
  code: string;
  name: string;
  addressLine1?: string;
  addressLine2?: string;
  city?: string;
  postalCode?: string;
  countryCode?: string;
}

// ─── User ─────────────────────────────────────────────────────────────────────
export type SiteRole = 'SUPER_ADMIN' | 'ADMIN' | 'MANAGER' | 'EDITOR' | 'VIEWER';

export interface SiteRoleDto {
  siteId: string;
  role: SiteRole;
  grantedAt: string;
}

export interface User {
  id: string;
  tenantId?: string;
  tenantCode?: string;    // populated for ADMIN_TENANT users in cross-tenant views
  platformRole?: string;  // 'SUPER_ADMIN'
  tenantRole?: string;    // 'ADMIN_TENANT'
  email: string;
  fullName?: string;
  active: boolean;
  emailVerified: boolean;
  lastLoginAt?: string;
  siteRoles: SiteRoleDto[];
  createdAt: string;
}

export interface CreateAdminUserRequest {
  email: string;
  password: string;
  fullName?: string;
  role: 'SUPER_ADMIN' | 'ADMIN_TENANT';
  tenantId?: string; // required when role = ADMIN_TENANT
}

export interface CreateUserRequest {
  email: string;
  password: string;
  fullName?: string;
}

// ─── Auth ─────────────────────────────────────────────────────────────────────
export interface LoginRequest {
  email: string;
  password: string;
}

export interface LoginResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
  userId: string;
  tenantId?: string;   // null for platform users (SUPER_ADMIN)
  tenantCode?: string; // null for platform users (SUPER_ADMIN)
  email: string;
  fullName?: string;
  roles: string[];
}

// ─── Customer ─────────────────────────────────────────────────────────────────
export interface Customer {
  id: string;
  tenantId: string;
  code: string;
  name: string;
  address?: string;
  contacts?: unknown;   // free-form JSON
  customerType: string;
  createdAt: string;
  updatedAt: string;
  customAttributes?: Record<string, string>;
}

export interface CustomerImportResult {
  fileName: string;
  totalRows: number;
  created: number;
  updated: number;
  skipped: number;
  failed: number;
  logLines: string[];
}

export interface CreateCustomerRequest {
  code: string;
  name: string;
  address?: string;
  contacts?: unknown;
  customerType?: string;
  customAttributes?: Record<string, string>;
}

// ─── Item ─────────────────────────────────────────────────────────────────────
export type ItemStatus = 'active' | 'discontinued' | 'blocked' | 'pending';

export interface Item {
  id: string;
  tenantId: string;
  sku: string;
  name: string;
  description?: string;
  categories?: string[];
  status: ItemStatus;
  createdAt: string;
  updatedAt: string;
  customAttributes?: Record<string, string>;
}

export interface ItemImportResult {
  fileName: string;
  totalRows: number;
  created: number;
  updated: number;
  skipped: number;
  failed: number;
  logLines: string[];
}

export interface CreateItemRequest {
  sku: string;
  name: string;
  description?: string;
  categories?: string[];
  status?: ItemStatus;
  customAttributes?: Record<string, string>;
}

// ── Locations ──────────────────────────────────────────────────────────────
export interface Location {
  id: string;
  siteId: string;
  side: string;
  lane: number;
  col: number;
  checkDigit?: string;
  createdAt: string;
  updatedAt: string;
}

export interface CreateLocationRequest {
  side: string;
  lane: number;
  col: number;
  checkDigit?: string;
}

// ─── Pagination ───────────────────────────────────────────────────────────────
export interface Page<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
  first: boolean;
  last: boolean;
}
