// Petits outils d'affichage partagés par toutes les vues.
import { api, ErreurApi } from './api.js';

/*
 * Crée un élément HTML. Les textes passent par des nœuds texte, jamais par innerHTML :
 * une donnée saisie par un utilisateur ne peut donc pas injecter de code dans la page.
 */
export function h(balise, attributs = {}, ...enfants) {
    const element = document.createElement(balise);
    for (const [nom, valeur] of Object.entries(attributs || {})) {
        if (valeur === null || valeur === undefined || valeur === false) {
            continue;
        }
        if (nom.startsWith('on')) {
            element.addEventListener(nom.substring(2), valeur);
        } else {
            element.setAttribute(nom, valeur === true ? '' : valeur);
        }
    }
    // Les listes imbriquées sont aplaties et les valeurs vides (condition && élément) ignorées
    element.append(...enfants.flat(Infinity)
        .filter((enfant) => enfant !== null && enfant !== undefined && enfant !== false));
    return element;
}

// ===== Libellés et dates =====

const LIBELLES = {
    EN_ATTENTE: 'En attente', EN_COURS: 'En cours', TERMINE: 'Terminé', ANNULE: 'Annulé',
    A_FAIRE: 'À faire', VALIDEE: 'Validée', A_CORRIGER: 'À corriger',
    PLANIFIEE: 'Planifiée', REALISEE: 'Réalisée', ANNULEE: 'Annulée',
    INITIATION: 'Initiation', PERFECTIONNEMENT: 'Perfectionnement', PFE: 'PFE',
    ADMINISTRATEUR: 'Administrateur', ENSEIGNANT: 'Enseignant', ETUDIANT: 'Étudiant'
};

export const libelle = (code) => LIBELLES[code] || code;
export const statut = (code) => h('span', { class: 'statut statut-' + code.toLowerCase() }, libelle(code));

export function date(texte) {
    return texte ? new Date(texte + 'T00:00').toLocaleDateString('fr-FR',
        { day: 'numeric', month: 'short', year: 'numeric' }) : '—';
}

