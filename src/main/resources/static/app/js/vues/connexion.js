import { api } from '../api.js';
import { h, ligneFormulaire } from '../ui.js';

export function vueConnexion(connecter) {
    const email = ligneFormulaire({ nom: 'email', libelle: 'Email', type: 'email', requis: true,
        autocomplete: 'username' });
    const motDePasse = ligneFormulaire({ nom: 'motDePasse', libelle: 'Mot de passe', type: 'password', requis: true,
        autocomplete: 'current-password' });
    const erreur = h('p', { class: 'erreur-formulaire', role: 'alert' });
    const valider = h('button', { type: 'submit', class: 'bouton principal' }, 'Se connecter');

    async function soumettre(evenement) {
        evenement.preventDefault();
        erreur.textContent = '';
        valider.disabled = true;
        try {
            connecter(await api.post('/auth/connexion', { email: email.lire(), motDePasse: motDePasse.lire() }));
        } catch (e) {
            erreur.textContent = e.message;
            valider.disabled = false;
        }
    }

    return h('main', { class: 'connexion' },
        h('form', { onsubmit: soumettre },
            h('h1', {}, 'Gestion des stages'),
            h('p', {}, 'Connectez-vous pour suivre vos stages.'),
            email.element, motDePasse.element, erreur, valider));
}
