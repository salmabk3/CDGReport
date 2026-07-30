package com.example.cdgreport.repository;

import com.example.cdgreport.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;


public interface AppUserRepository extends JpaRepository<AppUser, Long> { //type de entity, type de sa pk
    // optional signifie que user peut etre présent ou absent
    Optional<AppUser> findByUsernameAdIgnoreCase(String usernameAd);
    //afficher les utilisateurs disponibles
    List<AppUser> findAllByOrderByNomAscPrenomAsc();

}
