
import { useState } from 'react';

function LoginPage() {

    // Store email and password entered by the customer.
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');

    // Display form feedback.
    const [message, setMessage] = useState('');

    function handleSubmit(event) {

        // Prevent the browser's default form submission.
        event.preventDefault();

        if (!email.trim() || !password) {
            setMessage('Please enter your email and password.');
            return;
        }

        // Backend authentication will be connected next.
        setMessage(
            'Login form completed. Backend connection is the next step.'
        );
    }

    return (
        <main className="auth-page">

            <div className="auth-card">

                <h1>Welcome Back!</h1>

                <p>Login to your ShopSphere account.</p>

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

                    <button type="submit">
                        Login
                    </button>

                </form>

                {message && (
                    <p className="form-message">
                        {message}
                    </p>
                )}

            </div>

        </main>
    );
}

export default LoginPage;
