package tn.iit.gestionstages.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Entité centrale représentant un stage réalisé par un étudiant
 * dans une entreprise, encadré éventuellement par un enseignant.
 */
@Entity
@Table(name = "stage")
public class Stage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 255)
    @Column(nullable = false, length = 255)
    private String sujet;

    @Column(columnDefinition = "TEXT")
    private String description;

    @NotNull
    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @NotNull
    @Column(name = "date_fin", nullable = false)
    private LocalDate dateFin;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "type_stage", nullable = false, length = 30)
    private TypeStage typeStage;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatutStage statut = StatutStage.EN_ATTENTE;

    // Contrôle des écritures simultanées (verrouillage optimiste).
    // La valeur par défaut 0 permet d'ajouter la colonne sur des lignes déjà existantes.
    @Version
    @Column(name = "version", nullable = false, columnDefinition = "bigint default 0")
    private long version;

    // Relation propriétaire : chaque stage appartient à un seul étudiant
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "etudiant_id", nullable = false)
    private Etudiant etudiant;

    // Relation propriétaire : l'enseignant encadrant est facultatif
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "enseignant_id", nullable = true)
    private Enseignant enseignant;

    // Relation propriétaire : chaque stage est réalisé dans une seule entreprise
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "entreprise_id", nullable = false)
    private Entreprise entreprise;

    // Côtés inverses des relations de suivi pédagogique (propriétaires : Reunion.stage, Avancement.stage, Livrable.stage, Observation.stage, Etape.stage)
    @OneToMany(mappedBy = "stage", fetch = FetchType.LAZY)
    private Collection<Reunion> reunions = new ArrayList<Reunion>();

    @OneToMany(mappedBy = "stage", fetch = FetchType.LAZY)
    private Collection<Avancement> avancements = new ArrayList<Avancement>();

    @OneToMany(mappedBy = "stage", fetch = FetchType.LAZY)
    private Collection<Livrable> livrables = new ArrayList<Livrable>();

    @OneToMany(mappedBy = "stage", fetch = FetchType.LAZY)
    private Collection<Observation> observations = new ArrayList<Observation>();

    @OneToMany(mappedBy = "stage", fetch = FetchType.LAZY)
    private Collection<Etape> etapes = new ArrayList<Etape>();

    // Constructeur sans argument requis par JPA
    public Stage() {
    }

    // Constructeur paramétré : statut initialisé automatiquement à EN_ATTENTE
    public Stage(String sujet, String description, LocalDate dateDebut, LocalDate dateFin,
                 TypeStage typeStage, Etudiant etudiant, Entreprise entreprise) {
        this.sujet = sujet;
        this.description = description;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.typeStage = typeStage;
        this.etudiant = etudiant;
        this.entreprise = entreprise;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public long getVersion() {
        return version;
    }

    public String getSujet() {
        return sujet;
    }

    public void setSujet(String sujet) {
        this.sujet = sujet;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public TypeStage getTypeStage() {
        return typeStage;
    }

    public void setTypeStage(TypeStage typeStage) {
        this.typeStage = typeStage;
    }

    public StatutStage getStatut() {
        return statut;
    }

    public void setStatut(StatutStage statut) {
        this.statut = statut;
    }

    public Etudiant getEtudiant() {
        return etudiant;
    }

    public void setEtudiant(Etudiant etudiant) {
        this.etudiant = etudiant;
    }

    public Enseignant getEnseignant() {
        return enseignant;
    }

    public void setEnseignant(Enseignant enseignant) {
        this.enseignant = enseignant;
    }

    public Entreprise getEntreprise() {
        return entreprise;
    }

    public void setEntreprise(Entreprise entreprise) {
        this.entreprise = entreprise;
    }

    public Collection<Reunion> getReunions() {
        return reunions;
    }

    public Collection<Avancement> getAvancements() {
        return avancements;
    }

    public Collection<Livrable> getLivrables() {
        return livrables;
    }

    public Collection<Observation> getObservations() {
        return observations;
    }

    public Collection<Etape> getEtapes() {
        return etapes;
    }

    @Override
    public String toString() {
        return "Stage{" +
                "id=" + id +
                ", sujet='" + sujet + '\'' +
                ", dateDebut=" + dateDebut +
                ", dateFin=" + dateFin +
                ", typeStage=" + typeStage +
                ", statut=" + statut +
                '}';
    }
}
