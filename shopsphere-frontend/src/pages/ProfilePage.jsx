
import { useState } from 'react';
import { useNavigate } from 'react-router';

import { useAuth } from '../context/AuthContext';

function ProfilePage() {

    const { user, logout } = useAuth();

    const navigate = useNavigate();

    const [loggingOut, setLoggingOut] = useState(false);
    const [error, setError] = useState('');

    async function handleLogout() {

        try {

            setLoggingOut(true);
            setError('');

            await logout();

            navigate('/login', {
                replace: true,
                state: {
                    notice: 'You have logged out successfully.'
                }
            });

        } catch (error) {

            setError(error.message);

        } finally {

            setLoggingOut(false);
        }
    }

    if (!user) {
        return <p>Loading customer profile...</p>;
    }

    return (
        <main className="main-content">

            <div className="profile-card">

                <h1>My Account</h1>

                <p>Welcome to your ShopSphere profile.</p>

                <div className="profile-details">

                    <div>
                        <strong>Customer ID</strong>
                        <p>{user.id}</p>
                    </div>

                    <div>
                        <strong>Name</strong>
                        <p>{user.name}</p>
                    </div>

                    <div>
                        <strong>Email</strong>
                        <p>{user.email}</p>
                    </div>

                    <div>
                        <strong>Role</strong>
                        <p>{user.role}</p>
                    </div>

                </div>

                {error && (
                    <p className="form-message error">
                        {error}
                    </p>
                )}

                <button
                    type="button"
                    onClick={handleLogout}
                    disabled={loggingOut}
                    className="logout-button"
                >
                    {loggingOut ? 'Logging out...' : 'Logout'}
                </button>

            </div>

        </main>
    );
}

export default ProfilePage;
