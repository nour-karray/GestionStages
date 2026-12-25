// Détail d'un stage : informations, progression et suivi pédagogique, selon le rôle.
import { api } from '../api.js';
import { h, bouton, confirmer, date, dateHeure, entete, executer, formulaire, libelle, notifier, statut, vide }
    from '../ui.js';
import { editerStage } from './stages.js';

export async function vueStage(id, utilisateur) {
    const zone = h('div', { class: 'stage' });

    // Tout est relu après chaque action : l'écran reflète toujours l'état réel de la base
    async function charger() {
        const [stage, progression, etapes, reunions, avancements, livrables, observations] = await Promise.all([
            api.get(`/stages/${id}`),
            api.get(`/stages/${id}/progression`),
            api.tout(`/stages/${id}/etapes`),
            api.tout(`/stages/${id}/reunions`),
            api.tout(`/stages/${id}/avancements`),
            api.tout(`/stages/${id}/livrables`),
            api.tout(`/stages/${id}/observations`)
        ]);
        const contexte = {
            stage, etapes, charger,
            admin: utilisateur.role === 'ADMINISTRATEUR',
            encadrant: utilisateur.role === 'ENSEIGNANT',
            etudiant: utilisateur.role === 'ETUDIANT',
            enCours: stage.statut === 'EN_COURS',
            ouvert: stage.statut === 'EN_COURS' || stage.statut === 'EN_ATTENTE'
        };
        zone.replaceChildren(
            entete(stage.sujet, contexte.admin && contexte.ouvert ? actionsAdmin(contexte) : []),
            fiche(stage, progression),
            h('div', { class: 'deux-colonnes suivi' },
                sectionEtapes(contexte),
                h('div', {},
                    sectionReunions(contexte, reunions),
                    sectionObservations(contexte, observations))),
            h('div', { class: 'deux-colonnes' },
                sectionAvancements(contexte, avancements),
                sectionLivrables(contexte, livrables)));
    }

    await charger();
    return zone;
}

// Envoie une saisie puis recharge le stage
const enregistrer = (c, appel, message) => async (donnees) => {
    await appel(donnees);
    notifier(message);
    await c.charger();
};

const agir = (c, appel, message) => (b) => executer(b, async () => {
    await appel();
    await c.charger();
}, message);

function section(titre, action, ...contenu) {
    return h('section', { class: 'panneau' }, h('div', { class: 'titre-panneau' }, h('h2', {}, titre), action || ''), contenu);
}

function fiche(stage, progression) {
    const info = (nom, valeur) => h('div', {}, h('dt', {}, nom), h('dd', {}, valeur));
    const jauge = (nom, valeur) => h('div', {}, h('label', {}, `${nom} : ${Math.round(valeur)} %`,
        h('progress', { max: 100, value: valeur })));
    return h('section', { class: 'panneau fiche' },
        h('dl', {},
            info('Statut', statut(stage.statut)),
            info('Étudiant', stage.etudiant.libelle),
            info('Encadrant', stage.enseignant?.libelle ?? 'À affecter'),
            info('Entreprise', stage.entreprise.libelle),
            info('Type', libelle(stage.typeStage)),
            info('Période', `${date(stage.dateDebut)} – ${date(stage.dateFin)}`)),
        stage.description && h('p', { class: 'texte' }, stage.description),
        h('div', { class: 'jauges' },
            jauge('Avancement déclaré', progression.avancementDeclare),
            jauge('Étapes validées', progression.etapesValidees)));
}

// ===== Administrateur =====

function actionsAdmin(c) {
    const { stage } = c;
    const changer = (code) => () => api.patch(`/stages/${stage.id}/statut`, { statut: code });
    return [
        bouton('Modifier', () => editerStage(stage, c.charger)),
        bouton(stage.enseignant ? 'Changer l\'encadrant' : 'Affecter un encadrant', () => affecter(c),
            stage.enseignant ? '' : 'principal'),
        stage.statut === 'EN_ATTENTE' && stage.enseignant &&
            bouton('Démarrer', agir(c, changer('EN_COURS'), 'Stage démarré'), 'principal'),
        c.enCours && bouton('Terminer', () => confirmer('Terminer ce stage ?',
            'Le stage ne sera plus modifiable et ses réunions planifiées seront annulées.', 'Terminer',
            async () => { await changer('TERMINE')(); await c.charger(); })),
        bouton('Annuler le stage', () => confirmer('Annuler ce stage ?',
            'Le stage ne sera plus modifiable. Son historique est conservé.', 'Annuler le stage',
            async () => { await changer('ANNULE')(); await c.charger(); }), 'danger')
    ];
}

