package org.eclipse.digitaltwin.basyx.examples.operationdelegation.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfiguration {
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        // Configura le autorizzazioni per gli endpoint
        httpSecurity
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/operation-invocation", "/new-operation").permitAll() // Permetti l'accesso pubblico a questi endpoint
                .anyRequest().authenticated() // Richiedi l'autenticazione per gli altri endpoint
            )
            .httpBasic(Customizer.withDefaults()) // Configura l'autenticazione di base
            .csrf(c -> c
                .ignoringRequestMatchers("/operation-invocation", "/new-operation") // Disabilita la protezione CSRF per questi endpoint
            );

        return httpSecurity.build();
    }
}
