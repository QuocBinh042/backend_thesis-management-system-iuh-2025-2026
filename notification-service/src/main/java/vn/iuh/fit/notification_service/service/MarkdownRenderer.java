package vn.iuh.fit.notification_service.service;

import com.vladsch.flexmark.html.HtmlRenderer;
import com.vladsch.flexmark.parser.Parser;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class MarkdownRenderer {

    private final Parser parser = Parser.builder().build();
    private final HtmlRenderer renderer = HtmlRenderer.builder()
            .escapeHtml(false)
            .build();

    public String render(String markdown) {
        if (!StringUtils.hasText(markdown)) {
            return "";
        }
        return renderer.render(parser.parse(markdown));
    }
}
