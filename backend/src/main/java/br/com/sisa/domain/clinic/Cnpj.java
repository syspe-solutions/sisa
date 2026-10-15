package br.com.sisa.domain.clinic;

/** Canonical CNPJ form: {@code 00.000.000/0000-00}. Like {@code Cpf}, the check digits are not verified. */
public final class Cnpj {

    private Cnpj() {
    }

    /** Null/blank means "no CNPJ"; anything else must have 14 digits. */
    public static String normalizeOptional(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String digits = raw.replaceAll("\\D", "");
        if (digits.length() != 14) {
            throw new InvalidCnpjException(raw);
        }
        return "%s.%s.%s/%s-%s".formatted(digits.substring(0, 2), digits.substring(2, 5), digits.substring(5, 8),
                digits.substring(8, 12), digits.substring(12));
    }
}
