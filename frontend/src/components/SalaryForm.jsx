import { useEffect, useState } from "react";
import api from "../api/axios";

const earnings = [
    { name: "basicSalary", label: "Basic Salary" },
    { name: "hra", label: "HRA" },
    { name: "transportAllowance", label: "Transport Allowance" },
    { name: "medicalAllowance", label: "Medical Allowance" },
    { name: "otherAllowances", label: "Other Allowances" }
];

const deductions = [
    { name: "providentFund", label: "Provident Fund" },
    { name: "professionalTax", label: "Professional Tax" },
    { name: "incomeTax", label: "Income Tax" },
    { name: "otherDeductions", label: "Other Deductions" }
];

const salaryFields = [...earnings, ...deductions];

function SalaryForm({ salary, onSuccess, onCancel }) {

    const [form, setForm] = useState({
        employeeId: salary?.employeeId || "",
        basicSalary: salary?.basicSalary || "",
        hra: salary?.hra ?? 0,
        transportAllowance: salary?.transportAllowance ?? 0,
        medicalAllowance: salary?.medicalAllowance ?? 0,
        otherAllowances: salary?.otherAllowances ?? 0,
        providentFund: salary?.providentFund ?? 0,
        professionalTax: salary?.professionalTax ?? 0,
        incomeTax: salary?.incomeTax ?? 0,
        otherDeductions: salary?.otherDeductions ?? 0,
        effectiveFrom: ""
    });

    const [employees, setEmployees] = useState([]);
    const [revisionReason, setRevisionReason] = useState("");
    const [error, setError] = useState("");
    const [saving, setSaving] = useState(false);

    // Load employees for the dropdown

    useEffect(() => {

        if (salary) return;

        const fetchEmployees = async () => {

            try {

                const response = await api.get("/employees", {
                    params: {
                        page: 0,
                        size: 100
                    }
                });

                setEmployees(response.data.content);

            } catch (err) {

                setError("Failed to load employees");
            }
        };

        fetchEmployees();

    }, [salary]);

    // Handle form changes

    const handleChange = (e) => {

        const { name, value } = e.target;

        setForm(previous => ({
            ...previous,
            [name]: value
        }));
    };

    // Salary calculation preview

    const grossSalary = earnings.reduce(
        (total, field) => total + Number(form[field.name] || 0),
        0
    );

    const totalDeductions = deductions.reduce(
        (total, field) => total + Number(form[field.name] || 0),
        0
    );

    const netSalary = grossSalary - totalDeductions;

    // Create or revise salary

    const handleSubmit = async (e) => {

        e.preventDefault();
        setError("");

        if (netSalary < 0) {
            setError("Deductions cannot exceed gross salary");
            return;
        }

        setSaving(true);

        const payload = {
            employeeId: Number(form.employeeId),
            effectiveFrom: form.effectiveFrom
        };

        salaryFields.forEach(field => {
            payload[field.name] = Number(form[field.name] || 0);
        });

        try {

            if (salary) {

                await api.post(
                    `/salary-structures/${salary.id}/revisions`,
                    {
                        salary: payload,
                        revisionReason: revisionReason.trim()
                    }
                );

            } else {

                await api.post("/salary-structures", payload);
            }

            onSuccess();

        } catch (err) {

            const data = err.response?.data;

            setError(
                data?.messages
                    ? Object.values(data.messages).join(", ")
                    : data?.message || "Failed to save salary"
            );

        } finally {

            setSaving(false);
        }
    };

    return (
        <form className="employee-form" onSubmit={handleSubmit}>

            <h2>
                {salary ? "Revise Salary" : "Create Salary Structure"}
            </h2>

            {error && (
                <div className="error-message">{error}</div>
            )}

            <div className="form-grid">

                <label>
                    Employee

                    {salary ? (

                        <input
                            value={salary.employeeName}
                            disabled
                        />

                    ) : (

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

                    )}
                </label>

                <label>
                    Effective From
                    <input
                        type="date"
                        name="effectiveFrom"
                        value={form.effectiveFrom}
                        onChange={handleChange}
                        required
                    />
                </label>

            </div>

            <h3>Earnings</h3>

            <div className="form-grid">

                {earnings.map(field => (

                    <label key={field.name}>

                        {field.label}

                        <input
                            type="number"
                            name={field.name}
                            value={form[field.name]}
                            onChange={handleChange}
                            min={field.name === "basicSalary" ? 0.01 : 0}
                            step="0.01"
                            required={field.name === "basicSalary"}
                        />

                    </label>

                ))}

            </div>

            <h3>Deductions</h3>

            <div className="form-grid">

                {deductions.map(field => (

                    <label key={field.name}>

                        {field.label}

                        <input
                            type="number"
                            name={field.name}
                            value={form[field.name]}
                            onChange={handleChange}
                            min="0"
                            step="0.01"
                        />

                    </label>

                ))}

            </div>

            {salary && (

                <div className="revision-reason form-grid">

                    <label>
                        Revision Reason

                        <textarea
                            value={revisionReason}
                            onChange={e => setRevisionReason(e.target.value)}
                            maxLength={500}
                            rows={3}
                            required
                        />
                    </label>

                </div>

            )}

            <div className="salary-preview">

                <div>
                    <p>Gross Salary</p>
                    <h3>₹{grossSalary.toFixed(2)}</h3>
                </div>

                <div>
                    <p>Total Deductions</p>
                    <h3>₹{totalDeductions.toFixed(2)}</h3>
                </div>

                <div>
                    <p>Net Salary</p>
                    <h3>₹{netSalary.toFixed(2)}</h3>
                </div>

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

                <button type="submit" disabled={saving}>
                    {saving
                        ? "Saving..."
                        : salary
                            ? "Revise Salary"
                            : "Save Salary"}
                </button>

            </div>

        </form>
    );
}

export default SalaryForm;