import { useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../api/axios";

function Login() {

    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);

    const navigate = useNavigate();

    const handleLogin = async (e) => {

        e.preventDefault();

        setError("");
        setLoading(true);

        try {

            const response = await api.post("/auth/login", {
                email,
                password
            });

            const data = response.data;

            localStorage.setItem("token", data.token);

            localStorage.setItem("user", JSON.stringify({
                id: data.userId,
                name: data.name,
                email: data.email,
                role: data.role
            }));

            navigate("/dashboard", { replace: true });

        } catch (err) {

            setError(
                err.response?.status === 401
                    ? "Invalid email or password"
                    : "Unable to login. Please try again."
            );

        } finally {

            setLoading(false);
        }
    };

    return (
        <div className="login-container">

            <form className="login-card" onSubmit={handleLogin}>

                <h1>Payroll System</h1>

                <p>Sign in to your account</p>

                {error && (
                    <div className="error-message">
                        {error}
                    </div>
                )}

                <label>Email address</label>

                <input
                    type="email"
                    placeholder="Enter your email"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    required
                />

                <label>Password</label>

                <input
                    type="password"
                    placeholder="Enter your password"
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    required
                />

                <button type="submit" disabled={loading}>
                    {loading ? "Signing in..." : "Sign In"}
                </button>

            </form>

        </div>
    );
}

export default Login;