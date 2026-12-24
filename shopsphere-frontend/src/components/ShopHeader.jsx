
import { Link, NavLink } from 'react-router';

function ShopHeader({ cartCount }) {

    return (
        <header className="shop-header">

            <Link to="/" className="brand">
                ShopSphere
            </Link>

            <nav>

                <NavLink to="/">Home</NavLink>

                <NavLink to="/products">Products</NavLink>

                <NavLink to="/cart">
                    Cart ({cartCount})
                </NavLink>

                <NavLink to="/login">Login</NavLink>

                <NavLink to="/register">Register</NavLink>

            </nav>

        </header>
    );
}

export default ShopHeader;
