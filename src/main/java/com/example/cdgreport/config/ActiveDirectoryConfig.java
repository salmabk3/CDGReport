package com.example.cdgreport.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.ldap.authentication.ad.ActiveDirectoryLdapAuthenticationProvider;

//to spring security Quand un utilisateur essaie de se connecter vérifie id et mdp auprès de l’Active Directory
@Configuration
public class ActiveDirectoryConfig {

    @Bean
    //composant de spring security pour verifier user ids
    AuthenticationProvider activeDirectoryAuthenticationProvider(@Value("${app.ad.domain}") String domain, //lecture des valeurs
                                                                 @Value("${app.ad.url}")String url,
                                                                 @Value("${app.ad.root-dn}") String rootDn) {
        /*constructeur du provider qui va communiquer avec AD
        recoit username, mdp, contacte server, fait authentification LDAP
        accepte ou refuse connexion
        */

        var provider= new ActiveDirectoryLdapAuthenticationProvider(domain, url, rootDn);

        //conversion des erreurs AD codes en exceptions précises
        provider.setConvertSubErrorCodesToExceptions(true);
        //indiquer au provider d'utiliser le mdp saisi pour faire le bind avec AD
        provider.setUseAuthenticationRequestCredentials(true);

        return provider;


    }
}
