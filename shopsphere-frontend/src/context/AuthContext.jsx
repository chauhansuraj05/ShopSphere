
import {
    createContext,
    useContext,
    useEffect,
    useRef,
    useState
} from 'react';

import {
    loginUser,
    getCurrentUser,
    refreshAuthTokens,
    logoutUser
} from '../services/authService';

const AuthContext = createContext(null);

const REFRESH_TOKEN_KEY = 'shopsphere-refresh-token';

export function AuthProvider({ children }) {

    const [accessToken, setAccessToken] = useState(null);
    const [refreshToken, setRefreshToken] = useState(null);
    const [tokenType, setTokenType] = useState('Bearer');
    const [user, setUser] = useState(null);
    const [isLoading, setIsLoading] = useState(true);

    // Prevent duplicate refresh requests in React development StrictMode.
    const restorePromiseRef = useRef(null);

    function clearSession() {

        sessionStorage.removeItem(REFRESH_TOKEN_KEY);

        setAccessToken(null);
        setRefreshToken(null);
        setTokenType('Bearer');
        setUser(null);
    }

    // Restore a session using the saved refresh token.
    async function restoreSession() {

        const savedRefreshToken =
            sessionStorage.getItem(REFRESH_TOKEN_KEY);

        if (!savedRefreshToken) {
            setIsLoading(false);
            return;
        }

        try {

            const tokens = await refreshAuthTokens(savedRefreshToken);

            if (!tokens.accessToken || !tokens.refreshToken) {
                throw new Error('Invalid refresh response');
            }

            const currentTokenType = tokens.tokenType || 'Bearer';

            sessionStorage.setItem(
                REFRESH_TOKEN_KEY,
                tokens.refreshToken
            );

            setRefreshToken(tokens.refreshToken);
            setTokenType(currentTokenType);
            setAccessToken(tokens.accessToken);

            const userData = await getCurrentUser(
                tokens.accessToken,
                currentTokenType
            );

            setUser(userData);

        } catch (error) {

            console.error('Session restoration failed:', error);

            clearSession();

        } finally {

            setIsLoading(false);
        }
    }

    useEffect(() => {

        if (!restorePromiseRef.current) {
            restorePromiseRef.current = restoreSession();
        }

    }, []);

    // Login customer.
    async function login(credentials) {

        const tokens = await loginUser(credentials);

        if (!tokens.accessToken || !tokens.refreshToken) {
            throw new Error(
                'Login response does not contain valid tokens'
            );
        }

        const currentTokenType = tokens.tokenType || 'Bearer';

        sessionStorage.setItem(
            REFRESH_TOKEN_KEY,
            tokens.refreshToken
        );

        setRefreshToken(tokens.refreshToken);
        setTokenType(currentTokenType);
        setAccessToken(tokens.accessToken);

        try {

            const userData = await getCurrentUser(
                tokens.accessToken,
                currentTokenType
            );

            setUser(userData);

            return userData;

        } catch (error) {

            clearSession();
            throw error;
        }
    }

    // Logout customer and revoke their refresh token.
    async function logout() {

        try {

            const savedRefreshToken =
                refreshToken ||
                sessionStorage.getItem(REFRESH_TOKEN_KEY);

            if (savedRefreshToken && accessToken) {

                await logoutUser(
                    savedRefreshToken,
                    accessToken,
                    tokenType
                );
            }

        } finally {

            clearSession();
        }
    }

    const authValue = {
        user,
        accessToken,
        tokenType,
        isAuthenticated: Boolean(accessToken && user),
        isLoading,
        login,
        logout
    };

    return (
        <AuthContext.Provider value={authValue}>
            {children}
        </AuthContext.Provider>
    );
}

export function useAuth() {

    const context = useContext(AuthContext);

    if (!context) {
        throw new Error(
            'useAuth must be used inside AuthProvider'
        );
    }

    return context;
}
