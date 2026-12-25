import { Briefcase, Building2, ChartColumn, GraduationCap, TriangleAlert, Users } from 'lucide-react';
import { Link } from 'react-router-dom';
import { api } from '../api/api.js';
import { Entete, Erreur, Panneau, Vide, Vignette } from '../composants/Affichage.jsx';
import { useChargement } from '../hooks/useChargement.js';
import { libelle } from '../utils/referentiel.js';

const chargerStatistiques = () => api.get('/statistiques');

export default function TableauDeBord() {
    const { donnees: stats, erreur } = useChargement(chargerStatistiques);

    if (erreur) {
        return <Erreur message={erreur.message} />;
    }
    if (!stats) {
        return <Vide>Chargement…</Vide>;
    }
    return (
        <>
            <Entete titre="Tableau de bord" sousTitre="Vue d'ensemble des stages de l'établissement." />
            {stats.stagesSansEncadrant > 0 && (
                <p className="alerte">
                    <TriangleAlert className="icone" />
                    {stats.stagesSansEncadrant} stage(s) en attente sans encadrant. <Link to="/stages">Affecter un enseignant</Link>
                </p>
            )}
            <dl className="indicateurs">
                <Chiffre nom="Stages" Icone={Briefcase} valeur={stats.stages} />
                <Chiffre nom="Étudiants" Icone={GraduationCap} couleur="ciel" valeur={stats.etudiants} />
                <Chiffre nom="Enseignants" Icone={Users} couleur="vert" valeur={stats.enseignants} />
                <Chiffre nom="Entreprises" Icone={Building2} couleur="ambre" valeur={stats.entreprises} />
            </dl>
            <div className="deux-colonnes">
                <Repartition titre="Stages par statut" valeurs={stats.stagesParStatut} total={stats.stages} />
                <Repartition titre="Stages par type" valeurs={stats.stagesParType} total={stats.stages} />
            </div>
        </>
    );
}

const Chiffre = ({ nom, valeur, Icone, couleur = '' }) => (
    <div className={'indicateur ' + couleur}>
        <dt>{nom}<Vignette Icone={Icone} couleur={couleur} /></dt>
        <dd>{valeur}</dd>
    </div>
);

function Repartition({ titre, valeurs, total }) {
    return (
        <Panneau titre={titre} Icone={ChartColumn}>
            <ul className="repartition">
                {Object.entries(valeurs).map(([code, nombre]) => (
                    <li key={code}>
                        <span>{libelle(code)}</span>
                        <span className="piste">
                            <span className="barre-valeur" style={{ width: (total ? nombre * 100 / total : 0) + '%' }} />
                        </span>
                        <strong>{nombre}</strong>
                    </li>
                ))}
            </ul>
        </Panneau>
    );
}
