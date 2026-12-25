// Point d'entrée : session, menu et navigation par l'ancre de l'adresse (#/stages/3).
import { api } from './api.js';
import { h, bouton, libelle, notifier } from './ui.js';
import { vueConnexion } from './vues/connexion.js';
import { vueTableauDeBord } from './vues/tableau-de-bord.js';
import { vueEtudiants, vueEnseignants, vueEntreprises } from './vues/gestion.js';
import { vueStages } from './vues/stages.js';
import { vueMesStages, vueMesEtudiants, vueMesReunions } from './vues/mon-espace.js';
import { vueStage } from './vues/stage.js';

const racine = document.getElementById('application');
let utilisateur = null;

// Pages de chaque rôle. L'API vérifie aussi les droits : masquer un lien n'est pas une sécurité.
const PAGES = {
    ADMINISTRATEUR: [
        { chemin: '#/', titre: 'Tableau de bord', vue: vueTableauDeBord },
        { chemin: '#/stages', titre: 'Stages', vue: vueStages },
        { chemin: '#/etudiants', titre: 'Étudiants', vue: vueEtudiants },
        { chemin: '#/enseignants', titre: 'Enseignants', vue: vueEnseignants },
        { chemin: '#/entreprises', titre: 'Entreprises', vue: vueEntreprises }
    ],
    ENSEIGNANT: [
        { chemin: '#/', titre: 'Stages encadrés', vue: vueMesStages },
        { chemin: '#/etudiants', titre: 'Mes étudiants', vue: vueMesEtudiants },
        { chemin: '#/reunions', titre: 'Réunions', vue: vueMesReunions }
    ],
    ETUDIANT: [
        { chemin: '#/', titre: 'Mes stages', vue: vueMesStages }
    ]
};

function connecter(connecte) {
    utilisateur = connecte;
    afficher();
}

async function deconnecter() {
    try {
        await api.post('/auth/deconnexion');
    } catch (erreur) {
        notifier(erreur.message, 'erreur');
        return;
    }
    utilisateur = null;
    history.replaceState(null, '', '#/');
    afficher();
}

let affichage = 0;

async function afficher() {
    const numero = ++affichage;
    document.querySelectorAll('dialog').forEach((fenetre) => fenetre.close());
    if (!utilisateur) {
        racine.replaceChildren(vueConnexion(connecter));
        return;
    }
    const ancre = location.hash || '#/';
    const pages = PAGES[utilisateur.role];
    const detail = ancre.match(/^#\/stages\/(\d+)$/);
    const page = pages.find((p) => p.chemin === ancre);
    const contenu = h('main', { id: 'contenu', tabindex: '-1' }, h('p', { class: 'vide' }, 'Chargement…'));

    const actif = page ? page.chemin : (utilisateur.role === 'ADMINISTRATEUR' ? '#/stages' : '#/');
    racine.replaceChildren(
        h('div', { class: 'barre' },
            h('a', { class: 'marque', href: '#/' }, 'Gestion des stages'),
            h('nav', { 'aria-label': 'Menu principal' }, pages.map((p) =>
                h('a', { href: p.chemin, 'aria-current': p.chemin === actif ? 'page' : null }, p.titre))),
            h('div', { class: 'compte' },
                h('span', {}, `${utilisateur.prenom} ${utilisateur.nom}`, h('small', {}, libelle(utilisateur.role))),
                bouton('Se déconnecter', deconnecter))),
        contenu);

    try {
        let vue;
        if (detail) {
            vue = await vueStage(Number(detail[1]), utilisateur);
        } else if (page) {
            vue = await page.vue(utilisateur);
        } else {
            vue = [h('h1', {}, 'Page introuvable'), h('a', { href: '#/' }, 'Revenir à l\'accueil')];
        }
        if (numero === affichage) {
            contenu.replaceChildren(...[vue].flat());
        }
    } catch (erreur) {
        if (numero === affichage) {
            contenu.replaceChildren(h('p', { class: 'erreur-formulaire', role: 'alert' }, erreur.message));
        }
    }
}

window.addEventListener('hashchange', afficher);
window.addEventListener('session-expiree', () => {
    if (utilisateur) {
        utilisateur = null;
        notifier('Votre session a pris fin. Reconnectez-vous.', 'erreur');
        afficher();
    }
});

// Au chargement, on demande à l'API si une session est déjà ouverte
api.get('/auth/moi').then(connecter).catch((erreur) => {
    if (erreur.statut !== 401) {
        notifier(erreur.message, 'erreur');
    }
    afficher();
});
