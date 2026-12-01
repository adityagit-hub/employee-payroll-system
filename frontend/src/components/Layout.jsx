import { Outlet } from "react-router-dom";
import Sidebar from "./Sidebar";

function Layout() {

    const user = JSON.parse(localStorage.getItem("user"));

    return (
        <div className="app-layout">

            <Sidebar />

            <div className="main-content">

                <header className="topbar">

                    <h3>Employee Management System</h3>

                    <div className="user-profile">

                        <div className="avatar">
                            {user?.name?.charAt(0).toUpperCase()}
                        </div>

                        <div>
                            <strong>{user?.name}</strong>
                            <p>{user?.role}</p>
                        </div>

                    </div>

                </header>

                <main className="page-content">
                    <Outlet />
                </main>

            </div>

        </div>
    );
}

export default Layout;