async function affecter(c) {
    try {
        const enseignants = (await api.tout('/enseignants', { actifs: true }))
            .filter((e) => e.id !== c.stage.enseignant?.id);
        formulaire('Affecter un encadrant', [{
            nom: 'enseignantId', libelle: 'Enseignant', type: 'select', requis: true,
            options: [{ valeur: '', texte: 'Choisir…' },
                ...enseignants.map((e) => ({ valeur: e.id, texte: `${e.prenom} ${e.nom} (${e.departement})` }))]
        }], 'Affecter', enregistrer(c, (d) => api.put(`/stages/${c.stage.id}/encadrant`, d), 'Encadrant affecté'));
    } catch (erreur) {
        notifier(erreur.message, 'erreur');
    }
}

// ===== Étapes =====

function sectionEtapes(c) {
    const champs = (e) => [
        { nom: 'titre', libelle: 'Titre', requis: true, max: 200, valeur: e?.titre },
        { nom: 'description', libelle: 'Description', type: 'textarea', valeur: e?.description },
        { nom: 'dateEcheance', libelle: 'Échéance', type: 'date', valeur: e?.dateEcheance,
            minimum: c.stage.dateDebut, maximum: c.stage.dateFin }
    ];
    const ajouter = c.encadrant && c.ouvert && bouton('Ajouter une étape', () => formulaire('Ajouter une étape', champs(),
        'Ajouter', enregistrer(c, (d) => api.post(`/stages/${c.stage.id}/etapes`, d), 'Étape ajoutée')));

    const actions = (e) => h('div', { class: 'actions' },
        c.etudiant && c.enCours && ['A_FAIRE', 'A_CORRIGER'].includes(e.statut) &&
            bouton(e.statut === 'A_FAIRE' ? 'Commencer' : 'Reprendre',
                agir(c, () => api.post(`/etapes/${e.id}/debut`), 'Étape commencée'), 'principal'),
        c.etudiant && c.enCours && e.statut === 'EN_COURS' &&
            bouton('Soumettre', agir(c, () => api.post(`/etapes/${e.id}/soumission`), 'Étape soumise à l\'encadrant'),
                'principal'),
        c.encadrant && c.enCours && e.statut === 'EN_ATTENTE' && [
            bouton('Valider', agir(c, () => api.post(`/etapes/${e.id}/validation`), 'Étape validée'), 'principal'),
            bouton('Demander une correction', () => formulaire('Demander une correction', champsObservation(),
                'Envoyer', enregistrer(c, (d) => api.post(`/etapes/${e.id}/correction`, d), 'Correction demandée')))],
        c.encadrant && c.ouvert && !['EN_ATTENTE', 'VALIDEE'].includes(e.statut) &&
            bouton('Modifier', () => formulaire('Modifier l\'étape', champs(e), 'Enregistrer',
                enregistrer(c, (d) => api.put(`/etapes/${e.id}`, d), 'Étape modifiée'))));

    return section('Étapes', ajouter, c.etapes.length
        ? h('ol', { class: 'fil' }, c.etapes.map((e) => h('li', { class: 'fil-' + e.statut.toLowerCase() },
            h('h3', {}, e.titre), statut(e.statut),
            h('p', { class: 'meta' }, e.statut === 'VALIDEE'
                ? `Validée le ${dateHeure(e.dateValidation)} par ${e.validePar?.libelle ?? '—'}`
                : `Échéance : ${date(e.dateEcheance)}`),
            e.description && h('p', { class: 'texte' }, e.description), actions(e))))
        : vide('L\'encadrant n\'a pas encore défini d\'étape.'));
}

// ===== Réunions =====

function sectionReunions(c, reunions) {
    const champs = (r) => [
        { nom: 'objet', libelle: 'Objet', requis: true, max: 200, valeur: r?.objet },
        { nom: 'dateHeure', libelle: 'Date et heure', type: 'datetime-local', requis: true,
            valeur: r?.dateHeure.substring(0, 16) },
        { nom: 'lieu', libelle: 'Lieu ou lien', max: 500, valeur: r?.lieu }
    ];
    const planifier = c.encadrant && c.ouvert && bouton('Planifier', () => formulaire('Planifier une réunion', champs(),
        'Planifier', enregistrer(c, (d) => api.post(`/stages/${c.stage.id}/reunions`, d), 'Réunion planifiée')));

    const actions = (r) => c.encadrant && c.ouvert && r.statut === 'PLANIFIEE' && h('div', { class: 'actions' },
        bouton('Compte rendu', () => formulaire('Compte rendu de la réunion',
            [{ nom: 'compteRendu', libelle: 'Compte rendu', type: 'textarea', requis: true,
                aide: 'La réunion passera au statut « Réalisée ».' }],
            'Enregistrer', enregistrer(c, (d) => api.post(`/reunions/${r.id}/compte-rendu`, d), 'Compte rendu enregistré'))),
        bouton('Modifier', () => formulaire('Modifier la réunion', champs(r), 'Enregistrer',
            enregistrer(c, (d) => api.put(`/reunions/${r.id}`, d), 'Réunion modifiée'))),
        bouton('Annuler', () => confirmer('Annuler cette réunion ?', 'Elle restera visible dans l\'historique.',
            'Annuler la réunion', async () => {
                await api.post(`/reunions/${r.id}/annulation`);
                await c.charger();
            }), 'danger'));

    return section('Réunions', planifier, reunions.length
        ? h('ul', { class: 'entrees' }, reunions.map((r) => h('li', {},
            h('h3', {}, r.objet), statut(r.statut),
            h('p', { class: 'meta' }, [dateHeure(r.dateHeure), r.lieu].filter(Boolean).join(', ')),
            r.compteRendu && h('p', { class: 'texte' }, r.compteRendu), actions(r))))
        : vide('Aucune réunion.'));
}

