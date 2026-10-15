package br.com.sisa.application.usecases.caller;

import java.util.UUID;

import br.com.sisa.application.usecases.reception.CalledPanelList;

/** Calling totem tickets to the counter, before the person is registered as a patient. */
public interface CallEntrantUseCase {

    CalledPanelList callCurrentEntrant(String serviceTypeCode);

    /** The environment the person is called to; null when the caller did not pick one. */
    CalledPanelList callNextEntrant(String serviceTypeCode, UUID environmentId);

    CalledPanelList callPreviousEntrant(String serviceTypeCode);
}
