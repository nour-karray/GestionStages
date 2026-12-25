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
 * Entité représentant un enseignant encadrant.
 * Hérite de Utilisateur via la stratégie JOINED.
 */
@Entity
@Table(name = "enseignant")
public class Enseignant extends Utilisateur {

    @Size(max = 100)
    @Column(length = 100)
    private String grade;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String departement;

    @Size(max = 20)
    @Column(length = 20)
    private String telephone;

    // Côté inverse de la relation avec Stage (propriétaire : Stage.enseignant)
    @OneToMany(mappedBy = "enseignant", fetch = FetchType.LAZY)
    private Collection<Stage> stages = new ArrayList<Stage>();

    // Constructeur sans argument requis par JPA
    public Enseignant() {
        super();
    }

    // Constructeur paramétré : attributs hérités puis attributs spécifiques
    public Enseignant(String nom, String prenom, String email, String motDePasse,
                       String grade, String departement, String telephone) {
        super(nom, prenom, email, motDePasse);
        this.grade = grade;
        this.departement = departement;
        this.telephone = telephone;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public String getDepartement() {
        return departement;
    }

    public void setDepartement(String departement) {
        this.departement = departement;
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
        return "Enseignant{" +
                "id=" + getId() +
                ", nom='" + getNom() + '\'' +
                ", prenom='" + getPrenom() + '\'' +
                ", email='" + getEmail() + '\'' +
                ", grade='" + grade + '\'' +
                ", departement='" + departement + '\'' +
                ", telephone='" + telephone + '\'' +
                '}';
    }
}
