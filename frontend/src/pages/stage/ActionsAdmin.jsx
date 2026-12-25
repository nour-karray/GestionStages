import { Ban, Flag, Pencil, Play, UserPlus } from 'lucide-react';
import { api } from '../../api/api.js';
import { BoutonAction, BoutonConfirmation, BoutonFormulaire } from '../../composants/Boutons.jsx';
import { champsAffectation, champsStage } from '../champsStage.js';

export default function ActionsAdmin({ stage, recharger }) {
    const adresse = `/stages/${stage.id}`;

    // Change le statut du stage : demarrage, fin ou annulation
    async function changerStatut(transition) {
        await api.post(`${adresse}/${transition}`);
        await recharger();
    }

    // POST pour une première affectation, PUT pour remplacer l'encadrant
    async function affecter(donnees) {
        const envoyer = stage.enseignant ? api.put : api.post;
        await envoyer(adresse + '/encadrant', donnees);
        await recharger();
    }

    return (
        <>
            <BoutonFormulaire titre="Modifier le stage" champs={() => champsStage(stage)} libelleAction="Enregistrer"
                              succes="Stage modifié" Icone={Pencil}
                              envoyer={async (donnees) => { await api.put(adresse, donnees); await recharger(); }}>
                Modifier
            </BoutonFormulaire>
            <BoutonFormulaire titre="Affecter un encadrant" champs={() => champsAffectation(stage)}
                              libelleAction="Affecter" succes="Encadrant affecté" Icone={UserPlus}
                              classe={stage.enseignant ? '' : 'principal'}
                              envoyer={affecter}>
                {stage.enseignant ? 'Changer l\'encadrant' : 'Affecter un encadrant'}
            </BoutonFormulaire>
            {stage.statut === 'EN_ATTENTE' && stage.enseignant && (
                <BoutonAction classe="principal" succes="Stage démarré" Icone={Play} action={() => changerStatut('demarrage')}>
                    Démarrer
                </BoutonAction>
            )}
            {stage.statut === 'EN_COURS' && (
                <BoutonConfirmation titre="Terminer ce stage ?" libelleAction="Terminer" succes="Stage terminé" Icone={Flag}
                                    texte="Le stage ne sera plus modifiable et ses réunions planifiées seront annulées."
                                    action={() => changerStatut('fin')}>
                    Terminer
                </BoutonConfirmation>
            )}
            <BoutonConfirmation titre="Annuler ce stage ?" libelleAction="Annuler le stage" succes="Stage annulé" Icone={Ban}
                                texte="Le stage ne sera plus modifiable. Son historique est conservé." classe="danger"
                                action={() => changerStatut('annulation')}>
                Annuler le stage
            </BoutonConfirmation>
        </>
    );
}
