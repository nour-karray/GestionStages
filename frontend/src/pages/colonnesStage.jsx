import { Link } from 'react-router-dom';
import { Statut } from '../composants/Affichage.jsx';
import { date } from '../utils/format.js';
import { libelle } from '../utils/referentiel.js';

// Colonnes communes aux listes de stages des trois rôles
export const COLONNES_STAGE = {
    sujet: { titre: 'Sujet', valeur: (s) => <Link to={'/stages/' + s.id}>{s.sujet}</Link> },
    etudiant: { titre: 'Étudiant', valeur: (s) => s.etudiant.libelle },
    entreprise: { titre: 'Entreprise', valeur: (s) => s.entreprise.libelle },
    encadrant: { titre: 'Encadrant', valeur: (s) => s.enseignant?.libelle ?? <em>À affecter</em> },
    type: { titre: 'Type', valeur: (s) => libelle(s.typeStage) },
    periode: { titre: 'Période', valeur: (s) => `${date(s.dateDebut)} – ${date(s.dateFin)}` },
    statut: { titre: 'Statut', valeur: (s) => <Statut code={s.statut} /> }
};
