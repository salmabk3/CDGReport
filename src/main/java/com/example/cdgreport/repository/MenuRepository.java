package com.example.cdgreport.repository;

import com.example.cdgreport.entity.AppUser;
import com.example.cdgreport.entity.Menu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MenuRepository extends JpaRepository<Menu, Long> {

    List<Menu> findByProprietaireOrderByLibelleMenuAsc(
            AppUser proprietaire
    );

    Optional<Menu> findByIdMenuAndProprietaire(
            Long idMenu,
            AppUser proprietaire
    );

    boolean existsByProprietaireAndLibelleMenuIgnoreCase(
            AppUser proprietaire,
            String libelleMenu
    );

    @Query("""
            SELECT DISTINCT m
            FROM Menu m
            LEFT JOIN FETCH m.sousMenus sm
            LEFT JOIN FETCH sm.rapport
            WHERE m.proprietaire = :proprietaire
            ORDER BY m.libelleMenu
            """)
    List<Menu> trouverNavigationUtilisateur(
            @Param("proprietaire") AppUser proprietaire
    );
}