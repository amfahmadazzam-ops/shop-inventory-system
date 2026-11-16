
import { useEffect, useState } from "react";
import "./NewSale.css";

async function apiRequest(url, options = {}) {
    const response = await fetch(url, {
        ...options,
        headers: {
            ...(options.body
                ? { "Content-Type": "application/json" }
                : {}),
            ...options.headers,
        },
    });

    const data = await response.json().catch(() => null);

    if (!response.ok) {
        const details = data?.fields
            ? Object.values(data.fields).join(", ")
            : data?.message;

        throw new Error(details || "Request failed");
    }

    return data;
}

function NewSale() {
    const [products, setProducts] = useState([]);
    const [employees, setEmployees] = useState([]);

    const [employeeId, setEmployeeId] = useState("");
    const [lines, setLines] = useState([
        { productId: "", quantity: "1" },
    ]);
    const [discountPercent, setDiscountPercent] = useState("0");

    const [loading, setLoading] = useState(true);
    const [saving, setSaving] = useState(false);
    const [message, setMessage] = useState(null);
    const [lastSale, setLastSale] = useState(null);

    useEffect(() => {
        let active = true;

        Promise.all([
            apiRequest("/api/products"),
            apiRequest("/api/employees"),
        ])
            .then(([productData, employeeData]) => {
                if (!active) return;
                setProducts(productData);
                setEmployees(employeeData);
            })
            .catch((error) => {
                if (active) {
                    setMessage({
                        type: "error",
                        text: error.message,
                    });
                }
            })
            .finally(() => {
                if (active) setLoading(false);
            });

        return () => {
            active = false;
        };
    }, []);

    const availableProducts = products.filter(
        (product) => product.active && product.quantity > 0
    );

    const activeEmployees = employees.filter(
        (employee) => employee.active
    );

    function updateLine(index, field, value) {
        setLines((previous) =>
            previous.map((line, i) =>
                i === index ? { ...line, [field]: value } : line
            )
        );
    }

    function addLine() {
        setLines((previous) => [
            ...previous,
            { productId: "", quantity: "1" },
        ]);
    }

    function removeLine(index) {
        setLines((previous) =>
            previous.filter((_, i) => i !== index)
        );
    }

    function getProduct(productId) {
        return products.find(
            (product) => String(product.id) === String(productId)
        );
    }

    function lineTotal(line) {
        const product = getProduct(line.productId);

        if (!product) return 0;

        return Number(product.price) * Number(line.quantity || 0);
    }

    const subtotal = lines.reduce(
        (total, line) => total + lineTotal(line),
        0
    );

    const discountValue = Number(discountPercent) || 0;
    const discountAmount = subtotal * discountValue / 100;
    const finalTotal = subtotal - discountAmount;

    async function handleCreateSale(event) {
        event.preventDefault();

        setMessage(null);
        setLastSale(null);

        if (!employeeId) {
            setMessage({
                type: "error",
                text: "Please select an employee",
            });
            return;
        }

        if (lines.length === 0) {
            setMessage({
                type: "error",
                text: "Invoice must contain at least one product",
            });
            return;
        }

        if (
            discountPercent.trim() === "" ||
            !Number.isFinite(Number(discountPercent)) ||
            discountValue < 0 ||
            discountValue > 50 ||
            !/^\d+(\.\d{1,2})?$/.test(discountPercent)
        ) {
            setMessage({
                type: "error",
                text: "Discount must be between 0 and 50 percent",
            });
            return;
        }

        const productIds = new Set();

        for (const line of lines) {
            const product = getProduct(line.productId);
            const quantity = Number(line.quantity);

            if (!product || !product.active) {
                setMessage({
                    type: "error",
                    text: "Please select a valid product",
                });
                return;
            }

            if (productIds.has(product.id)) {
                setMessage({
                    type: "error",
                    text: "The same product cannot appear twice",
                });
                return;
            }

            productIds.add(product.id);

            if (!Number.isSafeInteger(quantity) || quantity <= 0) {
                setMessage({
                    type: "error",
                    text: "Quantity must be a positive whole number",
                });
                return;
            }

            if (quantity > product.quantity) {
                setMessage({
                    type: "error",
                    text: `Insufficient stock for ${product.name}`,
                });
                return;
            }
        }

        const request = {
            employeeId: Number(employeeId),
            items: lines.map((line) => ({
                productId: Number(line.productId),
                quantity: Number(line.quantity),
            })),
            discountPercent: discountValue,
        };

        setSaving(true);

        try {
            const savedSale = await apiRequest("/api/sales", {
                method: "POST",
                body: JSON.stringify(request),
            });

            setLastSale(savedSale);
            setMessage({
                type: "success",
                text: "Invoice created successfully!",
            });

            setLines([{ productId: "", quantity: "1" }]);
            setDiscountPercent("0");

            try {
                const updatedProducts = await apiRequest("/api/products");
                setProducts(updatedProducts);
            } catch {
                setMessage({
                    type: "success",
                    text: "Invoice saved! Refresh the page to update stock.",
                });
            }
        } catch (error) {
            setMessage({
                type: "error",
                text: error.message,
            });
        } finally {
            setSaving(false);
        }
    }

    return (
        <div className="sale-page">
            <header className="sale-header">
                <h1>New Sale</h1>
                <p>Create an invoice with multiple products.</p>
            </header>

            {message && (
                <div className={`sale-message ${message.type}`}>
                    {message.text}
                </div>
            )}

            {loading ? (
                <section className="sale-card">
                    <p>Loading products and employees...</p>
                </section>
            ) : (
                <form onSubmit={handleCreateSale}>
                    <section className="sale-card">
                        <h2>Invoice Information</h2>

                        <label htmlFor="sale-employee">Employee</label>
                        <select
                            id="sale-employee"
                            value={employeeId}
                            onChange={(e) => setEmployeeId(e.target.value)}
                            required
                        >
                            <option value="">Select Employee</option>

                            {activeEmployees.map((employee) => (
                                <option key={employee.id} value={employee.id}>
                                    {employee.name}
                                </option>
                            ))}
                        </select>

                        {activeEmployees.length === 0 && (
                            <p className="sale-hint">
                                Add an active employee before creating a sale.
                            </p>
                        )}
                    </section>

                    <section className="sale-card">
                        <div className="sale-section-header">
                            <h2>Invoice Products</h2>

                            <button
                                type="button"
                                className="sale-add-line"
                                onClick={addLine}
                                disabled={
                                    saving ||
                                    lines.length >= availableProducts.length
                                }
                            >
                                + Add Product
                            </button>
                        </div>

                        {lines.map((line, index) => {
                            const product = getProduct(line.productId);

                            return (
                                <div className="sale-line" key={index}>
                                    <div className="sale-field">
                                        <label>Product</label>

                                        <select
                                            value={line.productId}
                                            required
                                            onChange={(e) =>
                                                updateLine(
                                                    index,
                                                    "productId",
                                                    e.target.value
                                                )
                                            }
                                        >
                                            <option value="">Select Product</option>

                                            {availableProducts.map((p) => (
                                                <option
                                                    key={p.id}
                                                    value={p.id}
                                                    disabled={lines.some(
                                                        (other, i) =>
                                                            i !== index &&
                                                            other.productId === String(p.id)
                                                    )}
                                                >
                                                    {p.name} — {p.price} JOD
                                                </option>
                                            ))}
                                        </select>
                                    </div>

                                    <div className="sale-field">
                                        <label>Quantity</label>

                                        <input
                                            type="number"
                                            min="1"
                                            step="1"
                                            max={product?.quantity}
                                            required
                                            value={line.quantity}
                                            onChange={(e) =>
                                                updateLine(
                                                    index,
                                                    "quantity",
                                                    e.target.value
                                                )
                                            }
                                        />
                                    </div>

                                    <div className="sale-line-total">
                                        <span>Line Total</span>
                                        <strong>
                                            {lineTotal(line).toFixed(2)} JOD
                                        </strong>
                                    </div>

                                    <button
                                        type="button"
                                        className="sale-remove"
                                        disabled={saving || lines.length === 1}
                                        onClick={() => removeLine(index)}
                                    >
                                        Remove
                                    </button>

                                    {product && (
                                        <small className="sale-stock-hint">
                                            Available stock: {product.quantity}
                                        </small>
                                    )}
                                </div>
                            );
                        })}

                        {availableProducts.length === 0 && (
                            <p className="sale-hint">
                                No products are currently available for sale.
                            </p>
                        )}
                    </section>

                    <section className="sale-card">
                        <h2>Discount & Total</h2>

                        <div className="sale-discount-field">
                            <label htmlFor="sale-discount">
                                Discount Percentage
                            </label>

                            <input
                                id="sale-discount"
                                type="number"
                                min="0"
                                max="50"
                                step="0.01"
                                required
                                value={discountPercent}
                                onChange={(e) =>
                                    setDiscountPercent(e.target.value)
                                }
                            />
                        </div>

                        <div className="sale-summary">
                            <div>
                                <span>Subtotal</span>
                                <strong>{subtotal.toFixed(2)} JOD</strong>
                            </div>

                            <div>
                                <span>Discount ({discountValue}%)</span>
                                <strong>
                                    -{discountAmount.toFixed(2)} JOD
                                </strong>
                            </div>

                            <div className="sale-grand-total">
                                <span>Final Total</span>
                                <strong>
                                    {finalTotal.toFixed(2)} JOD
                                </strong>
                            </div>
                        </div>

                        <button
                            type="submit"
                            className="sale-submit"
                            disabled={
                                saving ||
                                loading ||
                                activeEmployees.length === 0 ||
                                availableProducts.length === 0
                            }
                        >
                            {saving ? "Saving Invoice..." : "Create Invoice"}
                        </button>
                    </section>
                </form>
            )}

            {lastSale && (
                <section className="sale-card sale-result">
                    <h2>Invoice Created</h2>

                    <div className="sale-result-info">
                        <p><strong>Invoice ID:</strong> {lastSale.id}</p>
                        <p><strong>Employee:</strong> {lastSale.employeeName}</p>
                        <p><strong>Date:</strong> {lastSale.saleDate}</p>
                    </div>

                    <div className="sale-result-items">
                        {lastSale.items.map((item) => (
                            <div key={item.id}>
                <span>
                  {item.productName} × {item.quantity}
                </span>
                                <strong>{item.lineTotal} JOD</strong>
                            </div>
                        ))}
                    </div>

                    <div className="sale-summary">
                        <div>
                            <span>Subtotal</span>
                            <strong>{lastSale.subtotal} JOD</strong>
                        </div>

                        <div>
                            <span>Discount</span>
                            <strong>-{lastSale.discountAmount} JOD</strong>
                        </div>

                        <div className="sale-grand-total">
                            <span>Total Paid</span>
                            <strong>{lastSale.totalAmount} JOD</strong>
                        </div>
                    </div>
                </section>
            )}
        </div>
    );
}

export default NewSale;
