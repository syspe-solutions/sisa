package br.com.sisa.application.ports.out;

import java.util.Map;

/** Renders a named template with the given model into a PDF file's bytes. */
public interface PdfRenderer {

    byte[] render(String templateName, Map<String, Object> model);
}
