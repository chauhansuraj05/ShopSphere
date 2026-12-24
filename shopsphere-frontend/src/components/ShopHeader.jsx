
import { Link, NavLink } from 'react-router';

import { useAuth } from '../context/AuthContext';

function ShopHeader({ cartCount }) {

    const { isAuthenticated } = useAuth();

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

                {isAuthenticated ? (

                    <NavLink to="/profile">
                        My Account
                    </NavLink>

                ) : (

                    <>
                        <NavLink to="/login">Login</NavLink>

                        <NavLink to="/register">Register</NavLink>
                    </>

                )}

            </nav>

        </header>
    );
}

export default ShopHeader;
