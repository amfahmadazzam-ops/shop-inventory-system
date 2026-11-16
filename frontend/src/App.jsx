
import { useState } from "react";
import "./App.css";

import Products from "./components/Products";
import Employees from "./components/Employees";
import NewSale from "./components/NewSale";
import SalesHistory from "./components/SalesHistory";

function App() {
    const [activePage, setActivePage] = useState("Products");

    return (
        <div className="app-layout">
            <aside className="sidebar">
                <h2>Shop System</h2>

                <nav>
                    <button onClick={() => setActivePage("Products")}>
                        Products
                    </button>

                    <button onClick={() => setActivePage("Employees")}>
                        Employees
                    </button>

                    <button onClick={() => setActivePage("New Sale")}>
                        New Sale
                    </button>

                    <button onClick={() => setActivePage("Sales History")}>
                        Sales History
                    </button>
                </nav>
            </aside>

            <main className="main-content">
                {activePage === "Products" ? (
                    <Products />
                ) : activePage === "Employees" ? (
                    <Employees />
                ) : activePage === "New Sale" ? (
                    <NewSale />
                ) : (
                    <SalesHistory />
                )}
            </main>
        </div>
    );
}

export default App;
