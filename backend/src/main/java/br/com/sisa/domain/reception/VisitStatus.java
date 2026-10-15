package br.com.sisa.domain.reception;

public enum VisitStatus {
    /** Ticket taken at the totem; the patient is not registered yet. Still callable by its code
     * alone, so reception can call the person up to complete the registration. */
    ISSUED,
    /** Registered and queued for the next stage (see {@link Visit#getDestinationType()}). */
    WAITING,
    /** Called to an environment; the patient has not been received there yet. */
    CALLED,
    /** Being attended in an environment. */
    IN_ATTENDANCE,
    /** Journey over; terminal. */
    FINISHED
}
