
import { useEffect, useState } from "react";
import "./Employees.css";

const API = "/api/employees";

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

function Employees() {
    const [employees, setEmployees] = useState([]);
    const [form, setForm] = useState({
        name: "",
        phone: "",
    });

    const [editing, setEditing] = useState(null);
    const [loading, setLoading] = useState(true);
    const [busy, setBusy] = useState(false);
    const [message, setMessage] = useState(null);

    useEffect(() => {
        let active = true;

        apiRequest(API)
            .then((data) => {
                if (active) setEmployees(data);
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

    async function executeAction(action, successMessage) {
        setBusy(true);
        setMessage(null);

        try {
            await action();

            const updatedEmployees = await apiRequest(API);
            setEmployees(updatedEmployees);

            setMessage({
                type: "success",
                text: successMessage,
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
            await apiRequest(API, {
                method: "POST",
                body: JSON.stringify({
                    name: form.name.trim(),
                    phone: form.phone.trim(),
                }),
            });

            setForm({ name: "", phone: "" });
        }, "Employee added successfully!");
    }

    function openEdit(employee) {
        setEditing({
            id: employee.id,
            name: employee.name,
            phone: employee.phone || "",
        });
    }

    async function handleEdit(e) {
        e.preventDefault();

        await executeAction(async () => {
            await apiRequest(`${API}/${editing.id}`, {
                method: "PUT",
                body: JSON.stringify({
                    name: editing.name.trim(),
                    phone: editing.phone.trim(),
                }),
            });

            setEditing(null);
        }, "Employee updated successfully!");
    }

    async function handleToggle(employee) {
        const action = employee.active
            ? "deactivate"
            : "activate";

        await executeAction(async () => {
            await apiRequest(`${API}/${employee.id}/${action}`, {
                method: "PATCH",
            });
        }, employee.active
            ? "Employee deactivated successfully!"
            : "Employee activated successfully!");
    }

    return (
        <div className="employees-page">
            <header className="employees-header">
                <h1>Employees</h1>
                <p>Manage your shop employees.</p>
            </header>

            {message && (
                <div className={`employees-message ${message.type}`}>
                    {message.text}
                </div>
            )}

            <section className="employees-card">
                <h2>Add New Employee</h2>

                <form className="employees-form" onSubmit={handleAdd}>
                    <input
                        type="text"
                        placeholder="Employee Name"
                        required
                        maxLength={100}
                        value={form.name}
                        onChange={(e) =>
                            setForm({ ...form, name: e.target.value })
                        }
                    />

                    <input
                        type="tel"
                        placeholder="Phone Number"
                        maxLength={20}
                        value={form.phone}
                        onChange={(e) =>
                            setForm({ ...form, phone: e.target.value })
                        }
                    />

                    <button className="employee-primary" disabled={busy}>
                        Add Employee
                    </button>
                </form>
            </section>

            <section className="employees-card">
                <h2>Employee List</h2>

                <div className="employees-table-wrapper">
                    <table className="employees-table">
                        <thead>
                        <tr>
                            <th>ID</th>
                            <th>Name</th>
                            <th>Phone</th>
                            <th>Status</th>
                            <th>Actions</th>
                        </tr>
                        </thead>

                        <tbody>
                        {loading ? (
                            <tr>
                                <td colSpan={5}>Loading employees...</td>
                            </tr>
                        ) : employees.length === 0 ? (
                            <tr>
                                <td colSpan={5}>No employees found</td>
                            </tr>
                        ) : (
                            employees.map((employee) => (
                                <tr key={employee.id}>
                                    <td>{employee.id}</td>
                                    <td>{employee.name}</td>
                                    <td>{employee.phone || "—"}</td>
                                    <td>
                      <span className={
                          employee.active
                              ? "employee-active"
                              : "employee-inactive"
                      }>
                        {employee.active ? "Active" : "Inactive"}
                      </span>
                                    </td>
                                    <td>
                                        <div className="employee-actions">
                                            <button
                                                type="button"
                                                disabled={busy}
                                                onClick={() => openEdit(employee)}
                                            >
                                                Edit
                                            </button>

                                            <button
                                                type="button"
                                                disabled={busy}
                                                className={
                                                    employee.active ? "employee-danger" : ""
                                                }
                                                onClick={() => handleToggle(employee)}
                                            >
                                                {employee.active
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
                <section className="employees-card">
                    <h2>Edit Employee #{editing.id}</h2>

                    <form className="employees-form" onSubmit={handleEdit}>
                        <input
                            type="text"
                            required
                            maxLength={100}
                            value={editing.name}
                            onChange={(e) =>
                                setEditing({
                                    ...editing,
                                    name: e.target.value,
                                })
                            }
                        />

                        <input
                            type="tel"
                            maxLength={20}
                            value={editing.phone}
                            onChange={(e) =>
                                setEditing({
                                    ...editing,
                                    phone: e.target.value,
                                })
                            }
                        />

                        <button className="employee-primary" disabled={busy}>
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
        </div>
    );
}

export default Employees;
