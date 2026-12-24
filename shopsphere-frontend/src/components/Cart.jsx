
function Cart({
                  cartItems,
                  cartCount,
                  cartTotal,
                  onChangeQuantity,
                  onRemove
              }) {

    return (
        <section className="cart-summary">

            <h2>🛒 Shopping Cart</h2>

            <p>Total Items: {cartCount}</p>

            {cartItems.length === 0 ? (

                <p>Your cart is empty.</p>

            ) : (

                <div className="cart-items">

                    {cartItems.map((item) => (

                        <div className="cart-item" key={item.id}>

                            <div className="cart-item-details">

                                <h3>{item.name}</h3>

                                <p>
                                    ₹{Number(item.price).toLocaleString("en-IN")}
                                    {" × "}
                                    {item.quantity}
                                </p>

                                <strong>
                                    Subtotal: ₹
                                    {(Number(item.price) * item.quantity)
                                        .toLocaleString("en-IN")}
                                </strong>

                            </div>

                            <div className="cart-item-actions">

                                <button
                                    type="button"
                                    onClick={() =>
                                        onChangeQuantity(item.id, -1)
                                    }
                                    disabled={item.quantity <= 1}
                                >
                                    −
                                </button>

                                <span>{item.quantity}</span>

                                <button
                                    type="button"
                                    onClick={() =>
                                        onChangeQuantity(item.id, 1)
                                    }
                                    disabled={
                                        item.quantity >= item.stockQuantity
                                    }
                                >
                                    +
                                </button>

                                <button
                                    type="button"
                                    className="remove-button"
                                    onClick={() => onRemove(item.id)}
                                >
                                    Remove
                                </button>

                            </div>

                        </div>

                    ))}

                </div>
            )}

            <div className="cart-total">

                <h3>
                    Grand Total: ₹
                    {cartTotal.toLocaleString("en-IN")}
                </h3>

            </div>

        </section>
    );
}

export default Cart;
