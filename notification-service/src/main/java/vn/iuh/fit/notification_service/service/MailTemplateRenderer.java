package vn.iuh.fit.notification_service.service;

import java.util.Locale;
import java.util.Map;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import vn.iuh.fit.notification_service.model.MailTemplateCode;

@Component
@RequiredArgsConstructor
public class MailTemplateRenderer {

    private final SpringTemplateEngine templateEngine;

    public String render(MailTemplateCode templateCode, Locale locale, Map<String, Object> variables) {
        Context context = new Context(locale);
        context.setVariables(variables);
        return templateEngine.process(templateCode.templateLocation(), context);
    }
}
