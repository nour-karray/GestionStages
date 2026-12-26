// Appels HTTP vers l'API REST. C'est le seul fichier qui utilise fetch().

// Erreur renvoyée par l'API : message global et messages par champ (voir ErreurDto côté serveur)
export class ErreurApi extends Error {
    constructor(statut, message, champs) {
        super(message);
        this.statut = statut;
        this.champs = champs || {};
    }
}

async function appeler(methode, chemin, corps) {
    const options = { method: methode, headers: { Accept: 'application/json' } };
    if (corps !== undefined) {
        options.headers['Content-Type'] = 'application/json';
        options.body = JSON.stringify(corps);
    }

    let reponse;
    try {
        // Même origine : le navigateur joint automatiquement le cookie de session
        reponse = await fetch('/api' + chemin, options);
    } catch (erreur) {
        throw new ErreurApi(0, 'Le serveur ne répond pas. Vérifiez que l\'application est démarrée.');
    }

    if (reponse.status === 204) {
        return null;
    }
    const donnees = await reponse.json().catch(() => null);
    if (!reponse.ok) {
        // Session expirée pendant l'utilisation : SessionContext affiche alors la connexion
        if (reponse.status === 401 && !chemin.startsWith('/auth/')) {
            window.dispatchEvent(new CustomEvent('session-expiree'));
        }
        throw new ErreurApi(reponse.status, donnees?.message || 'Une erreur est survenue', donnees?.champs);
    }
    return donnees;
}

// Ajoute les paramètres renseignés à une adresse
export function avecParametres(chemin, parametres) {
    const recherche = new URLSearchParams();
    for (const [nom, valeur] of Object.entries(parametres)) {
        if (valeur !== undefined && valeur !== null && valeur !== '') {
            recherche.set(nom, valeur);
        }
    }
    const texte = recherche.toString();
    return texte ? chemin + '?' + texte : chemin;
}

export const api = {
    get: (chemin, parametres = {}) => appeler('GET', avecParametres(chemin, parametres)),
    post: (chemin, corps) => appeler('POST', chemin, corps),
    put: (chemin, corps) => appeler('PUT', chemin, corps),
    patch: (chemin, corps) => appeler('PATCH', chemin, corps),
    supprimer: (chemin) => appeler('DELETE', chemin),

    // Parcourt toutes les pages (listes déroulantes, suivi d'un stage)
    async tout(chemin, parametres = {}) {
        const resultat = [];
        let page = 0;
        let total = 1;
        while (page < total) {
            const reponse = await api.get(chemin, { ...parametres, page, taille: 100 });
            resultat.push(...reponse.contenu);
            total = reponse.totalPages;
            page++;
        }
        return resultat;
    }
};
