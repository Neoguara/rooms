package com.neoguara.rooms.shared.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Deixa a documentação do Scalar acessível em {@code /docs}. Sem isto só funcionaria
 * {@code /docs/index.html}: o Spring MVC resolve index.html como página inicial apenas na raiz do
 * classpath estático, não em subdiretório.
 */
@Configuration
public class DocsWebConfig implements WebMvcConfigurer {

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/docs").setViewName("forward:/docs/index.html");
        registry.addViewController("/docs/").setViewName("forward:/docs/index.html");
    }
}
