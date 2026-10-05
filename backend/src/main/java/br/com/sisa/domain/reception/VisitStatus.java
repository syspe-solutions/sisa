package br.com.sisa.domain.reception;

public enum VisitStatus {
    /** Ticket taken at the totem; the patient is not registered yet, so it is not callable. */
    ISSUED,
    WAITING,
    CALLED
}
