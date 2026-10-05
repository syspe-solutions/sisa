package br.com.sisa.domain.patient;

/**
 * Canonical CPF form used everywhere a CPF is stored or looked up: {@code 000.000.000-00}.
 * Accepts the digits with or without punctuation. The check digits are deliberately not
 * verified — dev/demo data and some legacy records use placeholder numbers.
 */
public final class Cpf {

    private Cpf() {
    }

    public static String normalize(String raw) {
        String digits = raw == null ? "" : raw.replaceAll("\\D", "");
        if (digits.length() != 11) {
            throw new InvalidCpfException(raw);
        }
        return "%s.%s.%s-%s".formatted(
                digits.substring(0, 3), digits.substring(3, 6), digits.substring(6, 9), digits.substring(9));
    }

    /** Null/blank means "no CPF"; anything else must be a valid CPF. */
    public static String normalizeOptional(String raw) {
        return raw == null || raw.isBlank() ? null : normalize(raw);
    }
}
