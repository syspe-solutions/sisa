package br.com.sisa.domain.reception;

public enum VisitStatus {
    /** Ticket taken at the totem; the patient is not registered yet. Still callable by its code
     * alone, so reception can call the person up to complete the registration. */
    ISSUED,
    WAITING,
    CALLED
}
