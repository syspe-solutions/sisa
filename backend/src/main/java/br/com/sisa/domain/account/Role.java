package br.com.sisa.domain.account;

import java.util.List;
import java.util.UUID;

/** A role from the RBAC catalog; {@code authorities} are the sector/hierarchy slugs it grants. */
public record Role(UUID id, String name, List<String> authorities) {

    public static final String ADMIN_AUTHORITY = "admin";
    public static final String RECEPTION_AUTHORITY = "recepcao";
    public static final String NURSING_AUTHORITY = "enfermagem";
    public static final String MEDICINE_AUTHORITY = "medicina";

    public boolean grantsAdmin() {
        return authorities.contains(ADMIN_AUTHORITY);
    }
}
