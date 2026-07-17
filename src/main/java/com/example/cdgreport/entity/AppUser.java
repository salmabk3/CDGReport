package com.example.cdgreport.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "UTILISATEUR", schema = "dbo")
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_utilisateur")
    private Long idUtilisateur;

    @Column(name = "username_ad", nullable = false, unique = true)
    private String usernameAd;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String prenom;

    @Column(nullable = false)
    private String email;

    @Column(name = "type_utilisateur", nullable = false)
    private String typeUtilisateur;

    @Column(name = "id_service", nullable = false)
    private Long idService;

    public Long getIdUtilisateur() {
        return idUtilisateur;
    }

    public String getUsernameAd() {
        return usernameAd;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getEmail() {
        return email;
    }

    public String getTypeUtilisateur() {
        return typeUtilisateur;
    }

    public Long getIdService() {
        return idService;
    }

    public void setIdUtilisateur(Long idUtilisateur) {
        this.idUtilisateur = idUtilisateur;
    }

    public void setUsernameAd(String usernameAd) {
        this.usernameAd = usernameAd;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setTypeUtilisateur(String typeUtilisateur) {
        this.typeUtilisateur = typeUtilisateur;
    }

    public void setIdService(Long idService) {
        this.idService = idService;
    }
}