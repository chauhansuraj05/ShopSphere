import { Link } from 'react-router';

function NotFoundPage() {

    return (
        <main className="main-content">

            <h1>404 - Page Not Found</h1>

            <p>Sorry, the page you requested does not exist.</p>

            <Link to="/">
                Return to Home
            </Link>

        </main>
    );
}

export default NotFoundPage;
