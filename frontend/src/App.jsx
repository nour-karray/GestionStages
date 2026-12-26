import { Briefcase, Building2, CalendarDays, GraduationCap, LayoutDashboard, Users } from 'lucide-react';
import { Link, Route, Routes } from 'react-router-dom';
import Menu from './composants/Menu.jsx';
import { useSession } from './contextes/SessionContext.jsx';
import Connexion from './pages/Connexion.jsx';
import { Enseignants, Entreprises, Etudiants } from './pages/Gestion.jsx';
import { MesEtudiants, MesReunions, MesStages } from './pages/MonEspace.jsx';
import Profil from './pages/Profil.jsx';
import Stages from './pages/Stages.jsx';
import TableauDeBord from './pages/TableauDeBord.jsx';
import DetailStage from './pages/stage/DetailStage.jsx';

// Pages de chaque rôle. L'API vérifie aussi les droits : masquer un lien n'est pas une sécurité.
const PAGES = {
    ADMINISTRATEUR: [
        { chemin: '/', titre: 'Tableau de bord', Icone: LayoutDashboard, page: <TableauDeBord /> },
        { chemin: '/stages', titre: 'Stages', Icone: Briefcase, page: <Stages /> },
        { chemin: '/etudiants', titre: 'Étudiants', Icone: GraduationCap, page: <Etudiants /> },
        { chemin: '/enseignants', titre: 'Enseignants', Icone: Users, page: <Enseignants /> },
        { chemin: '/entreprises', titre: 'Entreprises', Icone: Building2, page: <Entreprises /> }
    ],
    ENSEIGNANT: [
        { chemin: '/', titre: 'Stages encadrés', Icone: Briefcase, page: <MesStages /> },
        { chemin: '/etudiants', titre: 'Mes étudiants', Icone: GraduationCap, page: <MesEtudiants /> },
        { chemin: '/reunions', titre: 'Réunions', Icone: CalendarDays, page: <MesReunions /> }
    ],
    ETUDIANT: [
        { chemin: '/', titre: 'Mes stages', Icone: Briefcase, page: <MesStages /> }
    ]
};

export default function App() {
    const { utilisateur, chargement } = useSession();

    if (chargement) {
        return <p className="vide centre">Chargement…</p>;
    }
    if (!utilisateur) {
        return <Connexion />;
    }
    const pages = PAGES[utilisateur.role];
    return (
        <>
            <Menu pages={pages} />
            <main>
                <Routes>
                    {pages.map((p) => <Route key={p.chemin} path={p.chemin} element={p.page} />)}
                    <Route path="/stages/:id" element={<DetailStage />} />
                    <Route path="/profil" element={<Profil />} />
                    <Route path="*" element={<PageIntrouvable />} />
                </Routes>
            </main>
        </>
    );
}

function PageIntrouvable() {
    return (
        <>
            <h1>Page introuvable</h1>
            <p><Link to="/">Revenir à l'accueil</Link></p>
        </>
    );
}
