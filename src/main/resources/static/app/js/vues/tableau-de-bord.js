import { api } from '../api.js';
import { h, entete, libelle } from '../ui.js';

export async function vueTableauDeBord() {
    const stats = await api.get('/statistiques');
    return [
        entete('Tableau de bord'),
        stats.stagesSansEncadrant > 0 && h('p', { class: 'alerte' },
            `${stats.stagesSansEncadrant} stage(s) en attente sans encadrant. `,
            h('a', { href: '#/stages' }, 'Affecter un enseignant')),
        h('dl', { class: 'chiffres' },
            chiffre('Stages', stats.stages), chiffre('Étudiants', stats.etudiants),
            chiffre('Enseignants', stats.enseignants), chiffre('Entreprises', stats.entreprises)),
        h('div', { class: 'deux-colonnes' },
            repartition('Stages par statut', stats.stagesParStatut, stats.stages),
            repartition('Stages par type', stats.stagesParType, stats.stages))
    ].filter(Boolean);
}

const chiffre = (nom, valeur) => h('div', {}, h('dt', {}, nom), h('dd', {}, String(valeur)));

function repartition(titre, valeurs, total) {
    return h('section', { class: 'panneau' }, h('h2', {}, titre),
        h('ul', { class: 'repartition' }, Object.entries(valeurs).map(([code, nombre]) => {
            const barre = h('span', { class: 'barre-valeur' });
            barre.style.width = (total ? nombre * 100 / total : 0) + '%';
            return h('li', {}, h('span', {}, libelle(code)), h('span', { class: 'piste' }, barre),
                h('strong', {}, String(nombre)));
        })));
}
