import { Link } from 'react-router-dom';
import { api } from '../api/api.js';
import { Entete, Erreur, Vide } from '../composants/Affichage.jsx';
import { useChargement } from '../hooks/useChargement.js';
import { libelle } from '../utils/format.js';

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
            <Entete titre="Tableau de bord" />
            {stats.stagesSansEncadrant > 0 && (
                <p className="alerte">
                    {stats.stagesSansEncadrant} stage(s) en attente sans encadrant. <Link to="/stages">Affecter un enseignant</Link>
                </p>
            )}
            <dl className="chiffres">
                <Chiffre nom="Stages" valeur={stats.stages} />
                <Chiffre nom="Étudiants" valeur={stats.etudiants} />
                <Chiffre nom="Enseignants" valeur={stats.enseignants} />
                <Chiffre nom="Entreprises" valeur={stats.entreprises} />
            </dl>
            <div className="deux-colonnes">
                <Repartition titre="Stages par statut" valeurs={stats.stagesParStatut} total={stats.stages} />
                <Repartition titre="Stages par type" valeurs={stats.stagesParType} total={stats.stages} />
            </div>
        </>
    );
}

const Chiffre = ({ nom, valeur }) => <div><dt>{nom}</dt><dd>{valeur}</dd></div>;

function Repartition({ titre, valeurs, total }) {
    return (
        <section className="panneau">
            <h2>{titre}</h2>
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
        </section>
    );
}
