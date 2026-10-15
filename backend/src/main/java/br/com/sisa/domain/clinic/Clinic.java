package br.com.sisa.domain.clinic;

import java.util.UUID;

/** The clinic an installation serves. {@code cnpj} and {@code cnes} are optional and kept in
 * their canonical form (see {@link Cnpj}, {@link Cnes}). */
public record Clinic(UUID id, String name, String cnpj, String cnes) {
}
