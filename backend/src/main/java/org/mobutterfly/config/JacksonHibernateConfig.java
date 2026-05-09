package org.mobutterfly.config;

import com.fasterxml.jackson.databind.Module;
import com.fasterxml.jackson.datatype.hibernate5.jakarta.Hibernate5JakartaModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JacksonHibernateConfig {
    @Bean
    public Module hibernateModule() {
        // DO NOT enable force lazy loading unless you explicitly want it.
        return new Hibernate5JakartaModule();
    }
}