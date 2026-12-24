
import ProductCard from '../components/ProductCard';

function ProductsPage({
                          products,
                          loading,
                          error,
                          onAddToCart
                      }) {

    return (
        <main className="main-content">

            <h1>Our Products</h1>

            {loading && <p>Loading products...</p>}

            {error && (
                <p className="error-message">{error}</p>
            )}

            {!loading && !error && products.length === 0 && (
                <p>No products found.</p>
            )}

            {!loading && !error && (
                <div className="product-list">

                    {products.map((product) => (

                        <ProductCard
                            key={product.id}
                            name={product.name}
                            description={product.description}
                            category={product.category}
                            price={product.price}
                            stockQuantity={product.stockQuantity}
                            imageUrl={product.imageUrl}
                            status={product.status}
                            onAddToCart={() =>
                                onAddToCart(product)
                            }
                        />

                    ))}

                </div>
            )}

        </main>
    );
}

export default ProductsPage;
