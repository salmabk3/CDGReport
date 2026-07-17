package com.example.cdgreport.entity;

import jakarta.persistence.*;


import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "MENU" , schema = "dbo")
public class Menu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_menu")
    private Long idMenu;

    @Column(name = "libelle_menu", nullable = false, length = 150)
    private String libelleMenu;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_utilisateur", nullable = false)
    private AppUser proprietaire;

    @OneToMany(
            mappedBy = "menu",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @OrderBy("libelleSousMenu ASC")
    private List<SousMenu> sousMenus = new ArrayList<>();


    public void ajouterSousMenu(SousMenu sousMenu) {
        sousMenus.add(sousMenu);
        sousMenu.setMenu(this);
    }

    public void retirerSousMenu(SousMenu sousMenu) {
        sousMenus.remove(sousMenu);
        sousMenu.setMenu(null);
    }

    public Long getIdMenu() {
        return idMenu;
    }

    public void setIdMenu(Long idMenu) {
        this.idMenu = idMenu;
    }

    public String getLibelleMenu() {
        return libelleMenu;
    }

    public void setLibelleMenu(String libelleMenu) {
        this.libelleMenu = libelleMenu;
    }


    public AppUser getProprietaire() {
        return proprietaire;
    }

    public void setProprietaire(AppUser proprietaire) {
        this.proprietaire = proprietaire;
    }

    public List<SousMenu> getSousMenus() {
        return sousMenus;
    }

    public void setSousMenus(List<SousMenu> sousMenus) {
        this.sousMenus = sousMenus;
    }
}