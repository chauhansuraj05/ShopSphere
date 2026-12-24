
function Cart({
                  cartItems,
                  cartCount,
                  cartTotal,
                  onChangeQuantity,
                  onRemove,
                  onPlaceOrder,
                  placingOrder,
                  orderError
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
                                    ₹{Number(item.price).toLocaleString('en-IN')}
                                    {' × '}
                                    {item.quantity}
                                </p>

                                <strong>
                                    Subtotal: ₹
                                    {(Number(item.price) * item.quantity)
                                        .toLocaleString('en-IN')}
                                </strong>

                            </div>

                            <div className="cart-item-actions">

                                <button
                                    type="button"
                                    onClick={() =>
                                        onChangeQuantity(item.id, -1)
                                    }
                                    disabled={item.quantity <= 1 || placingOrder}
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
                                        item.quantity >= item.stockQuantity ||
                                        placingOrder
                                    }
                                >
                                    +
                                </button>

                                <button
                                    type="button"
                                    className="remove-button"
                                    onClick={() => onRemove(item.id)}
                                    disabled={placingOrder}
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
                    {cartTotal.toLocaleString('en-IN')}
                </h3>

            </div>

            {orderError && (
                <p className="form-message error">
                    {orderError}
                </p>
            )}

            <button
                type="button"
                className="place-order-button"
                onClick={onPlaceOrder}
                disabled={cartItems.length === 0 || placingOrder}
            >
                {placingOrder ? 'Placing Order...' : 'Place Order'}
            </button>

        </section>
    );
}

export default Cart;
