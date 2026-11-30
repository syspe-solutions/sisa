package br.com.sisa.domain.document;

/** One item of a {@link Prescription}: a medication with how it should be taken. */
public record Medication(String name, String dosage, String instructions) {
}
