
import { useEffect, useState } from "react";
import "./SalesHistory.css";

function formatMoney(amount) {
    return `${Number(amount ?? 0).toFixed(2)} JOD`;
}

function formatDate(date) {
    if (!date) return "—";
    return String(date).replace("T", " ").split(".")[0];
}

function SalesHistory() {
    const [sales, setSales] = useState([]);
    const [selectedId, setSelectedId] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    async function loadSales() {
        setLoading(true);
        setError("");

        try {
            const response = await fetch("/api/sales");

            if (!response.ok) {
                throw new Error("Failed to load sales history");
            }

            const data = await response.json();

            setSales(
                [...data].sort((a, b) => b.id - a.id)
            );
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    }

    useEffect(() => {
        loadSales();
    }, []);

    const totalRevenue = sales.reduce(
        (sum, sale) => sum + Number(sale.totalAmount),
        0
    );

    return (
        <div className="history-page">
            <header className="history-header">
                <div>
                    <h1>Sales History</h1>
                    <p>View previous invoices and their details.</p>
                </div>

                <button
                    className="history-refresh"
                    onClick={loadSales}
                    disabled={loading}
                >
                    {loading ? "Loading..." : "Refresh"}
                </button>
            </header>

            <div className="history-stats">
                <div className="history-stat">
                    <span>Total Invoices</span>
                    <strong>{sales.length}</strong>
                </div>

                <div className="history-stat">
                    <span>Total Sales Revenue</span>
                    <strong>{formatMoney(totalRevenue)}</strong>
                </div>
            </div>

            {error && (
                <div className="history-error">{error}</div>
            )}

            <section className="history-card">
                <h2>Invoices</h2>

                {loading ? (
                    <p>Loading sales...</p>
                ) : sales.length === 0 ? (
                    <p>No invoices found.</p>
                ) : (
                    <div className="history-table-wrapper">
                        <table className="history-table">
                            <thead>
                            <tr>
                                <th>Invoice ID</th>
                                <th>Employee</th>
                                <th>Date</th>
                                <th>Items</th>
                                <th>Total</th>
                                <th>Action</th>
                            </tr>
                            </thead>

                            <tbody>
                            {sales.map((sale) => (
                                <tr key={sale.id}>
                                    <td>#{sale.id}</td>
                                    <td>{sale.employeeName}</td>
                                    <td>{formatDate(sale.saleDate)}</td>
                                    <td>{sale.items?.length ?? 0}</td>
                                    <td>{formatMoney(sale.totalAmount)}</td>
                                    <td>
                                        <button
                                            className="history-view-button"
                                            onClick={() =>
                                                setSelectedId(
                                                    selectedId === sale.id
                                                        ? null
                                                        : sale.id
                                                )
                                            }
                                        >
                                            {selectedId === sale.id
                                                ? "Hide Details"
                                                : "View Details"}
                                        </button>
                                    </td>
                                </tr>
                            ))}
                            </tbody>
                        </table>
                    </div>
                )}
            </section>

            {sales
                .filter((sale) => sale.id === selectedId)
                .map((sale) => (
                    <section className="history-card" key={sale.id}>
                        <div className="history-details-header">
                            <h2>Invoice #{sale.id}</h2>

                            <button onClick={() => setSelectedId(null)}>
                                Close
                            </button>
                        </div>

                        <div className="history-invoice-info">
                            <p>
                                <strong>Employee:</strong> {sale.employeeName}
                            </p>
                            <p>
                                <strong>Date:</strong> {formatDate(sale.saleDate)}
                            </p>
                        </div>

                        <div className="history-table-wrapper">
                            <table className="history-table">
                                <thead>
                                <tr>
                                    <th>Product</th>
                                    <th>Quantity</th>
                                    <th>Unit Price</th>
                                    <th>Line Total</th>
                                </tr>
                                </thead>

                                <tbody>
                                {(sale.items || []).map((item) => (
                                    <tr key={item.id}>
                                        <td>{item.productName}</td>
                                        <td>{item.quantity}</td>
                                        <td>{formatMoney(item.unitPrice)}</td>
                                        <td>{formatMoney(item.lineTotal)}</td>
                                    </tr>
                                ))}
                                </tbody>
                            </table>
                        </div>

                        <div className="history-totals">
                            <div>
                                <span>Subtotal</span>
                                <strong>{formatMoney(sale.subtotal)}</strong>
                            </div>

                            <div>
                <span>
                  Discount ({sale.discountPercent}%)
                </span>
                                <strong>
                                    -{formatMoney(sale.discountAmount)}
                                </strong>
                            </div>

                            <div className="history-final-total">
                                <span>Final Total</span>
                                <strong>
                                    {formatMoney(sale.totalAmount)}
                                </strong>
                            </div>
                        </div>
                    </section>
                ))}
        </div>
    );
}

export default SalesHistory;
