package br.com.sisa.domain.reception;

/** The steps of a visit's journey through the clinic. */
public enum MovementType {
    /** Ticket taken at the totem. */
    TICKET_ISSUED,
    /** Registered directly at the counter, with no ticket. */
    CHECKED_IN,
    /** A totem ticket was completed at the counter and joined the queue. */
    REGISTERED,
    CALLED,
    ATTENDANCE_STARTED,
    /** Sent to the queue of another kind of environment. */
    FORWARDED,
    FINISHED
}
