
import { Link } from 'react-router';

function HomePage() {

    return (
        <main className="main-content">

            <h1>Welcome to ShopSphere</h1>

            <p>
                Your shopping experience starts here.
            </p>

            <p>
                Discover quality products at great prices.
            </p>

            <Link to="/products" className="shop-now-link">
                Explore Products
            </Link>

        </main>
    );
}

export default HomePage;
