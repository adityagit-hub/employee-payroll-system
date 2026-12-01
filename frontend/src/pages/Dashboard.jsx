import { useEffect, useState } from "react";
import { Users, Building2, Wallet, Receipt } from "lucide-react";

import api from "../api/axios";

function Dashboard() {

    const user = JSON.parse(localStorage.getItem("user"));

    const [stats, setStats] = useState({
        employees: 0,
        departments: 0,
        salaryStructures: 0,
        payrolls: 0
    });

    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    useEffect(() => {

        const fetchDashboardData = async () => {

            try {

                const [
                    employees,
                    departments,
                    salaries,
                    payrolls
                ] = await Promise.all([

                    api.get("/employees?size=1"),
                    api.get("/departments"),
                    api.get("/salary-structures?size=1"),
                    api.get("/payrolls?size=1")

                ]);

                setStats({
                    employees: employees.data.totalElements,
                    departments: departments.data.length,
                    salaryStructures: salaries.data.totalElements,
                    payrolls: payrolls.data.totalElements
                });

            } catch (err) {

                setError("Failed to load dashboard data");
                console.error(err);

            } finally {

                setLoading(false);
            }
        };

        fetchDashboardData();

    }, []);

    const cards = [
        {
            title: "Total Employees",
            value: stats.employees,
            icon: Users,
            color: "blue"
        },
        {
            title: "Departments",
            value: stats.departments,
            icon: Building2,
            color: "green"
        },
        {
            title: "Salary Structures",
            value: stats.salaryStructures,
            icon: Wallet,
            color: "purple"
        },
        {
            title: "Payroll Records",
            value: stats.payrolls,
            icon: Receipt,
            color: "orange"
        }
    ];

    return (
        <div className="dashboard">

            <div className="page-heading">
                <h1>Dashboard</h1>
                <p>Welcome back, {user?.name}</p>
            </div>

            {loading && <p>Loading dashboard...</p>}

            {error && (
                <div className="error-message">
                    {error}
                </div>
            )}

            {!loading && !error && (

                <div className="stats-grid">

                    {cards.map((card) => {

                        const Icon = card.icon;

                        return (
                            <div
                                className="stat-card"
                                key={card.title}
                            >

                                <div>
                                    <p>{card.title}</p>
                                    <h2>{card.value}</h2>
                                </div>

                                <div className={`stat-icon ${card.color}`}>
                                    <Icon size={26} />
                                </div>

                            </div>
                        );
                    })}

                </div>
            )}

        </div>
    );
}

export default Dashboard;