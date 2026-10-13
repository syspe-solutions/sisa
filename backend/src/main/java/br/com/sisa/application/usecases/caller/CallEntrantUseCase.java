package br.com.sisa.application.usecases.caller;

import br.com.sisa.application.usecases.reception.CalledPanelList;

/** Calling totem tickets to the counter, before the person is registered as a patient. */
public interface CallEntrantUseCase {

    CalledPanelList callCurrentEntrant(String serviceTypeCode);

    CalledPanelList callNextEntrant(String serviceTypeCode);

    CalledPanelList callPreviousEntrant(String serviceTypeCode);
}
