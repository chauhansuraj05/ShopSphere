
function ProductCard({
                         name,
                         description,
                         category,
                         price,
                         stockQuantity,
                         imageUrl,
                         status,
                         onAddToCart
                     }) {

    return (
        <div className="product-card">

            {imageUrl ? (
                <img
                    src={imageUrl}
                    alt={name}
                    className="product-image"
                    onError={(event) => {
                        event.currentTarget.style.display = "none";
                    }}
                />
            ) : (
                <div className="image-placeholder">
                    No image available
                </div>
            )}

            <div className="product-info">

                <span className="product-category">
                    {category}
                </span>

                <h2>{name}</h2>

                <p>{description}</p>

                <h3>₹{Number(price).toLocaleString("en-IN")}</h3>

                <p>Stock available: {stockQuantity}</p>

                <span className={
                    status === "ACTIVE"
                        ? "status-active"
                        : "status-inactive"
                }>
                    {status}
                </span>

                <button
                    type="button"
                    disabled={status !== "ACTIVE" || stockQuantity <= 0}
                    onClick={onAddToCart}
                >
                    Add to Cart
                </button>

            </div>
        </div>
    );
}

export default ProductCard;
