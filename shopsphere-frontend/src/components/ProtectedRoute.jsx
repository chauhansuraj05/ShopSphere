
import { Navigate, useLocation } from 'react-router';

import { useAuth } from '../context/AuthContext';

function ProtectedRoute({ children }) {

    const { isAuthenticated, isLoading } = useAuth();

    const location = useLocation();

    // Wait until the authentication session is checked.
    if (isLoading) {

        return (
            <main className="main-content">
                <p>Checking your authentication...</p>
            </main>
        );
    }

    // Redirect unauthenticated customers to Login.
    if (!isAuthenticated) {

        return (
            <Navigate
                to="/login"
                replace
                state={{ from: location }}
            />
        );
    }

    // Display the requested page.
    return children;
}

export default ProtectedRoute;
