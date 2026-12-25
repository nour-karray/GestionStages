package tn.iit.gestionstages.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;

/**
 * Entité représentant un administrateur de l'application.
 * Hérite de Utilisateur via la stratégie JOINED.
 */
@Entity
@Table(name = "administrateur")
public class Administrateur extends Utilisateur {

    @Size(max = 100)
    @Column(length = 100)
    private String fonction;

    // Constructeur sans argument requis par JPA
    public Administrateur() {
        super();
    }

    // Constructeur paramétré : attributs hérités puis attribut spécifique
    public Administrateur(String nom, String prenom, String email, String motDePasse, String fonction) {
        super(nom, prenom, email, motDePasse);
        this.fonction = fonction;
    }

    public String getFonction() {
        return fonction;
    }

    public void setFonction(String fonction) {
        this.fonction = fonction;
    }

    @Override
    public String toString() {
        return "Administrateur{" +
                "id=" + getId() +
                ", nom='" + getNom() + '\'' +
                ", prenom='" + getPrenom() + '\'' +
                ", email='" + getEmail() + '\'' +
                ", fonction='" + fonction + '\'' +
                '}';
    }
}
