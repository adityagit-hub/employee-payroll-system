import { useEffect, useState } from "react";
import api from "../api/axios";

const initialForm = {
    firstName: "",
    lastName: "",
    email: "",
    phone: "",
    departmentId: "",
    jobTitle: "",
    joiningDate: "",
    employmentStatus: "ACTIVE"
};

function EmployeeForm({ employee, onSuccess, onCancel }) {

    const [form, setForm] = useState(
        employee
            ? {
                firstName: employee.firstName,
                lastName: employee.lastName,
                email: employee.email,
                phone: employee.phone || "",
                departmentId: employee.departmentId,
                jobTitle: employee.jobTitle,
                joiningDate: employee.joiningDate,
                employmentStatus: employee.employmentStatus
            }
            : { ...initialForm }
    );

    const [departments, setDepartments] = useState([]);
    const [error, setError] = useState("");
    const [saving, setSaving] = useState(false);
    const [loadingDepartments, setLoadingDepartments] = useState(true);

    // Retrieve active departments

    useEffect(() => {

        const fetchDepartments = async () => {

            try {

                const response = await api.get("/departments/active");

                setDepartments(response.data);

            } catch (err) {

                setError("Failed to load departments");

            } finally {

                setLoadingDepartments(false);
            }
        };

        fetchDepartments();

    }, []);

    // Handle input changes

    const handleChange = (e) => {

        const { name, value } = e.target;

        setForm(previous => ({
            ...previous,
            [name]: value
        }));
    };

    // Add or update employee

    const handleSubmit = async (e) => {

        e.preventDefault();

        setSaving(true);
        setError("");

        const payload = {
            ...form,
            departmentId: Number(form.departmentId),
            phone: form.phone.trim() || null
        };

        try {

            if (employee) {

                await api.put(
                    `/employees/${employee.id}`,
                    payload
                );

            } else {

                await api.post("/employees", payload);
            }

            onSuccess();

        } catch (err) {

            const data = err.response?.data;

            setError(
                data?.messages
                    ? Object.values(data.messages).join(", ")
                    : data?.message || "Failed to save employee"
            );

        } finally {

            setSaving(false);
        }
    };

    return (
        <form
            className="employee-form"
            onSubmit={handleSubmit}
        >

            <h2>
                {employee ? "Edit Employee" : "Add Employee"}
            </h2>

            {error && (
                <div className="error-message">{error}</div>
            )}

            <div className="form-grid">

                <label>
                    First Name
                    <input
                        name="firstName"
                        value={form.firstName}
                        onChange={handleChange}
                        required
                    />
                </label>

                <label>
                    Last Name
                    <input
                        name="lastName"
                        value={form.lastName}
                        onChange={handleChange}
                        required
                    />
                </label>

                <label>
                    Email
                    <input
                        type="email"
                        name="email"
                        value={form.email}
                        onChange={handleChange}
                        required
                    />
                </label>

                <label>
                    Phone
                    <input
                        type="tel"
                        name="phone"
                        value={form.phone}
                        onChange={handleChange}
                        pattern="[0-9]{10}"
                        maxLength={10}
                    />
                </label>

                <label>
                    Department
                    <select
                        name="departmentId"
                        value={form.departmentId}
                        onChange={handleChange}
                        required
                    >
                        <option value="">
                            Select Department
                        </option>

                        {employee &&
                            !departments.some(
                                dept => dept.id === employee.departmentId
                            ) && (
                                <option value={employee.departmentId}>
                                    {employee.departmentName}
                                </option>
                            )
                        }

                        {departments.map(dept => (
                            <option
                                key={dept.id}
                                value={dept.id}
                            >
                                {dept.name}
                            </option>
                        ))}
                    </select>
                </label>

                <label>
                    Job Title
                    <input
                        name="jobTitle"
                        value={form.jobTitle}
                        onChange={handleChange}
                        required
                    />
                </label>

                <label>
                    Joining Date
                    <input
                        type="date"
                        name="joiningDate"
                        value={form.joiningDate}
                        onChange={handleChange}
                        required
                    />
                </label>

                <label>
                    Employment Status
                    <select
                        name="employmentStatus"
                        value={form.employmentStatus}
                        onChange={handleChange}
                        required
                    >
                        <option value="ACTIVE">Active</option>
                        <option value="INACTIVE">Inactive</option>
                        <option value="ON_LEAVE">On Leave</option>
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
                    disabled={saving || loadingDepartments}
                >
                    {saving
                        ? "Saving..."
                        : employee
                            ? "Update Employee"
                            : "Save Employee"}
                </button>

            </div>

        </form>
    );
}

export default EmployeeForm;