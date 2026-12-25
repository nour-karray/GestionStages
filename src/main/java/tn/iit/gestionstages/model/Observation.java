package tn.iit.gestionstages.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Entité représentant le retour pédagogique d'un enseignant
 * sur un stage ou sur une étape précise.
 */
@Entity
@Table(name = "observation")
public class Observation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, columnDefinition = "TEXT")
    private String commentaire;

    @Column(columnDefinition = "TEXT")
    private String recommandation;

    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    // Relation propriétaire : chaque observation concerne un seul stage
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;

    // Relation propriétaire : auteur réel de l'observation, conservé
    // même si l'encadrant du stage change par la suite
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "enseignant_id", nullable = false)
    private Enseignant enseignant;

    // Relation propriétaire facultative : l'étape concernée, si précisée
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "etape_id", nullable = true)
    private Etape etape;

    // Constructeur sans argument requis par JPA
    public Observation() {
    }

    // Constructeur paramétré : etape peut être null (observation générale)
    public Observation(String commentaire, String recommandation, Stage stage,
                        Enseignant enseignant, Etape etape) {
        this.commentaire = commentaire;
        this.recommandation = recommandation;
        this.stage = stage;
        this.enseignant = enseignant;
        this.etape = etape;
    }

    // Génère automatiquement la date de création lors de l'insertion
    @PrePersist
    protected void initialiserDateCreation() {
        this.dateCreation = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }

    public String getRecommandation() {
        return recommandation;
    }

    public void setRecommandation(String recommandation) {
        this.recommandation = recommandation;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public Enseignant getEnseignant() {
        return enseignant;
    }

    public void setEnseignant(Enseignant enseignant) {
        this.enseignant = enseignant;
    }

    public Etape getEtape() {
        return etape;
    }

    public void setEtape(Etape etape) {
        this.etape = etape;
    }

    @Override
    public String toString() {
        return "Observation{" +
                "id=" + id +
                ", dateCreation=" + dateCreation +
                '}';
    }
}
