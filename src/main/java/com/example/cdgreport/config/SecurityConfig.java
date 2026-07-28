package com.example.cdgreport.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    private final AuthenticationProvider authenticationProvider;

    public SecurityConfig(
            AuthenticationProvider authenticationProvider
    ) {
        this.authenticationProvider = authenticationProvider;
    }

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        return http
                .authenticationProvider(authenticationProvider)

                .authorizeHttpRequests(authorize -> authorize

                        // Ressources publiques
                        .requestMatchers(
                                "/public/**",
                                "/login",
                                "/error",
                                "/access-denied",
                                "/css/**",
                                "/js/**",
                                "/images/**"
                        ).permitAll()

                        .requestMatchers("/admin/**")
                        .hasAuthority("APP_ADMINS")

                        .requestMatchers(
                                "/user/**",
                                "/rapports/*/export/**"
                        )
                        .hasAnyAuthority(
                                "APP_USERS",
                                "APP_ADMINS"
                        )

                        // Tableau de bord DSI
                        .requestMatchers("/admin/**")
                        .hasAuthority("APP_ADMINS")

                        // Tableau de bord employé
                        .requestMatchers("/user/**")
                        .hasAnyAuthority(
                                "APP_USERS",
                                "APP_ADMINS"
                        )

                        // Toutes les autres pages nécessitent une connexion
                        .anyRequest()
                        .authenticated()
                )

                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")

                        // Redirection vers un contrôleur qui choisit
                        // le dashboard selon le rôle
                        .defaultSuccessUrl("/dashboard", true)

                        .failureUrl("/login?error=true")
                        .permitAll()
                )

                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout=true")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )

                .exceptionHandling(exception -> exception
                        .accessDeniedPage("/access-denied")
                )

                .build();
    }
}