package br.com.sisa.application.usecases.caller;

import br.com.sisa.application.usecases.reception.CalledPanelList;

public interface CallUseCase {

    CalledPanelList callCurrent(String serviceTypeCode);

    CalledPanelList callNext(String serviceTypeCode);

    CalledPanelList callPrevious(String serviceTypeCode);
}
