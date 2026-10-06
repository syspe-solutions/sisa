const ROLE_LABELS: Record<string, string> = {
  admin: 'Administrador',
  recepcao: 'Recepção',
  enfermagem: 'Enfermagem',
  medicina: 'Medicina',
};

export function roleLabel(authority: string): string {
  return ROLE_LABELS[authority] ?? authority;
}

export function rolesLabel(authorities: readonly string[]): string {
  return authorities.length ? authorities.map(roleLabel).join(' · ') : 'Sem papel';
}
