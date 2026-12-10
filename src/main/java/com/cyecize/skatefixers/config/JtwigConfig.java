package com.cyecize.skatefixers.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jtwig.JtwigModel;
import org.jtwig.JtwigTemplate;
import org.jtwig.environment.EnvironmentConfiguration;
import org.jtwig.environment.EnvironmentConfigurationBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.DefaultCsrfToken;
import org.springframework.web.servlet.ViewResolver;
import org.springframework.web.servlet.view.AbstractTemplateView;
import org.springframework.web.servlet.view.AbstractTemplateViewResolver;
import org.springframework.web.servlet.view.AbstractUrlBasedView;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Configuration
public class JtwigConfig {

    @Bean
    public ViewResolver jtwigViewResolver() {
        EnvironmentConfiguration configuration = EnvironmentConfigurationBuilder.configuration().build();
        JtwigViewResolver resolver = new JtwigViewResolver(configuration);
        resolver.setPrefix("templates/");
        resolver.setSuffix(".twig");
        resolver.setContentType("text/html;charset=UTF-8");
        resolver.setExposeRequestAttributes(true);
        resolver.setAllowRequestOverride(true);
        resolver.setOrder(0);
        return resolver;
    }

    public static class JtwigViewResolver extends AbstractTemplateViewResolver {

        private final EnvironmentConfiguration configuration;
        private final Map<String, JtwigTemplate> templateCache = new ConcurrentHashMap<>();

        public JtwigViewResolver(EnvironmentConfiguration configuration) {
            this.configuration = configuration;
            setViewClass(requiredViewClass());
        }

        @Override
        protected Class<?> requiredViewClass() {
            return JtwigView.class;
        }

        @Override
        protected AbstractUrlBasedView instantiateView() {
            return new JtwigView(this.configuration, this.templateCache);
        }
    }

    public static class JtwigView extends AbstractTemplateView {

        private final EnvironmentConfiguration configuration;
        private final Map<String, JtwigTemplate> templateCache;

        public JtwigView(EnvironmentConfiguration configuration, Map<String, JtwigTemplate> templateCache) {
            this.configuration = configuration;
            this.templateCache = templateCache;
        }

        @Override
        public boolean checkResource(Locale locale) {
            String url = getUrl();
            return url != null && getClass().getClassLoader().getResource(url) != null;
        }

        @Override
        protected void renderMergedTemplateModel(
                Map<String, Object> model,
                HttpServletRequest request,
                HttpServletResponse response) throws Exception {
            Object csrfAttr = model.get("_csrf");
            if (csrfAttr instanceof CsrfToken csrfToken && !(csrfAttr instanceof DefaultCsrfToken)) {
                model.put("_csrf", new DefaultCsrfToken(
                        csrfToken.getHeaderName(),
                        csrfToken.getParameterName(),
                        csrfToken.getToken()));
            }

            JtwigTemplate template = this.templateCache.computeIfAbsent(
                    getUrl(),
                    path -> JtwigTemplate.classpathTemplate(path, this.configuration)
            );
            JtwigModel jtwigModel = JtwigModel.newModel(model);
            template.render(jtwigModel, response.getOutputStream());
        }
    }
}
