
import { useState } from 'react';
import { Link, useNavigate } from 'react-router';

import { registerUser } from '../services/authService';

function RegisterPage() {

    const navigate = useNavigate();

    const [formData, setFormData] = useState({
        name: '',
        email: '',
        password: '',
        confirmPassword: ''
    });

    const [error, setError] = useState('');
    const [loading, setLoading] = useState(false);

    function handleChange(event) {

        const { name, value } = event.target;

        setFormData((currentData) => ({
            ...currentData,
            [name]: value
        }));
    }

    async function handleSubmit(event) {

        event.preventDefault();

        setError('');

        if (formData.password.length < 6) {
            setError('Password must contain at least 6 characters.');
            return;
        }

        if (formData.password !== formData.confirmPassword) {
            setError('Passwords do not match.');
            return;
        }

        setLoading(true);

        try {

            // Send only fields expected by RegisterRequest.
            const response = await registerUser({
                name: formData.name.trim(),
                email: formData.email.trim(),
                password: formData.password
            });

            // Registration completed. Continue to Login.
            navigate('/login', {
                replace: true,
                state: {
                    registeredEmail: response.email || formData.email,
                    notice: 'Account created successfully. Please login.'
                }
            });

        } catch (error) {

            setError(error.message);

        } finally {

            setLoading(false);
        }
    }

    return (
        <main className="auth-page">

            <div className="auth-card">

                <h1>Create Account</h1>

                <p>Join ShopSphere today!</p>

                <form onSubmit={handleSubmit}>

                    <div className="form-group">

                        <label htmlFor="name">Full Name</label>

                        <input
                            type="text"
                            id="name"
                            name="name"
                            value={formData.name}
                            onChange={handleChange}
                            placeholder="Enter your full name"
                            autoComplete="name"
                            required
                        />

                    </div>

                    <div className="form-group">

                        <label htmlFor="email">Email Address</label>

                        <input
                            type="email"
                            id="email"
                            name="email"
                            value={formData.email}
                            onChange={handleChange}
                            placeholder="Enter your email"
                            autoComplete="email"
                            required
                        />

                    </div>

                    <div className="form-group">

                        <label htmlFor="password">Password</label>

                        <input
                            type="password"
                            id="password"
                            name="password"
                            value={formData.password}
                            onChange={handleChange}
                            placeholder="Minimum 6 characters"
                            autoComplete="new-password"
                            minLength={6}
                            required
                        />

                    </div>

                    <div className="form-group">

                        <label htmlFor="confirmPassword">
                            Confirm Password
                        </label>

                        <input
                            type="password"
                            id="confirmPassword"
                            name="confirmPassword"
                            value={formData.confirmPassword}
                            onChange={handleChange}
                            placeholder="Confirm your password"
                            autoComplete="new-password"
                            required
                        />

                    </div>

                    <button type="submit" disabled={loading}>
                        {loading ? 'Creating account...' : 'Create Account'}
                    </button>

                </form>

                {error && (
                    <p className="form-message error">
                        {error}
                    </p>
                )}

                <p className="auth-link">
                    Already have an account?{' '}
                    <Link to="/login">Login here</Link>
                </p>

            </div>

        </main>
    );
}

export default RegisterPage;
