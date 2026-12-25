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
import jakarta.validation.constraints.Size;

/**
 * Entité représentant un livrable fourni par l'étudiant dans le
 * cadre de son stage (description et/ou lien externe).
 */
@Entity
@Table(name = "livrable")
public class Livrable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 200)
    @Column(nullable = false, length = 200)
    private String titre;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Size(max = 2048)
    @Column(length = 2048)
    private String lien;

    @Column(name = "date_depot", nullable = false, updatable = false)
    private LocalDateTime dateDepot;

    // Relation propriétaire : chaque livrable appartient à un seul stage
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;

    // Relation propriétaire facultative : l'étape concernée, si précisée
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "etape_id", nullable = true)
    private Etape etape;

    // Constructeur sans argument requis par JPA
    public Livrable() {
    }

    // Constructeur paramétré : etape peut être null (livrable général)
    public Livrable(String titre, String description, String lien, Stage stage, Etape etape) {
        this.titre = titre;
        this.description = description;
        this.lien = lien;
        this.stage = stage;
        this.etape = etape;
    }

    // Génère automatiquement la date de dépôt lors de l'insertion
    @PrePersist
    protected void initialiserDateDepot() {
        this.dateDepot = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLien() {
        return lien;
    }

    public void setLien(String lien) {
        this.lien = lien;
    }

    public LocalDateTime getDateDepot() {
        return dateDepot;
    }

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public Etape getEtape() {
        return etape;
    }

    public void setEtape(Etape etape) {
        this.etape = etape;
    }

    @Override
    public String toString() {
        return "Livrable{" +
                "id=" + id +
                ", titre='" + titre + '\'' +
                ", lien='" + lien + '\'' +
                ", dateDepot=" + dateDepot +
                '}';
    }
}
