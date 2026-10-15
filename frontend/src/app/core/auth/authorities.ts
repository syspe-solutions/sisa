// Authority names are the sector/hierarchy slugs seeded in the backend's RBAC catalog.
export const ADMIN = 'admin';
export const RECEPTION = 'recepcao';
export const NURSING = 'enfermagem';
export const MEDICINE = 'medicina';

/** Everyone with a clinical or front-desk role. */
export const STAFF: readonly string[] = [ADMIN, RECEPTION, NURSING, MEDICINE];

/** Who may open each screen (mirrors SecurityConfig on the backend). */
export const ACCESS = {
  reception: [ADMIN, RECEPTION],
  triage: [ADMIN, NURSING],
  patients: STAFF,
  users: [ADMIN],
  serviceTypes: [ADMIN],
  environments: [ADMIN],
  clinic: [ADMIN],
  // The backend authorizes all of /calleds/** to any STAFF role alike; these two are
  // narrower on purpose, so each screen only shows up to the sector that actually uses it.
  counterCall: [ADMIN, RECEPTION],
  doctorCall: [ADMIN, NURSING, MEDICINE],
} as const;
