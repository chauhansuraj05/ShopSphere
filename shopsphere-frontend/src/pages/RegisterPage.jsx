
import { useState } from 'react';
import { Link } from 'react-router';

function RegisterPage() {

    const [formData, setFormData] = useState({
        name: '',
        email: '',
        password: '',
        confirmPassword: ''
    });

    const [message, setMessage] = useState('');
    const [messageType, setMessageType] = useState('');

    // Update form values.
    function handleChange(event) {

        const { name, value } = event.target;

        setFormData((currentData) => ({
            ...currentData,
            [name]: value
        }));
    }

    // Validate registration form.
    function handleSubmit(event) {

        event.preventDefault();

        setMessage('');
        setMessageType('');

        if (formData.password.length < 8) {
            setMessage('Password must contain at least 8 characters.');
            setMessageType('error');
            return;
        }

        if (formData.password !== formData.confirmPassword) {
            setMessage('Passwords do not match.');
            setMessageType('error');
            return;
        }

        setMessage(
            'Registration form validated. Backend connection is next.'
        );

        setMessageType('success');
    }

    return (
        <main className="auth-page">

            <div className="auth-card">

                <h1>Create Account</h1>

                <p>Join ShopSphere today!</p>

                <form onSubmit={handleSubmit}>

                    <div className="form-group">

                        <label htmlFor="name">
                            Full Name
                        </label>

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

                        <label htmlFor="email">
                            Email Address
                        </label>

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

                        <label htmlFor="password">
                            Password
                        </label>

                        <input
                            type="password"
                            id="password"
                            name="password"
                            value={formData.password}
                            onChange={handleChange}
                            placeholder="Minimum 8 characters"
                            autoComplete="new-password"
                            minLength={8}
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

                    <button type="submit">
                        Create Account
                    </button>

                </form>

                {message && (
                    <p className={`form-message ${messageType}`}>
                        {message}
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
