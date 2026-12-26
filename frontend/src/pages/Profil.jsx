import { KeyRound, Lock, UserRound } from 'lucide-react';
import { useState } from 'react';
import { api, ErreurApi } from '../api/api.js';
import { Entete, Erreur, Panneau, Vide } from '../composants/Affichage.jsx';
import Formulaire from '../composants/Formulaire.jsx';
import { useNotifier } from '../contextes/NotificationContext.jsx';
import { useSession } from '../contextes/SessionContext.jsx';
import { useChargement } from '../hooks/useChargement.js';

const chargerProfil = () => api.get('/profil');

const CHAMPS_MOT_DE_PASSE = [
    { nom: 'motDePasseActuel', libelle: 'Mot de passe actuel', type: 'password', requis: true,
        autocomplete: 'current-password' },
    { nom: 'nouveauMotDePasse', libelle: 'Nouveau mot de passe', type: 'password', requis: true,
        aide: '8 caractères au minimum', autocomplete: 'new-password' },
    { nom: 'confirmation', libelle: 'Confirmer le nouveau mot de passe', type: 'password', requis: true,
        autocomplete: 'new-password' }
];

// Champs que l'utilisateur modifie lui-même
const champsProfil = (p) => [
    { nom: 'prenom', libelle: 'Prénom', requis: true, max: 100, valeur: p.prenom },
    { nom: 'nom', libelle: 'Nom', requis: true, max: 100, valeur: p.nom },
    { nom: 'email', libelle: 'Email', type: 'email', requis: true, max: 150, valeur: p.email,
        aide: 'Cette adresse sert aussi à vous connecter.' },
    p.role === 'ADMINISTRATEUR'
        ? { nom: 'fonction', libelle: 'Fonction', max: 100, valeur: p.fonction }
        : { nom: 'telephone', libelle: 'Téléphone', type: 'tel', max: 20, valeur: p.telephone }
];

// Champs gérés par l'administrateur, affichés en lecture seule
const INFOS_ADMINISTRATIVES = {
    ETUDIANT: [['Matricule', 'matricule'], ['Spécialité', 'specialite'], ['Niveau', 'niveau']],
    ENSEIGNANT: [['Grade', 'grade'], ['Département', 'departement']],
    ADMINISTRATEUR: []
};

export default function Profil() {
    const { donnees: profil, erreur, recharger } = useChargement(chargerProfil);
    const { actualiser } = useSession();
    const notifier = useNotifier();
    // Changer cette clé recrée le formulaire, donc vide les mots de passe saisis
    const [cleMotDePasse, setCleMotDePasse] = useState(0);

    if (erreur) {
        return <Erreur message={erreur.message} />;
    }
    if (!profil) {
        return <Vide>Chargement…</Vide>;
    }

    async function enregistrer(donnees) {
        actualiser(await api.put('/profil', donnees));
        await recharger();
        notifier('Profil enregistré');
    }

    async function changerMotDePasse({ confirmation, ...donnees }) {
        if (confirmation !== donnees.nouveauMotDePasse) {
            throw new ErreurApi(0, 'Les deux mots de passe ne correspondent pas', {
                confirmation: 'doit être identique au nouveau mot de passe'
            });
        }
        await api.put('/profil/mot-de-passe', donnees);
        setCleMotDePasse((cle) => cle + 1);
        notifier('Mot de passe modifié');
    }

    const infos = INFOS_ADMINISTRATIVES[profil.role];
    return (
        <>
            <Entete titre="Mon profil" sousTitre="Modifiez vos informations et votre mot de passe." />
            <div className="deux-colonnes">
                <Panneau titre="Informations personnelles" Icone={UserRound}>
                    <Formulaire champs={champsProfil(profil)} libelleAction="Enregistrer" envoyer={enregistrer} />
                </Panneau>
                <div>
                    {infos.length > 0 && (
                        <Panneau titre="Informations administratives" Icone={Lock} couleur="ambre">
                            <dl className="infos">
                                {infos.map(([nom, champ]) => (
                                    <div key={champ}><dt>{nom}</dt><dd>{profil[champ] ?? '—'}</dd></div>
                                ))}
                            </dl>
                            <p className="meta">Seul l'administrateur peut modifier ces informations.</p>
                        </Panneau>
                    )}
                    <Panneau titre="Mot de passe" Icone={KeyRound} couleur="ciel">
                        <Formulaire key={cleMotDePasse} champs={CHAMPS_MOT_DE_PASSE} libelleAction="Changer le mot de passe"
                                    envoyer={changerMotDePasse} />
                    </Panneau>
                </div>
            </div>
        </>
    );
}
