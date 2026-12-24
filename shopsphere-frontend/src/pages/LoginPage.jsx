
import { useState } from 'react';
import { Link, useNavigate, useLocation } from 'react-router';

import { useAuth } from '../context/AuthContext';

function LoginPage() {

    const navigate = useNavigate();
    const location = useLocation();

    const { login } = useAuth();

    const [email, setEmail] = useState(
        location.state?.registeredEmail || ''
    );

    const [password, setPassword] = useState('');

    const [error, setError] = useState('');
    const [loading, setLoading] = useState(false);

    const notice = location.state?.notice;

    async function handleSubmit(event) {

        event.preventDefault();

        setError('');
        setLoading(true);

        try {

            await login({
                email: email.trim(),
                password
            });

            // Navigate after successful backend authentication.
            navigate('/products', { replace: true });

        } catch (error) {

            setError(error.message);

        } finally {

            setLoading(false);
        }
    }

    return (
        <main className="auth-page">

            <div className="auth-card">

                <h1>Welcome Back!</h1>

                <p>Login to your ShopSphere account.</p>

                {notice && (
                    <p className="form-message success">
                        {notice}
                    </p>
                )}

                <form onSubmit={handleSubmit}>

                    <div className="form-group">

                        <label htmlFor="email">
                            Email Address
                        </label>

                        <input
                            type="email"
                            id="email"
                            value={email}
                            onChange={(event) =>
                                setEmail(event.target.value)
                            }
                            placeholder="Enter your email"
                            autoComplete="email"
                            required
                        />

                    </div>

                    <div className="form-group">

                        <label htmlFor="password">
                            Password
                        </label>

                        <input
                            type="password"
                            id="password"
                            value={password}
                            onChange={(event) =>
                                setPassword(event.target.value)
                            }
                            placeholder="Enter your password"
                            autoComplete="current-password"
                            required
                        />

                    </div>

                    <button type="submit" disabled={loading}>
                        {loading ? 'Logging in...' : 'Login'}
                    </button>

                </form>

                {error && (
                    <p className="form-message error">
                        {error}
                    </p>
                )}

                <p className="auth-link">
                    Don't have an account?{' '}
                    <Link to="/register">Register here</Link>
                </p>

            </div>

        </main>
    );
}

export default LoginPage;
