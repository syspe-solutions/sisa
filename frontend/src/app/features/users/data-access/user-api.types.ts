// Mirrors br.com.sisa.adapters.inbound.dto.v1 user/role DTOs on the backend.

export interface RoleResponse {
  id: string;
  name: string;
  /** Sector/hierarchy slugs this role grants (e.g. "enfermagem", "admin"). */
  authorities: string[];
}

export interface UserResponse {
  id: string;
  name: string;
  email: string;
  cpf: string | null;
  licenseNumber: string | null;
  active: boolean;
  /** True while the person still has a temporary password. */
  mustChangePassword: boolean;
  roles: RoleResponse[];
}

export interface CreateUserRequest {
  name: string;
  email: string;
  cpf: string | null;
  licenseNumber: string | null;
  roleIds: string[];
  /** Given by the administrator; the person must replace it at the first sign-in. */
  temporaryPassword: string;
}

export type UpdateUserRequest = Omit<CreateUserRequest, 'email' | 'temporaryPassword'>;
