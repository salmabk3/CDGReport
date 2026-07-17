package com.example.cdgreport.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "SOUS_MENU" , schema = "dbo")
public class SousMenu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_sous_menu")
    private Long idSousMenu;

    @Column(name = "libelle_sous_menu", nullable = false, length = 150)
    private String libelleSousMenu;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_menu", nullable = false)
    private Menu menu;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_rapport", nullable = false)
    private Rapport rapport;

    public Long getIdSousMenu() {
        return idSousMenu;
    }

    public void setIdSousMenu(Long idSousMenu) {
        this.idSousMenu = idSousMenu;
    }

    public String getLibelleSousMenu() {
        return libelleSousMenu;
    }

    public void setLibelleSousMenu(String libelleSousMenu) {
        this.libelleSousMenu = libelleSousMenu;
    }

    public Menu getMenu() {
        return menu;
    }

    public void setMenu(Menu menu) {
        this.menu = menu;
    }

    public Rapport getRapport() {
        return rapport;
    }

    public void setRapport(Rapport rapport) {
        this.rapport = rapport;
    }
}