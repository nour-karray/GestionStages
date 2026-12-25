// Emblème de l'application : un dossier de stage validé
export const Embleme = () => (
    <span className="embleme" aria-hidden="true">
        <svg viewBox="0 0 32 32" fill="none">
            <path d="M12 9V7.5A2.5 2.5 0 0 1 14.5 5h3A2.5 2.5 0 0 1 20 7.5V9" stroke="#BAE6FD" strokeWidth="2.4" />
            <rect x="4" y="9" width="24" height="18" rx="5" fill="#FFFFFF" />
            <path d="m11 18 3.5 3.5L21.5 14.5" stroke="#4F46E5" strokeWidth="2.8" strokeLinecap="round"
                  strokeLinejoin="round" />
        </svg>
    </span>
);

export const Marque = ({ sousTitre }) => (
    <>
        <Embleme />
        <span><strong>GestionStages</strong><small>{sousTitre}</small></span>
    </>
);
