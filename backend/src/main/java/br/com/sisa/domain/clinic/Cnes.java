package br.com.sisa.domain.clinic;

/** CNES, the 7-digit registry number of a health establishment. */
public final class Cnes {

    private Cnes() {
    }

    /** Null/blank means "no CNES"; anything else must have 7 digits. */
    public static String normalizeOptional(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String digits = raw.replaceAll("\\D", "");
        if (digits.length() != 7) {
            throw new InvalidCnesException(raw);
        }
        return digits;
    }
}
