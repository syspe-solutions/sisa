package br.com.sisa.application.usecases.reception;

import br.com.sisa.domain.reception.Visit;

/** A Visit enriched with the fields callers actually need to display — the
 * patient's own name/age/sex, without forcing every consumer to look up the
 * Patient separately. */
public record VisitDetails(Visit visit, String patientName, Integer age, String sex) {
}
