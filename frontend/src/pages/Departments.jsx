import { useEffect, useState } from "react";
import { Plus, Pencil, Power } from "lucide-react";

import api from "../api/axios";
import DepartmentForm from "../components/DepartmentForm";

function Departments() {

    const [departments, setDepartments] = useState([]);

    const [showForm, setShowForm] = useState(false);
    const [editingDepartment, setEditingDepartment] = useState(null);

    const [loading, setLoading] = useState(true);
    const [updating, setUpdating] = useState(false);
    const [error, setError] = useState("");
    const [successMessage, setSuccessMessage] = useState("");

    // Fetch departments

    const fetchDepartments = async () => {

        setLoading(true);
        setError("");

        try {

            const response = await api.get("/departments/summary");

            setDepartments(response.data);

        } catch (err) {

            setError("Failed to load departments");

        } finally {

            setLoading(false);
        }
    };

    useEffect(() => {

        fetchDepartments();

    }, []);

    // Open add form

    const handleAdd = () => {

        setEditingDepartment(null);
        setSuccessMessage("");
        setError("");
        setShowForm(true);
    };

    // Open edit form

    const handleEdit = (department) => {

        setEditingDepartment(department);
        setSuccessMessage("");
        setError("");
        setShowForm(true);
    };

    // Close form

    const handleCancel = () => {

        setShowForm(false);
        setEditingDepartment(null);
    };

    // After saving

    const handleSuccess = () => {

        setSuccessMessage(
            editingDepartment
                ? "Department updated successfully"
                : "Department added successfully"
        );

        handleCancel();
        fetchDepartments();
    };

    // Activate or deactivate department

    const handleToggleStatus = async (department) => {

        const action = department.active
            ? "deactivate"
            : "reactivate";

        const confirmed = window.confirm(
            `Are you sure you want to ${action} ${department.name}?`
        );

        if (!confirmed) {
            return;
        }

        setError("");
        setSuccessMessage("");
        setUpdating(true);

        try {

            await api.patch(
                `/departments/${department.id}/${action}`
            );

            setSuccessMessage(
                department.active
                    ? "Department deactivated successfully"
                    : "Department activated successfully"
            );

            await fetchDepartments();

        } catch (err) {

            setError(
                err.response?.data?.message ||
                "Failed to update department status"
            );

        } finally {

            setUpdating(false);
        }
    };

    return (
        <div className="departments-page">

            <div className="page-heading heading-row">

                <div>
                    <h1>Departments</h1>
                    <p>Manage organizational departments</p>
                </div>

                <button
                    className="add-button"
                    onClick={handleAdd}
                    disabled={showForm || updating}
                >
                    <Plus size={18} />
                    Add Department
                </button>

            </div>

            {successMessage && (
                <div className="success-message">
                    {successMessage}
                </div>
            )}

            {error && (
                <div className="error-message">
                    {error}
                </div>
            )}

            {showForm && (
                <DepartmentForm
                    key={editingDepartment?.id ?? "new"}
                    department={editingDepartment}
                    onSuccess={handleSuccess}
                    onCancel={handleCancel}
                />
            )}

            {loading ? (

                <p>Loading departments...</p>

            ) : (

                <div className="table-container">

                    <table className="data-table">

                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>Name</th>
                                <th>Description</th>
                                <th>Employees</th>
                                <th>Status</th>
                                <th>Actions</th>
                            </tr>
                        </thead>

                        <tbody>

                            {departments.length === 0 && (
                                <tr>
                                    <td colSpan={6}>
                                        No departments available
                                    </td>
                                </tr>
                            )}

                            {departments.map(department => (

                                <tr key={department.id}>

                                    <td>{department.id}</td>

                                    <td>{department.name}</td>

                                    <td>
                                        {department.description || "-"}
                                    </td>

                                    <td>{department.employeeCount}</td>

                                    <td>
                                        <span className={
                                            `status-badge ${
                                                department.active
                                                    ? "active"
                                                    : "inactive"
                                            }`
                                        }>
                                            {department.active
                                                ? "ACTIVE"
                                                : "INACTIVE"}
                                        </span>
                                    </td>

                                    <td>

                                        <div className="action-buttons">

                                            <button
                                                className="edit-button"
                                                title="Edit department"
                                                aria-label="Edit department"
                                                onClick={() =>
                                                    handleEdit(department)
                                                }
                                                disabled={showForm || updating}
                                            >
                                                <Pencil size={16} />
                                            </button>

                                            <button
                                                className={
                                                    department.active
                                                        ? "delete-button"
                                                        : "activate-button"
                                                }
                                                title={
                                                    department.active
                                                        ? "Deactivate"
                                                        : "Activate"
                                                }
                                                aria-label={
                                                    department.active
                                                        ? "Deactivate department"
                                                        : "Activate department"
                                                }
                                                onClick={() =>
                                                    handleToggleStatus(department)
                                                }
                                                disabled={showForm || updating}
                                            >
                                                <Power size={16} />
                                            </button>

                                        </div>

                                    </td>

                                </tr>

                            ))}

                        </tbody>

                    </table>

                </div>

            )}

        </div>
    );
}

export default Departments;