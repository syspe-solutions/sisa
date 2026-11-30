package br.com.sisa.adapters.outbound.document;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;

import org.springframework.stereotype.Component;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import br.com.sisa.application.ports.out.PdfRenderer;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;

/** Renders XHTML templates from {@code classpath:pdf-templates/} into PDF files via openhtmltopdf. */
@Component
class ThymeleafPdfRenderer implements PdfRenderer {

    private final TemplateEngine templateEngine;

    ThymeleafPdfRenderer() {
        ClassLoaderTemplateResolver templateResolver = new ClassLoaderTemplateResolver();
        templateResolver.setPrefix("pdf-templates/");
        templateResolver.setSuffix(".html");
        templateResolver.setTemplateMode(TemplateMode.XHTML);
        templateResolver.setCharacterEncoding("UTF-8");
        templateResolver.setCacheable(true);

        this.templateEngine = new TemplateEngine();
        this.templateEngine.setTemplateResolver(templateResolver);
    }

    @Override
    public byte[] render(String templateName, Map<String, Object> model) {
        Context context = new Context();
        context.setVariables(model);
        String xhtml = templateEngine.process(templateName, context);

        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withHtmlContent(xhtml, null);
            builder.toStream(outputStream);
            builder.run();
            return outputStream.toByteArray();
        } catch (IOException exception) {
            throw new UncheckedIOException("Failed to render PDF template: " + templateName, exception);
        }
    }
}
