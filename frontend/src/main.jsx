import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import { HashRouter } from 'react-router-dom';
import '@fontsource-variable/plus-jakarta-sans';
import '@fontsource-variable/space-grotesk';
import App from './App.jsx';
import { NotificationProvider } from './contextes/NotificationContext.jsx';
import { SessionProvider } from './contextes/SessionContext.jsx';
import './style.css';

// HashRouter : l'adresse est de la forme /app/#/stages/3. Spring Boot n'a qu'une page à servir.
createRoot(document.getElementById('racine')).render(
    <StrictMode>
        <HashRouter>
            <NotificationProvider>
                <SessionProvider>
                    <App />
                </SessionProvider>
            </NotificationProvider>
        </HashRouter>
    </StrictMode>
);
