// Mise en forme des dates et des textes
const JOUR = { day: 'numeric', month: 'short', year: 'numeric' };

export const date = (texte) => (texte ? new Date(texte + 'T00:00').toLocaleDateString('fr-FR', JOUR) : '—');

export const dateHeure = (texte) => (texte
    ? new Date(texte).toLocaleString('fr-FR', { ...JOUR, hour: '2-digit', minute: '2-digit' }) : '—');

// Assemble les informations présentes : "29 déc. 2026, 10:00, Bureau B12"
export const joindre = (...elements) => elements.filter(Boolean).join(', ');
