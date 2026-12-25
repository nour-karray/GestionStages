import { Plus } from 'lucide-react';
import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { api } from '../api/api.js';
import { Entete } from '../composants/Affichage.jsx';
import { BoutonFormulaire } from '../composants/Boutons.jsx';
import { Filtre, Recherche } from '../composants/Filtres.jsx';
import Liste from '../composants/ListePaginee.jsx';
import { options, STATUTS_STAGE, TYPES_STAGE } from '../utils/format.js';
import { champsStage } from './champsStage.js';
import { COLONNES_STAGE as C } from './colonnesStage.jsx';

const CRITERES = [
    { valeur: 'sujet', texte: 'Sujet' }, { valeur: 'nomEtudiant', texte: 'Nom de l\'étudiant' },
    { valeur: 'matricule', texte: 'Matricule' }, { valeur: 'entreprise', texte: 'Entreprise' },
    { valeur: 'nomEnseignant', texte: 'Nom de l\'encadrant' }
];

const FILTRES = [
    { valeur: '', texte: 'Tous les stages' },
    { valeur: 'sansEncadrant=true', texte: 'Sans encadrant' },
    ...options(STATUTS_STAGE).map((o) => ({ valeur: 'statut=' + o.valeur, texte: 'Statut : ' + o.texte })),
    ...options(TYPES_STAGE).map((o) => ({ valeur: 'type=' + o.valeur, texte: 'Type : ' + o.texte }))
];

// Liste de l'administrateur. L'API applique un seul filtre à la fois : la recherche et le filtre s'excluent.
export default function Stages() {
    const navigate = useNavigate();
    const [critere, setCritere] = useState('sujet');
    const [motCle, setMotCle] = useState('');
    const [filtre, setFiltre] = useState('');
    // Changer cette clé recrée le champ de recherche, donc le vide
    const [cleRecherche, setCleRecherche] = useState(0);

    let parametres = {};
    if (motCle) {
        parametres = { mc: motCle, critere };
    } else if (filtre) {
        const [nom, valeur] = filtre.split('=');
        parametres = { [nom]: valeur };
    }

    function rechercher(texte) {
        setMotCle(texte);
        setFiltre('');
    }

    function filtrer(valeur) {
        setFiltre(valeur);
        setMotCle('');
        setCleRecherche((cle) => cle + 1);
    }

    async function creer(donnees) {
        const stage = await api.post('/stages', donnees);
        navigate('/stages/' + stage.id);
    }

    return (
        <>
            <Entete titre="Stages" sousTitre="Créez les stages, affectez les encadrants et suivez leur statut.">
                <BoutonFormulaire titre="Créer un stage" champs={() => champsStage()} libelleAction="Enregistrer"
                                  classe="principal" Icone={Plus} succes="Stage créé" envoyer={creer}>
                    Créer un stage
                </BoutonFormulaire>
            </Entete>
            <div className="filtres">
                <Filtre libelle="Chercher dans" options={CRITERES} valeur={critere} changer={setCritere} />
                <Recherche key={cleRecherche} libelle="Rechercher un stage" rechercher={rechercher} />
                <Filtre libelle="Filtrer les stages" options={FILTRES} valeur={filtre} changer={filtrer} />
            </div>
            <Liste chemin="/stages" parametres={parametres} messageVide="Aucun stage ne correspond."
                   colonnes={[C.sujet, C.etudiant, C.entreprise, C.encadrant, C.periode, C.statut]} />
        </>
    );
}
