package br.com.sisa.application.usecases.caller;

import java.util.UUID;

import br.com.sisa.application.usecases.reception.CalledPanelList;

public interface CallUseCase {

    CalledPanelList callCurrent(String serviceTypeCode);

    /** The environment the person is called to; null when the caller did not pick one. */
    CalledPanelList callNext(String serviceTypeCode, UUID environmentId);

    CalledPanelList callPrevious(String serviceTypeCode);
}
