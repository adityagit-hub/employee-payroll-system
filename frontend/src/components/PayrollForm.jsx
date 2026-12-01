import { useEffect, useState } from "react";
import api from "../api/axios";

function PayrollForm({ onSuccess, onCancel }) {

    const today = new Date();

    const [form, setForm] = useState({
        employeeId: "",
        year: today.getFullYear(),
        month: today.getMonth() + 1
    });

    const [employees, setEmployees] = useState([]);
    const [loading, setLoading] = useState(true);
    const [saving, setSaving] = useState(false);
    const [error, setError] = useState("");

    const months = [
        "January", "February", "March",
        "April", "May", "June",
        "July", "August", "September",
        "October", "November", "December"
    ];

    useEffect(() => {

        const fetchEmployees = async () => {

            try {

                const response = await api.get("/employees", {
                    params: {
                        page: 0,
                        size: 100
                    }
                });

                setEmployees(
                    response.data.content.filter(
                        employee =>
                            employee.employmentStatus !== "INACTIVE"
                    )
                );

            } catch (err) {

                setError("Failed to load employees");

            } finally {

                setLoading(false);
            }
        };

        fetchEmployees();

    }, []);

    const handleChange = (e) => {

        const { name, value } = e.target;

        setForm(previous => ({
            ...previous,
            [name]: value
        }));
    };

    const handleSubmit = async (e) => {

        e.preventDefault();

        setSaving(true);
        setError("");

        try {

            await api.post("/payrolls", {
                employeeId: Number(form.employeeId),
                year: Number(form.year),
                month: Number(form.month)
            });

            onSuccess();

        } catch (err) {

            const data = err.response?.data;

            setError(
                data?.messages
                    ? Object.values(data.messages).join(", ")
                    : data?.message || "Failed to generate payroll"
            );

        } finally {

            setSaving(false);
        }
    };

    return (
        <form className="employee-form" onSubmit={handleSubmit}>

            <h2>Generate Monthly Payroll</h2>

            {error && (
                <div className="error-message">{error}</div>
            )}

            <div className="form-grid">

                <label>
                    Employee

                    <select
                        name="employeeId"
                        value={form.employeeId}
                        onChange={handleChange}
                        required
                    >
                        <option value="">Select Employee</option>

                        {employees.map(employee => (

                            <option
                                key={employee.id}
                                value={employee.id}
                            >
                                {employee.firstName} {employee.lastName}
                                {" - "}{employee.departmentName}
                            </option>

                        ))}

                    </select>
                </label>

                <label>
                    Year

                    <input
                        type="number"
                        name="year"
                        value={form.year}
                        onChange={handleChange}
                        min={1900}
                        max={today.getFullYear()}
                        required
                    />
                </label>

                <label>
                    Month

                    <select
                        name="month"
                        value={form.month}
                        onChange={handleChange}
                        required
                    >
                        {months.map((month, index) => (

                            <option
                                key={month}
                                value={index + 1}
                            >
                                {month}
                            </option>

                        ))}
                    </select>
                </label>

            </div>

            <div className="form-actions">

                <button
                    type="button"
                    className="secondary-button"
                    onClick={onCancel}
                    disabled={saving}
                >
                    Cancel
                </button>

                <button
                    type="submit"
                    disabled={saving || loading}
                >
                    {saving ? "Generating..." : "Generate Payroll"}
                </button>

            </div>

        </form>
    );
}

export default PayrollForm;