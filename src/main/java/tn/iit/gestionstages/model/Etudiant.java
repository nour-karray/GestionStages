package tn.iit.gestionstages.model;

import java.util.ArrayList;
import java.util.Collection;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Entité représentant un étudiant.
 * Hérite de Utilisateur via la stratégie JOINED.
 */
@Entity
@Table(name = "etudiant")
public class Etudiant extends Utilisateur {

    @NotBlank
    @Size(max = 30)
    @Column(nullable = false, unique = true, length = 30)
    private String matricule;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String specialite;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String niveau;

    @Size(max = 20)
    @Column(length = 20)
    private String telephone;

    // Côté inverse de la relation avec Stage (propriétaire : Stage.etudiant)
    @OneToMany(mappedBy = "etudiant", fetch = FetchType.LAZY)
    private Collection<Stage> stages = new ArrayList<Stage>();

    // Constructeur sans argument requis par JPA
    public Etudiant() {
        super();
    }

    // Constructeur paramétré : attributs hérités puis attributs spécifiques
    public Etudiant(String nom, String prenom, String email, String motDePasse,
                     String matricule, String specialite, String niveau, String telephone) {
        super(nom, prenom, email, motDePasse);
        this.matricule = matricule;
        this.specialite = specialite;
        this.niveau = niveau;
        this.telephone = telephone;
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public String getSpecialite() {
        return specialite;
    }

    public void setSpecialite(String specialite) {
        this.specialite = specialite;
    }

    public String getNiveau() {
        return niveau;
    }

    public void setNiveau(String niveau) {
        this.niveau = niveau;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public Collection<Stage> getStages() {
        return stages;
    }

    @Override
    public String toString() {
        return "Etudiant{" +
                "id=" + getId() +
                ", nom='" + getNom() + '\'' +
                ", prenom='" + getPrenom() + '\'' +
                ", email='" + getEmail() + '\'' +
                ", matricule='" + matricule + '\'' +
                ", specialite='" + specialite + '\'' +
                ", niveau='" + niveau + '\'' +
                ", telephone='" + telephone + '\'' +
                '}';
    }
}