// ===== Observations =====

const champsObservation = () => [
    { nom: 'commentaire', libelle: 'Commentaire', type: 'textarea', requis: true },
    { nom: 'recommandation', libelle: 'Recommandation', type: 'textarea' }
];

const champEtape = (c) => ({
    nom: 'etapeId', libelle: 'Étape concernée', type: 'select',
    options: [{ valeur: '', texte: 'Stage en général' }, ...c.etapes.map((e) => ({ valeur: e.id, texte: e.titre }))]
});

function sectionObservations(c, observations) {
    const ajouter = c.encadrant && c.enCours && bouton('Ajouter', () => formulaire('Ajouter une observation',
        [...champsObservation(), champEtape(c)], 'Ajouter',
        enregistrer(c, (d) => api.post(`/stages/${c.stage.id}/observations`, d), 'Observation ajoutée')));
    return section('Observations de l\'encadrant', ajouter, observations.length
        ? h('ul', { class: 'entrees' }, observations.map((o) => h('li', {},
            h('p', { class: 'texte' }, o.commentaire),
            o.recommandation && h('p', { class: 'texte recommandation' }, h('strong', {}, 'Recommandation : '), o.recommandation),
            h('p', { class: 'meta' }, [o.auteur.libelle, dateHeure(o.dateCreation), o.etape?.libelle]
                .filter(Boolean).join(', ')))))
        : vide('Aucune observation.'));
}

// ===== Avancement et livrables =====

function sectionAvancements(c, avancements) {
    const declarer = c.etudiant && c.enCours && bouton('Déclarer', () => formulaire('Déclarer mon avancement', [
        { nom: 'pourcentage', libelle: 'Pourcentage global', type: 'number', requis: true, minimum: 0, maximum: 100,
            valeur: avancements[0]?.pourcentage },
        { nom: 'description', libelle: 'Travail réalisé', type: 'textarea', requis: true }
    ], 'Déclarer', enregistrer(c, (d) => api.post(`/stages/${c.stage.id}/avancements`, d), 'Avancement déclaré')));
    return section('Avancement déclaré', declarer, avancements.length
        ? h('ul', { class: 'entrees' }, avancements.map((a) => h('li', {},
            h('h3', {}, a.pourcentage + ' %'), h('p', { class: 'texte' }, a.description),
            h('p', { class: 'meta' }, dateHeure(a.dateDeclaration)))))
        : vide('Aucune déclaration.'));
}

function sectionLivrables(c, livrables) {
    const deposer = c.etudiant && c.enCours && bouton('Déposer', () => formulaire('Déposer un livrable', [
        { nom: 'titre', libelle: 'Titre', requis: true, max: 200 },
        { nom: 'lien', libelle: 'Lien', type: 'url', max: 2048, aide: 'Adresse en http ou https' },
        { nom: 'description', libelle: 'Description', type: 'textarea', aide: 'Un lien ou une description est nécessaire.' },
        champEtape(c)
    ], 'Déposer', enregistrer(c, (d) => api.post(`/stages/${c.stage.id}/livrables`, d), 'Livrable déposé')));
    return section('Livrables', deposer, livrables.length
        ? h('ul', { class: 'entrees' }, livrables.map((l) => h('li', {},
            h('h3', {}, l.lien ? h('a', { href: l.lien, target: '_blank', rel: 'noopener noreferrer' }, l.titre) : l.titre),
            l.description && h('p', { class: 'texte' }, l.description),
            h('p', { class: 'meta' }, [dateHeure(l.dateDepot), l.etape?.libelle].filter(Boolean).join(', ')))))
        : vide('Aucun livrable.'));
}
