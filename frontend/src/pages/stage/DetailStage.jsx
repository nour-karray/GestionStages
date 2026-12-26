import { useCallback } from 'react';
import { useParams } from 'react-router-dom';
import { api } from '../../api/api.js';
import { Entete, Erreur, Vide } from '../../composants/Affichage.jsx';
import { useSession } from '../../contextes/SessionContext.jsx';
import { useChargement } from '../../hooks/useChargement.js';
import ActionsAdmin from './ActionsAdmin.jsx';
import Avancements from './Avancements.jsx';
import Etapes from './Etapes.jsx';
import Fiche from './Fiche.jsx';
import Livrables from './Livrables.jsx';
import Observations from './Observations.jsx';
import Reunions from './Reunions.jsx';

// Détail d'un stage. Tout est relu après chaque action : l'écran reflète l'état réel de la base.
export default function DetailStage() {
    const { id } = useParams();
    const { utilisateur } = useSession();

    const charger = useCallback(async () => {
        const [stage, progression, etapes, reunions, avancements, livrables, observations] = await Promise.all([
            api.get(`/stages/${id}`),
            api.get(`/stages/${id}/progression`),
            api.tout(`/stages/${id}/etapes`),
            api.tout(`/stages/${id}/reunions`),
            api.tout(`/stages/${id}/avancements`),
            api.tout(`/stages/${id}/livrables`),
            api.tout(`/stages/${id}/observations`)
        ]);
        return { stage, progression, etapes, reunions, avancements, livrables, observations };
    }, [id]);
    const { donnees, erreur, recharger } = useChargement(charger);

    if (erreur) {
        return <Erreur message={erreur.message} />;
    }
    if (!donnees) {
        return <Vide>Chargement…</Vide>;
    }

    const { stage, etapes } = donnees;
    const enCours = stage.statut === 'EN_COURS';
    const ouvert = enCours || stage.statut === 'EN_ATTENTE';
    const encadrant = utilisateur.role === 'ENSEIGNANT';
    const etudiant = utilisateur.role === 'ETUDIANT';

    // Chaque section reçoit les données et les droits dont elle a besoin
    return (
        <>
            <Entete titre={stage.sujet} sousTitre={`${stage.etudiant.libelle}, ${stage.entreprise.libelle}`}>
                {utilisateur.role === 'ADMINISTRATEUR' && ouvert && <ActionsAdmin stage={stage} recharger={recharger} />}
            </Entete>
            <Fiche stage={stage} progression={donnees.progression} />
            <div className="deux-colonnes">
                <Etapes stage={stage} etapes={etapes} recharger={recharger} peutGerer={encadrant && ouvert}
                        peutDecider={encadrant && enCours} peutAvancer={etudiant && enCours} />
                <div>
                    <Reunions stageId={stage.id} reunions={donnees.reunions} recharger={recharger}
                              peutGerer={encadrant && ouvert} />
                    <Observations stageId={stage.id} etapes={etapes} observations={donnees.observations}
                                  recharger={recharger} peutAjouter={encadrant && enCours} />
                </div>
            </div>
            <div className="deux-colonnes">
                <Avancements stageId={stage.id} avancements={donnees.avancements} recharger={recharger}
                             peutDeclarer={etudiant && enCours} />
                <Livrables stageId={stage.id} etapes={etapes} livrables={donnees.livrables} recharger={recharger}
                           peutDeposer={etudiant && enCours} />
            </div>
        </>
    );
}
