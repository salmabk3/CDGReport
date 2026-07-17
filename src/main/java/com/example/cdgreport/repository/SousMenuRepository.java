package com.example.cdgreport.repository;

import com.example.cdgreport.entity.Menu;
import com.example.cdgreport.entity.Rapport;
import com.example.cdgreport.entity.SousMenu;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SousMenuRepository
        extends JpaRepository<SousMenu, Long> {

    List<SousMenu> findByMenuOrderByLibelleSousMenuAsc(Menu menu);

    boolean existsByMenuAndLibelleSousMenuIgnoreCase(
            Menu menu,
            String libelleSousMenu
    );

    boolean existsByMenuAndRapport(
            Menu menu,
            Rapport rapport
    );
}