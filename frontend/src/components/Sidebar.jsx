import { NavLink, useNavigate } from "react-router-dom";

import {
    LayoutDashboard,
    Users,
    Building2,
    Wallet,
    Receipt,
    LogOut
} from "lucide-react";

function Sidebar() {

    const navigate = useNavigate();

    const menuItems = [
        {
            name: "Dashboard",
            path: "/dashboard",
            icon: LayoutDashboard
        },
        {
            name: "Employees",
            path: "/employees",
            icon: Users
        },
        {
            name: "Departments",
            path: "/departments",
            icon: Building2
        },
        {
            name: "Salary Structures",
            path: "/salary-structures",
            icon: Wallet
        },
        {
            name: "Payroll",
            path: "/payroll",
            icon: Receipt
        }
    ];

    const handleLogout = () => {

        localStorage.removeItem("token");
        localStorage.removeItem("user");

        navigate("/login", { replace: true });
    };

    return (
        <aside className="sidebar">

            <div className="sidebar-brand">
                <h2>Payroll System</h2>
                <p>Management Portal</p>
            </div>

            <nav className="sidebar-menu">

                {menuItems.map((item) => {

                    const Icon = item.icon;

                    return (
                        <NavLink
                            key={item.path}
                            to={item.path}
                            className={({ isActive }) =>
                                `menu-link ${isActive ? "active" : ""}`
                            }
                        >
                            <Icon size={20} />
                            <span>{item.name}</span>
                        </NavLink>
                    );
                })}

            </nav>

            <button
                className="logout-button"
                onClick={handleLogout}
            >
                <LogOut size={20} />
                Logout
            </button>

        </aside>
    );
}

export default Sidebar;