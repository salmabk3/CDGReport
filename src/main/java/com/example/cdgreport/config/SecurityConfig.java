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
                 * Provider utilisé pour authentifier
                 * les utilisateurs avec Active Directory.
                 */
                .authenticationProvider(
                        authenticationProvider
                )

                /*
                 * Configuration des autorisations
                 * selon les routes de l'application.
                 */
                .authorizeHttpRequests(authorize -> authorize

                        /*
                         * Pages et ressources accessibles
                         * sans authentification.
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
                         * Endpoint WebSocket.
                         *
                         * La connexion WebSocket reprend
                         * l'utilisateur authentifié
                         * dans la session HTTP.
                         */
                        .requestMatchers(
                                "/ws",
                                "/ws/**"
                        )
                        .authenticated()

                        /*
                         * Routes réservées exclusivement
                         * aux utilisateurs DSI.
                         */
                        .requestMatchers(
                                "/admin/**"
                        )
                        .hasAuthority(
                                "APP_ADMINS"
                        )

                        /*
                         * Routes accessibles aux employés
                         * et aux utilisateurs DSI.
                         */
                        .requestMatchers(
                                "/user/**",
                                "/messagerie/**",
                                "/shared-reports",
                                "/shared-reports/**",
                                "/rapports/*/export/**"
                        )
                        .hasAnyAuthority(
                                "APP_USERS",
                                "APP_ADMINS"
                        )

                        /*
                         * Toutes les autres routes
                         * nécessitent au minimum
                         * une authentification.
                         */
                        .anyRequest()
                        .authenticated()
                )

                /*
                 * Configuration de la connexion.
                 */
                .formLogin(form -> form

                        /*
                         * Page personnalisée affichant
                         * le formulaire de connexion.
                         */
                        .loginPage(
                                "/login"
                        )

                        /*
                         * Route traitant les identifiants
                         * envoyés par le formulaire.
                         */
                        .loginProcessingUrl(
                                "/login"
                        )

                        /*
                         * Redirection après une connexion
                         * réussie.
                         */
                        .defaultSuccessUrl(
                                "/dashboard",
                                true
                        )

                        /*
                         * Redirection après un échec
                         * d'authentification.
                         */
                        .failureUrl(
                                "/login?error=true"
                        )

                        .permitAll()
                )

                /*
                 * Configuration de la déconnexion.
                 */
                .logout(logout -> logout

                        /*
                         * Le formulaire de déconnexion
                         * envoie une requête POST vers /logout.
                         */
                        .logoutUrl(
                                "/logout"
                        )

                        /*
                         * Redirection après déconnexion.
                         */
                        .logoutSuccessUrl(
                                "/login?logout=true"
                        )

                        /*
                         * Suppression de la session
                         * de l'utilisateur.
                         */
                        .invalidateHttpSession(
                                true
                        )

                        /*
                         * Suppression du cookie
                         * contenant l'identifiant de session.
                         */
                        .deleteCookies(
                                "JSESSIONID"
                        )

                        .permitAll()
                )

                /*
                 * Page affichée lorsqu'un utilisateur
                 * authentifié tente d'accéder à une route
                 * pour laquelle il n'a pas les droits.
                 */
                .exceptionHandling(exception -> exception

                        .accessDeniedPage(
                                "/access-denied"
                        )
                )

                .build();
    }
}