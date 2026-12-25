import { api } from '../../api/api.js';
import { BoutonAction, BoutonConfirmation, BoutonFormulaire } from '../../composants/Boutons.jsx';
import { champsAffectation, champsStage } from '../champsStage.js';

export default function ActionsAdmin({ stage, recharger }) {
    const adresse = `/stages/${stage.id}`;

    async function changerStatut(statut) {
        await api.patch(adresse + '/statut', { statut });
        await recharger();
    }

    return (
        <>
            <BoutonFormulaire titre="Modifier le stage" champs={() => champsStage(stage)} libelleAction="Enregistrer"
                              succes="Stage modifié"
                              envoyer={async (donnees) => { await api.put(adresse, donnees); await recharger(); }}>
                Modifier
            </BoutonFormulaire>
            <BoutonFormulaire titre="Affecter un encadrant" champs={() => champsAffectation(stage)}
                              libelleAction="Affecter" succes="Encadrant affecté"
                              classe={stage.enseignant ? '' : 'principal'}
                              envoyer={async (donnees) => { await api.put(adresse + '/encadrant', donnees); await recharger(); }}>
                {stage.enseignant ? 'Changer l\'encadrant' : 'Affecter un encadrant'}
            </BoutonFormulaire>
            {stage.statut === 'EN_ATTENTE' && stage.enseignant && (
                <BoutonAction classe="principal" succes="Stage démarré" action={() => changerStatut('EN_COURS')}>
                    Démarrer
                </BoutonAction>
            )}
            {stage.statut === 'EN_COURS' && (
                <BoutonConfirmation titre="Terminer ce stage ?" libelleAction="Terminer" succes="Stage terminé"
                                    texte="Le stage ne sera plus modifiable et ses réunions planifiées seront annulées."
                                    action={() => changerStatut('TERMINE')}>
                    Terminer
                </BoutonConfirmation>
            )}
            <BoutonConfirmation titre="Annuler ce stage ?" libelleAction="Annuler le stage" succes="Stage annulé"
                                texte="Le stage ne sera plus modifiable. Son historique est conservé." classe="danger"
                                action={() => changerStatut('ANNULE')}>
                Annuler le stage
            </BoutonConfirmation>
        </>
    );
}
