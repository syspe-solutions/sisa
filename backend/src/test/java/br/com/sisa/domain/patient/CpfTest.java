package br.com.sisa.domain.patient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class CpfTest {

    @Test
    void shouldFormatDigitsOnly() {
        assertThat(Cpf.normalize("12345678901")).isEqualTo("123.456.789-01");
    }

    @Test
    void shouldKeepAnAlreadyFormattedCpf() {
        assertThat(Cpf.normalize("123.456.789-01")).isEqualTo("123.456.789-01");
    }

    @Test
    void shouldIgnoreStrayPunctuationAndSpaces() {
        assertThat(Cpf.normalize(" 123 456 789/01 ")).isEqualTo("123.456.789-01");
    }

    @Test
    void shouldRejectWrongLengthOrMissingCpf() {
        assertThrows(InvalidCpfException.class, () -> Cpf.normalize("123"));
        assertThrows(InvalidCpfException.class, () -> Cpf.normalize("123456789012"));
        assertThrows(InvalidCpfException.class, () -> Cpf.normalize(null));
    }

    @Test
    void shouldTreatBlankAsNoCpfWhenOptional() {
        assertThat(Cpf.normalizeOptional(null)).isNull();
        assertThat(Cpf.normalizeOptional("  ")).isNull();
        assertThat(Cpf.normalizeOptional("12345678901")).isEqualTo("123.456.789-01");
        assertThrows(InvalidCpfException.class, () -> Cpf.normalizeOptional("12"));
    }
}
