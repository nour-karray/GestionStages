import { CircleCheck, CircleX } from 'lucide-react';
import { createContext, useCallback, useContext, useRef, useState } from 'react';

const NotificationContext = createContext(null);

// Donne à tous les composants la fonction notifier(message, type)
export function NotificationProvider({ children }) {
    const [messages, setMessages] = useState([]);
    const prochainId = useRef(0);

    const notifier = useCallback((texte, type = 'succes') => {
        const id = prochainId.current++;
        setMessages((anciens) => [...anciens, { id, texte, type }]);
        setTimeout(() => setMessages((anciens) => anciens.filter((m) => m.id !== id)),
            type === 'erreur' ? 7000 : 3500);
    }, []);

    return (
        <NotificationContext.Provider value={notifier}>
            {children}
            <div id="notifications" role="status" aria-live="polite">
                {messages.map((m) => (
                    <div key={m.id} className={'notification ' + m.type}>
                        {m.type === 'erreur' ? <CircleX className="icone" /> : <CircleCheck className="icone" />}
                        <span>{m.texte}</span>
                    </div>
                ))}
            </div>
        </NotificationContext.Provider>
    );
}

export const useNotifier = () => useContext(NotificationContext);
