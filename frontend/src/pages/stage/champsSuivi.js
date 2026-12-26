// Champs partagés par plusieurs sections du suivi
export const champsObservation = [
    { nom: 'commentaire', libelle: 'Commentaire', type: 'textarea', requis: true },
    { nom: 'recommandation', libelle: 'Recommandation', type: 'textarea' }
];

export const champEtape = (etapes) => ({
    nom: 'etapeId', libelle: 'Étape concernée', type: 'select',
    options: [{ valeur: '', texte: 'Stage en général' }, ...etapes.map((e) => ({ valeur: e.id, texte: e.titre }))]
});
