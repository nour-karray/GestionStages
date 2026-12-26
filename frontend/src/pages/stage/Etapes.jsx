import { Check, ListChecks, MessageSquareWarning, Pencil, Play, Plus, Send } from 'lucide-react';
import { api } from '../../api/api.js';
import { Panneau, Statut, Vide } from '../../composants/Affichage.jsx';
import { BoutonAction, BoutonFormulaire } from '../../composants/Boutons.jsx';
import { date, dateHeure } from '../../utils/format.js';
import { champsObservation } from './champsSuivi.js';

export default function Etapes({ stage, etapes, recharger, peutGerer, peutDecider, peutAvancer }) {
    const champs = (e) => [
        { nom: 'titre', libelle: 'Titre', requis: true, max: 200, valeur: e?.titre },
        { nom: 'description', libelle: 'Description', type: 'textarea', valeur: e?.description },
        { nom: 'dateEcheance', libelle: 'Échéance', type: 'date', valeur: e?.dateEcheance,
            minimum: stage.dateDebut, maximum: stage.dateFin }
    ];

    // Change l'état d'une étape : debut, soumission, validation ou correction
    async function avancer(etape, transition, donnees) {
        await api.post(`/etapes/${etape.id}/${transition}`, donnees);
        await recharger();
    }

    const ajouter = peutGerer && (
        <BoutonFormulaire titre="Ajouter une étape" champs={champs()} libelleAction="Ajouter" succes="Étape ajoutée" Icone={Plus}
                          envoyer={async (d) => { await api.post(`/stages/${stage.id}/etapes`, d); await recharger(); }}>
            Ajouter une étape
        </BoutonFormulaire>
    );

    return (
        <Panneau titre="Étapes" Icone={ListChecks} action={ajouter}>
            {etapes.length === 0 && <Vide>L'encadrant n'a pas encore défini d'étape.</Vide>}
            <ol className="fil">
                {etapes.map((e) => (
                    <li key={e.id} className={'fil-' + e.statut.toLowerCase()}>
                        <h3>{e.titre}</h3><Statut code={e.statut} />
                        <p className="meta">
                            {e.statut === 'VALIDEE'
                                ? `Validée le ${dateHeure(e.dateValidation)} par ${e.validePar?.libelle ?? '—'}`
                                : `Échéance : ${date(e.dateEcheance)}`}
                        </p>
                        {e.description && <p className="texte">{e.description}</p>}
                        <div className="actions">
                            {peutAvancer && ['A_FAIRE', 'A_CORRIGER'].includes(e.statut) && (
                                <BoutonAction classe="principal" succes="Étape commencée" Icone={Play} action={() => avancer(e, 'debut')}>
                                    {e.statut === 'A_FAIRE' ? 'Commencer' : 'Reprendre'}
                                </BoutonAction>
                            )}
                            {peutAvancer && e.statut === 'EN_COURS' && (
                                <BoutonAction classe="principal" Icone={Send} succes="Étape soumise à l'encadrant"
                                              action={() => avancer(e, 'soumission')}>
                                    Soumettre
                                </BoutonAction>
                            )}
                            {peutDecider && e.statut === 'EN_ATTENTE' && (
                                <>
                                    <BoutonAction classe="principal" succes="Étape validée" Icone={Check}
                                                  action={() => avancer(e, 'validation')}>
                                        Valider
                                    </BoutonAction>
                                    <BoutonFormulaire titre="Demander une correction" champs={champsObservation}
                                                      libelleAction="Envoyer" succes="Correction demandée" Icone={MessageSquareWarning}
                                                      envoyer={(d) => avancer(e, 'correction', d)}>
                                        Demander une correction
                                    </BoutonFormulaire>
                                </>
                            )}
                            {peutGerer && !['EN_ATTENTE', 'VALIDEE'].includes(e.statut) && (
                                <BoutonFormulaire titre="Modifier l'étape" champs={champs(e)} libelleAction="Enregistrer"
                                                  succes="Étape modifiée" Icone={Pencil}
                                                  envoyer={async (d) => { await api.put(`/etapes/${e.id}`, d); await recharger(); }}>
                                    Modifier
                                </BoutonFormulaire>
                            )}
                        </div>
                    </li>
                ))}
            </ol>
        </Panneau>
    );
}
