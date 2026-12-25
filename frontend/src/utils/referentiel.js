// Statuts, types, rôles et critères fournis par l'API (/api/referentiels), chargés à l'ouverture de la session.
let listes = {};
let libelles = {};

export function definirReferentiel(donnees) {
    listes = donnees;
    libelles = Object.fromEntries(Object.values(donnees).flat().map((option) => [option.valeur, option.texte]));
}

// Options d'une liste : statutsStage, typesStage, criteresRecherche...
export const options = (nom) => listes[nom] ?? [];

export const libelle = (code) => libelles[code] ?? code;
