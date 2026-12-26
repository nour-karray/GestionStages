import { Statut } from '../../composants/Affichage.jsx';
import { date } from '../../utils/format.js';
import { libelle } from '../../utils/referentiel.js';

export default function Fiche({ stage, progression }) {
    return (
        <section className="panneau fiche">
            <dl>
                <Info nom="Statut"><Statut code={stage.statut} /></Info>
                <Info nom="Étudiant">{stage.etudiant.libelle}</Info>
                <Info nom="Encadrant">{stage.enseignant?.libelle ?? 'À affecter'}</Info>
                <Info nom="Entreprise">{stage.entreprise.libelle}</Info>
                <Info nom="Type">{libelle(stage.typeStage)}</Info>
                <Info nom="Période">{date(stage.dateDebut)} – {date(stage.dateFin)}</Info>
            </dl>
            {stage.description && <p className="texte">{stage.description}</p>}
            <div className="jauges">
                <Jauge nom="Avancement déclaré" valeur={progression.avancementDeclare} />
                <Jauge nom="Étapes validées" valeur={progression.etapesValidees} />
            </div>
        </section>
    );
}

const Info = ({ nom, children }) => <div><dt>{nom}</dt><dd>{children}</dd></div>;

const Jauge = ({ nom, valeur }) => (
    <label>{`${nom} : ${Math.round(valeur)} %`}<progress max={100} value={valeur} /></label>
);
