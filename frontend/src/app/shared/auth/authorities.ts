// Authority names are the sector/hierarchy slugs seeded in the backend's RBAC catalog.
export const ADMIN = 'admin';

/** Who may open the patient registry (mirrors SecurityConfig on the backend). */
export const PATIENT_ACCESS: readonly string[] = [ADMIN, 'recepcao', 'enfermagem', 'medicina'];
