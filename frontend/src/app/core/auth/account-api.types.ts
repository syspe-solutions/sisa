// Mirrors br.com.sisa.adapters.inbound.dto.v1.MeResponse on the backend.

export interface MeResponse {
  id: string;
  email: string;
  name: string;
  licenseNumber: string | null;
  /** True while the user still has a temporary password and must replace it. */
  mustChangePassword: boolean;
  /** Authorities granted by the user's roles (sector/hierarchy slugs, e.g. "enfermagem", "admin"). */
  roles: string[];
}
