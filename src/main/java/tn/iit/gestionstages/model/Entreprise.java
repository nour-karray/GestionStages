package tn.iit.gestionstages.model;

import java.util.ArrayList;
import java.util.Collection;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Entité représentant une entreprise d'accueil.
 * Entité indépendante : n'hérite pas de Utilisateur.
 */
@Entity
@Table(name = "entreprise")
public class Entreprise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 150)
    @Column(name = "raison_sociale", nullable = false, length = 150)
    private String raisonSociale;

    @Size(max = 255)
    @Column(length = 255)
    private String adresse;

    @Email
    @Size(max = 150)
    @Column(length = 150)
    private String email;

    @Size(max = 20)
    @Column(length = 20)
    private String telephone;

    @Size(max = 100)
    @Column(name = "secteur_activite", length = 100)
    private String secteurActivite;

    // Côté inverse de la relation avec Stage (propriétaire : Stage.entreprise)
    @OneToMany(mappedBy = "entreprise", fetch = FetchType.LAZY)
    private Collection<Stage> stages = new ArrayList<Stage>();

    // Constructeur sans argument requis par JPA
    public Entreprise() {
    }

    // Constructeur paramétré
    public Entreprise(String raisonSociale, String adresse, String email,
                       String telephone, String secteurActivite) {
        this.raisonSociale = raisonSociale;
        this.adresse = adresse;
        this.email = email;
        this.telephone = telephone;
        this.secteurActivite = secteurActivite;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRaisonSociale() {
        return raisonSociale;
    }

    public void setRaisonSociale(String raisonSociale) {
        this.raisonSociale = raisonSociale;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getSecteurActivite() {
        return secteurActivite;
    }

    public void setSecteurActivite(String secteurActivite) {
        this.secteurActivite = secteurActivite;
    }

    public Collection<Stage> getStages() {
        return stages;
    }

    @Override
    public String toString() {
        return "Entreprise{" +
                "id=" + id +
                ", raisonSociale='" + raisonSociale + '\'' +
                ", adresse='" + adresse + '\'' +
                ", email='" + email + '\'' +
                ", telephone='" + telephone + '\'' +
                ", secteurActivite='" + secteurActivite + '\'' +
                '}';
    }
}
