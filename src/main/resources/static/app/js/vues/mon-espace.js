// Pages de l'enseignant et de l'étudiant : l'API /moi ne renvoie que leurs propres données.
import { h, dateHeure, entete, filtre, listePaginee, options, statut } from '../ui.js';
import { COLONNES_STAGE } from './stages.js';

export function vueMesStages(utilisateur) {
    const enseignant = utilisateur.role === 'ENSEIGNANT';
    const c = COLONNES_STAGE;
    let choix = '';
    const liste = listePaginee('/moi/stages',
        [c.sujet, enseignant ? c.etudiant : c.encadrant, c.entreprise, c.type, c.periode, c.statut],
        enseignant ? 'Aucun stage ne vous est affecté pour ce filtre.' : 'Vous n\'avez pas de stage pour ce filtre.',
        () => ({ statut: choix }));
    return [
        entete(enseignant ? 'Stages encadrés' : 'Mes stages'),
        h('div', { class: 'filtres' }, filtre('Filtrer par statut',
            [{ valeur: '', texte: 'Tous les statuts' }, ...options(['EN_ATTENTE', 'EN_COURS', 'TERMINE', 'ANNULE'])],
            (valeur) => {
                choix = valeur;
                liste.charger(0);
            })),
        liste.element
    ];
}

export function vueMesEtudiants() {
    return [entete('Mes étudiants'), listePaginee('/moi/etudiants', [
        { titre: 'Matricule', valeur: (e) => e.matricule },
        { titre: 'Nom', valeur: (e) => `${e.prenom} ${e.nom}` },
        { titre: 'Email', valeur: (e) => h('a', { href: 'mailto:' + e.email }, e.email) },
        { titre: 'Spécialité', valeur: (e) => e.specialite },
        { titre: 'Niveau', valeur: (e) => e.niveau }
    ], 'Aucun étudiant ne vous est affecté.').element];
}

export function vueMesReunions() {
    return [entete('Réunions'), listePaginee('/moi/reunions', [
        { titre: 'Date', valeur: (r) => dateHeure(r.dateHeure) },
        { titre: 'Objet', valeur: (r) => r.objet },
        { titre: 'Étudiant', valeur: (r) => r.etudiant.libelle },
        { titre: 'Stage', valeur: (r) => h('a', { href: '#/stages/' + r.stageId }, r.sujetStage) },
        { titre: 'Lieu', valeur: (r) => r.lieu },
        { titre: 'Statut', valeur: (r) => statut(r.statut) }
    ], 'Aucune réunion. Ouvrez un stage pour en planifier une.').element];
}
