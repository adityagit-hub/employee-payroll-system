import {
    BrowserRouter,
    Routes,
    Route,
    Navigate
} from "react-router-dom";

import Login from "./pages/Login";
import Dashboard from "./pages/Dashboard";
import Layout from "./components/Layout";
import Employees from "./pages/Employees";
import Departments from "./pages/Departments";
import SalaryStructures from "./pages/SalaryStructures";
import Payroll from "./pages/Payroll";
import Payslip from "./pages/Payslip";

import "./App.css";

function ProtectedRoute({ children }) {

    const token = localStorage.getItem("token");

    return token
        ? children
        : <Navigate to="/login" replace />;
}

function App() {

    return (
        <BrowserRouter>

            <Routes>

                <Route
                    path="/login"
                    element={<Login />}
                />

                <Route
                    element={
                        <ProtectedRoute>
                            <Layout />
                        </ProtectedRoute>
                    }
                >

                    <Route
                        path="/"
                        element={<Navigate to="/dashboard" replace />}
                    />

                    <Route
                        path="/dashboard"
                        element={<Dashboard />}
                    />

                    <Route
                        path="/employees"
                        element={<Employees />}
                    />

                    <Route
                        path="/departments"
                        element={<Departments />}
                    />

                    <Route
                        path="/salary-structures"
                        element={<SalaryStructures />}
                    />

                    <Route
                        path="/payroll"
                        element={<Payroll />}
                    />

                    <Route
                        path="/payroll/:id/payslip"
                        element={<Payslip />}
                    />

                </Route>

                <Route
                    path="*"
                    element={<Navigate to="/" replace />}
                />

            </Routes>

        </BrowserRouter>
    );
}

export default App;