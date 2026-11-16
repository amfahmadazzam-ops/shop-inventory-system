
import { useEffect, useState } from "react";
import "./Products.css";

const API = "/api/products";

async function sendRequest(url, options = {}) {
    const response = await fetch(url, {
        ...options,
        headers: {
            ...(options.body ? { "Content-Type": "application/json" } : {}),
            ...options.headers,
        },
    });

    const data = await response.json().catch(() => null);

    if (!response.ok) {
        const validationErrors = data?.fields
            ? Object.values(data.fields).join(", ")
            : null;

        throw new Error(
            validationErrors || data?.message || "Request failed"
        );
    }

    return data;
}

function Products() {
    const [products, setProducts] = useState([]);
    const [loading, setLoading] = useState(true);
    const [busy, setBusy] = useState(false);
    const [message, setMessage] = useState(null);

    const [form, setForm] = useState({
        name: "",
        price: "",
        quantity: "",
    });

    const [editing, setEditing] = useState(null);
    const [stock, setStock] = useState(null);

    useEffect(() => {
        let active = true;

        sendRequest(API)
            .then((data) => {
                if (active) setProducts(data);
            })
            .catch((error) => {
                if (active) {
                    setMessage({ type: "error", text: error.message });
                }
            })
            .finally(() => {
                if (active) setLoading(false);
            });

        return () => {
            active = false;
        };
    }, []);

    async function refreshProducts() {
        const data = await sendRequest(API);
        setProducts(data);
    }

    async function executeAction(action, successText) {
        setBusy(true);
        setMessage(null);

        try {
            await action();
            await refreshProducts();

            setMessage({
                type: "success",
                text: successText,
            });
        } catch (error) {
            setMessage({
                type: "error",
                text: error.message,
            });
        } finally {
            setBusy(false);
        }
    }

    async function handleAdd(e) {
        e.preventDefault();

        await executeAction(async () => {
            const quantity = Number(form.quantity);

            if (!Number.isSafeInteger(quantity) || quantity < 0) {
                throw new Error("Invalid quantity");
            }

            await sendRequest(API, {
                method: "POST",
                body: JSON.stringify({
                    name: form.name.trim(),
                    price: Number(form.price),
                    quantity,
                }),
            });

            setForm({ name: "", price: "", quantity: "" });
        }, "Product added successfully!");
    }

    function openEdit(product) {
        setStock(null);

        setEditing({
            id: product.id,
            name: product.name,
            price: String(product.price),
        });
    }

    async function handleEdit(e) {
        e.preventDefault();

        await executeAction(async () => {
            await sendRequest(`${API}/${editing.id}`, {
                method: "PUT",
                body: JSON.stringify({
                    name: editing.name.trim(),
                    price: Number(editing.price),
                }),
            });

            setEditing(null);
        }, "Product updated successfully!");
    }

    function openStock(product) {
        setEditing(null);

        setStock({
            id: product.id,
            name: product.name,
            currentQuantity: product.quantity,
            change: "",
        });
    }

    async function handleStock(e) {
        e.preventDefault();

        await executeAction(async () => {
            if (stock.change.trim() === "") {
                throw new Error("Enter a quantity change");
            }

            const change = Number(stock.change);

            if (!Number.isSafeInteger(change)) {
                throw new Error("Change must be a whole number");
            }

            await sendRequest(`${API}/${stock.id}/quantity`, {
                method: "PATCH",
                body: JSON.stringify({ change }),
            });

            setStock(null);
        }, "Stock updated successfully!");
    }

    async function handleToggle(product) {
        const action = product.active ? "deactivate" : "activate";

        await executeAction(async () => {
            await sendRequest(`${API}/${product.id}/${action}`, {
                method: "PATCH",
            });
        }, `Product ${action}d successfully!`);
    }

    return (
        <div className="products-page">
            <div className="products-header">
                <h1>Products</h1>
                <p>Manage your shop products and inventory.</p>
            </div>

            {message && (
                <div className={`products-message ${message.type}`}>
                    {message.text}
                </div>
            )}

            <section className="products-card">
                <h2>Add New Product</h2>

                <form onSubmit={handleAdd} className="products-form">
                    <input
                        type="text"
                        placeholder="Product Name"
                        value={form.name}
                        maxLength={100}
                        required
                        onChange={(e) =>
                            setForm({ ...form, name: e.target.value })
                        }
                    />

                    <input
                        type="number"
                        placeholder="Price"
                        min="0"
                        step="0.01"
                        value={form.price}
                        required
                        onChange={(e) =>
                            setForm({ ...form, price: e.target.value })
                        }
                    />

                    <input
                        type="number"
                        placeholder="Quantity"
                        min="0"
                        step="1"
                        value={form.quantity}
                        required
                        onChange={(e) =>
                            setForm({ ...form, quantity: e.target.value })
                        }
                    />

                    <button disabled={busy} className="primary-button">
                        Add Product
                    </button>
                </form>
            </section>

            <section className="products-card">
                <h2>Product Inventory</h2>

                <div className="products-table-wrapper">
                    <table className="products-table">
                        <thead>
                        <tr>
                            <th>ID</th>
                            <th>Name</th>
                            <th>Price</th>
                            <th>Quantity</th>
                            <th>Status</th>
                            <th>Actions</th>
                        </tr>
                        </thead>

                        <tbody>
                        {loading ? (
                            <tr>
                                <td colSpan={6}>Loading products...</td>
                            </tr>
                        ) : products.length === 0 ? (
                            <tr>
                                <td colSpan={6}>No products found</td>
                            </tr>
                        ) : (
                            products.map((product) => (
                                <tr key={product.id}>
                                    <td>{product.id}</td>
                                    <td>{product.name}</td>
                                    <td>
                                        {Number(product.price).toFixed(2)} JOD
                                    </td>
                                    <td>{product.quantity}</td>
                                    <td>
                      <span
                          className={
                              product.active
                                  ? "status-active"
                                  : "status-inactive"
                          }
                      >
                        {product.active ? "Active" : "Inactive"}
                      </span>
                                    </td>
                                    <td>
                                        <div className="products-actions">
                                            <button
                                                type="button"
                                                disabled={busy}
                                                onClick={() => openEdit(product)}
                                            >
                                                Edit
                                            </button>

                                            <button
                                                type="button"
                                                disabled={busy}
                                                onClick={() => openStock(product)}
                                            >
                                                Stock
                                            </button>

                                            <button
                                                type="button"
                                                disabled={busy}
                                                onClick={() => handleToggle(product)}
                                                className={
                                                    product.active ? "danger-button" : ""
                                                }
                                            >
                                                {product.active
                                                    ? "Deactivate"
                                                    : "Activate"}
                                            </button>
                                        </div>
                                    </td>
                                </tr>
                            ))
                        )}
                        </tbody>
                    </table>
                </div>
            </section>

            {editing && (
                <section className="products-card">
                    <h2>Edit Product #{editing.id}</h2>

                    <form onSubmit={handleEdit} className="products-form">
                        <input
                            type="text"
                            value={editing.name}
                            maxLength={100}
                            required
                            onChange={(e) =>
                                setEditing({
                                    ...editing,
                                    name: e.target.value,
                                })
                            }
                        />

                        <input
                            type="number"
                            min="0"
                            step="0.01"
                            required
                            value={editing.price}
                            onChange={(e) =>
                                setEditing({
                                    ...editing,
                                    price: e.target.value,
                                })
                            }
                        />

                        <button className="primary-button" disabled={busy}>
                            Save Changes
                        </button>

                        <button
                            type="button"
                            disabled={busy}
                            onClick={() => setEditing(null)}
                        >
                            Cancel
                        </button>
                    </form>
                </section>
            )}

            {stock && (
                <section className="products-card">
                    <h2>Update Stock — {stock.name}</h2>

                    <p>Current Quantity: {stock.currentQuantity}</p>

                    <form onSubmit={handleStock} className="products-form">
                        <input
                            type="number"
                            step="1"
                            placeholder="Change (+10 or -5)"
                            required
                            value={stock.change}
                            onChange={(e) =>
                                setStock({
                                    ...stock,
                                    change: e.target.value,
                                })
                            }
                        />

                        <button className="primary-button" disabled={busy}>
                            Update Quantity
                        </button>

                        <button
                            type="button"
                            disabled={busy}
                            onClick={() => setStock(null)}
                        >
                            Cancel
                        </button>
                    </form>
                </section>
            )}
        </div>
    );
}

export default Products;
