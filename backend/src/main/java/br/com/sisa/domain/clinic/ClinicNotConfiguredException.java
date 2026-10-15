package br.com.sisa.domain.clinic;

import br.com.sisa.domain.exception.ResourceNotFoundException;

public class ClinicNotConfiguredException extends ResourceNotFoundException {

    public ClinicNotConfiguredException() {
        super("The clinic of this installation is not configured");
    }
}
