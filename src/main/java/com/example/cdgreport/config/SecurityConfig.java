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
        this.authenticationProvider =
                authenticationProvider;
    }

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        return http

                /*
                 * Provider utilisé pour l'authentification
                 * Active Directory.
                 */
                .authenticationProvider(
                        authenticationProvider
                )

                /*
                 * Règles d'autorisation HTTP.
                 */
                .authorizeHttpRequests(authorize -> authorize

                        /*
                         * Pages et ressources publiques.
                         */
                        .requestMatchers(
                                "/public/**",
                                "/login",
                                "/error",
                                "/access-denied",
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/webjars/**"
                        )
                        .permitAll()

                        /*
                         * Endpoint utilisé pour établir
                         * la connexion WebSocket.
                         *
                         * L'utilisateur doit déjà être
                         * connecté dans l'application.
                         */
                        .requestMatchers(
                                "/ws",
                                "/ws/**"
                        )
                        .authenticated()

                        /*
                         * Pages réservées à la DSI.
                         */
                        .requestMatchers(
                                "/admin/**"
                        )
                        .hasAuthority(
                                "APP_ADMINS"
                        )

                        /*
                         * Pages accessibles aux employés
                         * et aux utilisateurs DSI.
                         */
                        .requestMatchers(
                                "/user/**",
                                "/messagerie/**",
                                "/rapports/*/export/**"
                        )
                        .hasAnyAuthority(
                                "APP_USERS",
                                "APP_ADMINS"
                        )

                        /*
                         * Toutes les autres pages
                         * nécessitent une authentification.
                         */
                        .anyRequest()
                        .authenticated()
                )

                /*
                 * Configuration du formulaire
                 * de connexion.
                 */
                .formLogin(form -> form

                        .loginPage(
                                "/login"
                        )

                        .loginProcessingUrl(
                                "/login"
                        )

                        .defaultSuccessUrl(
                                "/dashboard",
                                true
                        )

                        .failureUrl(
                                "/login?error=true"
                        )

                        .permitAll()
                )

                /*
                 * Configuration de la déconnexion.
                 */
                .logout(logout -> logout

                        .logoutUrl(
                                "/logout"
                        )

                        .logoutSuccessUrl(
                                "/login?logout=true"
                        )

                        .invalidateHttpSession(
                                true
                        )

                        .deleteCookies(
                                "JSESSIONID"
                        )

                        .permitAll()
                )

                /*
                 * Page affichée lorsqu'un utilisateur
                 * n'a pas les autorisations nécessaires.
                 */
                .exceptionHandling(exception -> exception

                        .accessDeniedPage(
                                "/access-denied"
                        )
                )

                .build();
    }
}