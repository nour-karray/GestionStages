// Libellés français des énumérations de l'API, et dates.
const LIBELLES = {
    EN_ATTENTE: 'En attente', EN_COURS: 'En cours', TERMINE: 'Terminé', ANNULE: 'Annulé',
    A_FAIRE: 'À faire', VALIDEE: 'Validée', A_CORRIGER: 'À corriger',
    PLANIFIEE: 'Planifiée', REALISEE: 'Réalisée', ANNULEE: 'Annulée',
    INITIATION: 'Initiation', PERFECTIONNEMENT: 'Perfectionnement', PFE: 'PFE',
    ADMINISTRATEUR: 'Administrateur', ENSEIGNANT: 'Enseignant', ETUDIANT: 'Étudiant'
};

export const STATUTS_STAGE = ['EN_ATTENTE', 'EN_COURS', 'TERMINE', 'ANNULE'];
export const TYPES_STAGE = ['INITIATION', 'PERFECTIONNEMENT', 'PFE'];

export const libelle = (code) => LIBELLES[code] || code;
export const options = (codes) => codes.map((code) => ({ valeur: code, texte: libelle(code) }));

const JOUR = { day: 'numeric', month: 'short', year: 'numeric' };

export const date = (texte) => (texte ? new Date(texte + 'T00:00').toLocaleDateString('fr-FR', JOUR) : '—');

export const dateHeure = (texte) => (texte
    ? new Date(texte).toLocaleString('fr-FR', { ...JOUR, hour: '2-digit', minute: '2-digit' }) : '—');

// Assemble les informations présentes : "29 déc. 2026, 10:00, Bureau B12"
export const joindre = (...elements) => elements.filter(Boolean).join(', ');