export function dateHeure(texte) {
    return texte ? new Date(texte).toLocaleString('fr-FR',
        { day: 'numeric', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit' }) : '—';
}

// ===== Messages =====

export function notifier(message, type = 'succes') {
    const element = h('div', { class: 'notification ' + type }, message);
    document.getElementById('notifications').append(element);
    setTimeout(() => element.remove(), type === 'erreur' ? 7000 : 3500);
}

// Exécute une action, affiche son résultat et empêche le double clic sur le bouton
export async function executer(bouton, action, messageSucces) {
    bouton.disabled = true;
    try {
        await action();
        if (messageSucces) {
            notifier(messageSucces);
        }
    } catch (erreur) {
        notifier(erreur.message, 'erreur');
    } finally {
        bouton.disabled = false;
    }
}

export function bouton(texte, action, classe = '') {
    return h('button', { type: 'button', class: 'bouton ' + classe, onclick: (e) => action(e.currentTarget) }, texte);
}

export const vide = (texte) => h('p', { class: 'vide' }, texte);

export function entete(titre, ...actions) {
    return h('header', { class: 'entete' }, h('h1', {}, titre), h('div', { class: 'actions' }, actions));
}

// ===== Fenêtres =====

function ouvrirFenetre(contenu) {
    const fenetre = h('dialog', {}, contenu);
    fenetre.addEventListener('close', () => fenetre.remove());
    document.body.append(fenetre);
    fenetre.showModal();
    return fenetre;
}

export function confirmer(titre, texte, libelleAction, action) {
    const erreur = h('p', { class: 'erreur-formulaire', role: 'alert' });
    const valider = bouton(libelleAction, async (b) => {
        b.disabled = true;
        try {
            await action();
            fenetre.close();
        } catch (e) {
            erreur.textContent = e.message;
            b.disabled = false;
        }
    }, 'danger');
    const fenetre = ouvrirFenetre([
        h('h2', {}, titre), h('p', {}, texte), erreur,
        h('div', { class: 'actions fin' }, bouton('Fermer', () => fenetre.close()), valider)
    ]);
}

/*
 * Ouvre un formulaire décrit par une liste de champs :
 * { nom, libelle, type, valeur, requis, options, aide, max }
 * Les erreurs de validation renvoyées par l'API s'affichent sous le champ concerné.
 */
export function formulaire(titre, champs, libelleAction, envoyer) {
    const erreurGlobale = h('p', { class: 'erreur-formulaire', role: 'alert' });
    const lignes = champs.map((champ) => ligneFormulaire(champ));
    const valider = h('button', { type: 'submit', class: 'bouton principal' }, libelleAction);

    async function soumettre(evenement) {
        evenement.preventDefault();
        erreurGlobale.textContent = '';
        lignes.forEach((ligne) => ligne.afficherErreur(''));
        valider.disabled = true;
        try {
            const donnees = {};
            lignes.forEach((ligne) => { donnees[ligne.nom] = ligne.lire(); });
            await envoyer(donnees);
            fenetre.close();
        } catch (erreur) {
            const nonAffichees = [];
            for (const [nom, message] of Object.entries(erreur instanceof ErreurApi ? erreur.champs : {})) {
                const ligne = lignes.find((l) => l.nom === nom);
                if (ligne) {
                    ligne.afficherErreur(message);
                } else {
                    nonAffichees.push(nom + ' ' + message);
                }
            }
            erreurGlobale.textContent = [erreur.message, ...nonAffichees].join(' : ');
        } finally {
            valider.disabled = false;
        }
    }

    const fenetre = ouvrirFenetre(h('form', { onsubmit: soumettre },
        h('h2', {}, titre), lignes.map((ligne) => ligne.element), erreurGlobale,
        h('div', { class: 'actions fin' }, bouton('Fermer', () => fenetre.close()), valider)));
}

export function ligneFormulaire(champ) {
    const id = 'champ-' + champ.nom;
    const communs = { id, name: champ.nom, required: champ.requis, 'aria-describedby': id + '-erreur' };
    let saisie;
    if (champ.type === 'select') {
        saisie = h('select', communs, champ.options.map((option) =>
            h('option', { value: option.valeur, selected: String(option.valeur) === String(champ.valeur ?? '') },
                option.texte)));
    } else if (champ.type === 'textarea') {
        saisie = h('textarea', { ...communs, rows: 4 }, champ.valeur ?? '');
    } else {
        saisie = h('input', { ...communs, type: champ.type || 'text', value: champ.valeur ?? '',
            maxlength: champ.max, min: champ.minimum, max: champ.maximum, autocomplete: champ.autocomplete || 'off' });
    }
    const erreur = h('span', { class: 'erreur-champ', id: id + '-erreur' });
    return {
        nom: champ.nom,
        element: h('div', { class: 'champ' },
            h('label', { for: id }, champ.libelle, champ.requis ? '' : h('small', {}, ' (facultatif)')),
            saisie, champ.aide && h('small', {}, champ.aide), erreur),
        // Un champ laissé vide est envoyé à null
        lire: () => (saisie.value.trim() === '' ? null : saisie.value),
        afficherErreur: (message) => {
            erreur.textContent = message;
            saisie.toggleAttribute('aria-invalid', message !== '');
        }
    };
}

// ===== Tableaux paginés =====

export function tableau(colonnes, lignes) {
    return h('div', { class: 'cadre-tableau' }, h('table', {},
        h('thead', {}, h('tr', {}, colonnes.map((c) => h('th', { scope: 'col' }, c.titre)))),
        h('tbody', {}, lignes.map((ligne) => h('tr', {}, colonnes.map((c) =>
            h('td', { 'data-titre': c.titre, class: c.classe }, c.valeur(ligne) ?? '—')))))));
}

/*
 * Liste paginée côté serveur. "parametres" est relu à chaque chargement (filtres).
 * Un numéro de demande évite qu'une réponse lente remplace une réponse plus récente.
 */
export function listePaginee(chemin, colonnes, messageVide, parametres = () => ({})) {
    const zone = h('div', { class: 'liste' });
    let page = 0;
    let demande = 0;

    async function charger(nouvellePage = page) {
        page = nouvellePage;
        const numero = ++demande;
        try {
            const resultat = await api.get(chemin, { ...parametres(), page, taille: 10 });
            if (numero !== demande) {
                return;
            }
            // La dernière ligne d'une page vient d'être supprimée : on revient à la page précédente
            if (resultat.contenu.length === 0 && page > 0) {
                return charger(page - 1);
            }
            zone.replaceChildren(
                resultat.contenu.length ? tableau(colonnes, resultat.contenu) : vide(messageVide),
                pagination(resultat));
        } catch (erreur) {
            if (numero === demande) {
                zone.replaceChildren(h('p', { class: 'erreur-formulaire', role: 'alert' }, erreur.message));
            }
        }
    }

    function pagination(resultat) {
        if (resultat.totalPages <= 1) {
            return h('p', { class: 'total' }, resultat.totalElements + ' résultat(s)');
        }
        const precedent = bouton('Précédent', () => charger(page - 1));
        const suivant = bouton('Suivant', () => charger(page + 1));
        precedent.disabled = page === 0;
        suivant.disabled = page >= resultat.totalPages - 1;
        return h('nav', { class: 'pagination', 'aria-label': 'Pagination' }, precedent,
            h('span', {}, `Page ${page + 1} sur ${resultat.totalPages} (${resultat.totalElements} résultats)`), suivant);
    }

    charger();
    return { element: zone, charger };
}

// Champ de recherche : attend une courte pause dans la frappe avant d'appeler l'API
export function champRecherche(libelleChamp, rechercher) {
    let minuterie;
    return h('input', {
        type: 'search', placeholder: libelleChamp, 'aria-label': libelleChamp,
        oninput: (e) => {
            const texte = e.target.value.trim();
            clearTimeout(minuterie);
            minuterie = setTimeout(() => rechercher(texte), 300);
        }
    });
}

export function filtre(libelleChamp, options, changer) {
    return h('select', { 'aria-label': libelleChamp, onchange: (e) => changer(e.target.value) },
        options.map((o) => h('option', { value: o.valeur }, o.texte)));
}

export const options = (codes) => codes.map((code) => ({ valeur: code, texte: libelle(code) }));
