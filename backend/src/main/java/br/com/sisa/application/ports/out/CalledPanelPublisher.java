package br.com.sisa.application.ports.out;

import br.com.sisa.application.usecases.reception.CalledPanelList;

public interface CalledPanelPublisher {

    void publish(CalledPanelList called);
}
