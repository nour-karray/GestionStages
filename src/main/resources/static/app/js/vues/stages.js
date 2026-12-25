import { api } from '../api.js';
import { h, bouton, champRecherche, date, entete, filtre, formulaire, listePaginee, notifier, options, statut, libelle }
    from '../ui.js';

const CRITERES = [
    { valeur: 'sujet', texte: 'Sujet' }, { valeur: 'nomEtudiant', texte: 'Nom de l\'étudiant' },
    { valeur: 'matricule', texte: 'Matricule' }, { valeur: 'entreprise', texte: 'Entreprise' },
    { valeur: 'nomEnseignant', texte: 'Nom de l\'encadrant' }
];

export const COLONNES_STAGE = {
    sujet: { titre: 'Sujet', valeur: (s) => h('a', { href: '#/stages/' + s.id }, s.sujet) },
    etudiant: { titre: 'Étudiant', valeur: (s) => s.etudiant.libelle },
    entreprise: { titre: 'Entreprise', valeur: (s) => s.entreprise.libelle },
    encadrant: { titre: 'Encadrant', valeur: (s) => s.enseignant?.libelle ?? h('em', {}, 'À affecter') },
    type: { titre: 'Type', valeur: (s) => libelle(s.typeStage) },
    periode: { titre: 'Période', valeur: (s) => `${date(s.dateDebut)} – ${date(s.dateFin)}` },
    statut: { titre: 'Statut', valeur: (s) => statut(s.statut) }
};

// Liste de l'administrateur. L'API applique un seul filtre à la fois : la recherche est prioritaire.
export function vueStages() {
    let motCle = '';
    let critere = 'sujet';
    let choix = '';
    const parametres = () => {
        if (motCle) {
            return { mc: motCle, critere };
        }
        const [nom, valeur] = choix.split('=');
        return choix ? { [nom]: valeur } : {};
    };
    const c = COLONNES_STAGE;
    const liste = listePaginee('/stages', [c.sujet, c.etudiant, c.entreprise, c.encadrant, c.periode, c.statut],
        'Aucun stage ne correspond.', parametres);

    const choixFiltre = filtre('Filtrer les stages', [
        { valeur: '', texte: 'Tous les stages' },
        { valeur: 'sansEncadrant=true', texte: 'Sans encadrant' },
        ...options(['EN_ATTENTE', 'EN_COURS', 'TERMINE', 'ANNULE'])
            .map((o) => ({ valeur: 'statut=' + o.valeur, texte: 'Statut : ' + o.texte })),
        ...options(['INITIATION', 'PERFECTIONNEMENT', 'PFE'])
            .map((o) => ({ valeur: 'type=' + o.valeur, texte: 'Type : ' + o.texte }))
    ], (valeur) => {
        choix = valeur;
        motCle = '';
        recherche.value = '';
        liste.charger(0);
    });
    const recherche = champRecherche('Rechercher un stage', (texte) => {
        motCle = texte;
        choix = '';
        choixFiltre.value = '';
        liste.charger(0);
    });

    return [
        entete('Stages', bouton('Créer un stage', () => editerStage(null, (cree) => {
            location.hash = '#/stages/' + cree.id;
        }), 'principal')),
        h('div', { class: 'filtres' },
            filtre('Chercher dans', CRITERES, (valeur) => {
                critere = valeur;
                if (motCle) {
                    liste.charger(0);
                }
            }),
            recherche, choixFiltre),
        liste.element
    ];
}

// Formulaire partagé avec la page de détail
export async function editerStage(stage, termine) {
    try {
        const entreprises = await api.tout('/entreprises');
        // L'étudiant est choisi à la création uniquement ; un compte désactivé serait refusé par l'API
        const etudiants = stage ? [] : (await api.tout('/etudiants')).filter((e) => e.actif);
        const champs = [
            { nom: 'sujet', libelle: 'Sujet', requis: true, max: 255, valeur: stage?.sujet },
            { nom: 'description', libelle: 'Description', type: 'textarea', valeur: stage?.description },
            !stage && { nom: 'etudiantId', libelle: 'Étudiant', type: 'select', requis: true, options: [
                { valeur: '', texte: 'Choisir…' },
                ...etudiants.map((e) => ({ valeur: e.id, texte: `${e.prenom} ${e.nom} (${e.matricule})` }))] },
            { nom: 'entrepriseId', libelle: 'Entreprise', type: 'select', requis: true, valeur: stage?.entreprise.id,
                options: [{ valeur: '', texte: 'Choisir…' },
                    ...entreprises.map((e) => ({ valeur: e.id, texte: e.raisonSociale }))] },
            { nom: 'typeStage', libelle: 'Type', type: 'select', requis: true, valeur: stage?.typeStage ?? 'PFE',
                options: options(['INITIATION', 'PERFECTIONNEMENT', 'PFE']) },
            { nom: 'dateDebut', libelle: 'Date de début', type: 'date', requis: true, valeur: stage?.dateDebut },
            { nom: 'dateFin', libelle: 'Date de fin', type: 'date', requis: true, valeur: stage?.dateFin }
        ].filter(Boolean);
        formulaire(stage ? 'Modifier le stage' : 'Créer un stage', champs, 'Enregistrer', async (donnees) => {
            const resultat = stage ? await api.put('/stages/' + stage.id, donnees) : await api.post('/stages', donnees);
            notifier(stage ? 'Stage modifié' : 'Stage créé');
            termine(resultat);
        });
    } catch (erreur) {
        notifier(erreur.message, 'erreur');
    }
}
