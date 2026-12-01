import { useEffect, useState } from "react";
import api from "../api/axios";
import EmployeeForm from "../components/EmployeeForm";
import { Plus, Pencil, Trash2 } from "lucide-react";

function Employees() {

    const [employees, setEmployees] = useState([]);

    const [search, setSearch] = useState("");
    const [keyword, setKeyword] = useState("");

    const [page, setPage] = useState(0);
    const [totalPages, setTotalPages] = useState(0);
    const [totalEmployees, setTotalEmployees] = useState(0);

    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    const [showForm, setShowForm] = useState(false);

    const [editingEmployee, setEditingEmployee] = useState(null);

    const [refreshKey, setRefreshKey] = useState(0);

    const [successMessage, setSuccessMessage] = useState("");

    const [actionError, setActionError] = useState("");

    const pageSize = 10;

    // Fetch employees

    useEffect(() => {

        const fetchEmployees = async () => {

            setLoading(true);
            setError("");

            try {

                const response = await api.get("/employees", {
                    params: {
                        keyword: keyword,
                        page: page,
                        size: pageSize,
                        sortBy: "id",
                        direction: "ASC"
                    }
                });

                setEmployees(response.data.content);
                setTotalPages(response.data.totalPages);
                setTotalEmployees(response.data.totalElements);

            } catch (err) {

                setError("Failed to load employees");
                console.error(err);

            } finally {

                setLoading(false);
            }
        };

        fetchEmployees();

    }, [page, keyword,refreshKey]);

    // Search employees

    const handleSearch = (e) => {

        e.preventDefault();

        setPage(0);
        setKeyword(search.trim());
    };

    // Clear search

    const handleClear = () => {

        setSearch("");
        setKeyword("");
        setPage(0);
    };

const handleAdd = () => {

    setEditingEmployee(null);
    setSuccessMessage("");
    setActionError("");
    setShowForm(true);
};

const handleEdit = (employee) => {

    setEditingEmployee(employee);
    setSuccessMessage("");
    setActionError("");
    setShowForm(true);
};

const handleCancel = () => {

    setShowForm(false);
    setEditingEmployee(null);
};

const handleSuccess = () => {

    setSuccessMessage(
        editingEmployee
            ? "Employee updated successfully"
            : "Employee added successfully"
    );

    setShowForm(false);
    setEditingEmployee(null);
    setRefreshKey(previous => previous + 1);
};

const handleDelete = async (employee) => {

    const confirmed = window.confirm(
        `Are you sure you want to delete ${employee.firstName} ${employee.lastName}?`
    );

    if (!confirmed) {
        return;
    }

    setSuccessMessage("");
    setActionError("");

    try {

        await api.delete(`/employees/${employee.id}`);

        setSuccessMessage("Employee deleted successfully");

        if (employees.length === 1 && page > 0) {
            setPage(previous => previous - 1);
        }

        setRefreshKey(previous => previous + 1);

    } catch (err) {

        setActionError(
            err.response?.data?.message ||
            "Failed to delete employee"
        );
    }
};

    return (
        <div className="employees-page">

            <div className="page-heading heading-row">

                <div>
                    <h1>Employees</h1>
                    <p>View and manage employee records</p>
                </div>

                <button
                    className="add-button"
                    onClick={handleAdd}
                    disabled={showForm}
                >
                    <Plus size={18} />
                    Add Employee
                </button>

            </div>

            {successMessage && (
                <div className="success-message">
                    {successMessage}
                </div>
            )}

            {actionError && (
                <div className="error-message">
                    {actionError}
                </div>
            )}

            {showForm && (
                <EmployeeForm
                    key={editingEmployee?.id ?? "new"}
                    employee={editingEmployee}
                    onSuccess={handleSuccess}
                    onCancel={handleCancel}
                />
            )}

            <form
                className="search-bar"
                onSubmit={handleSearch}
            >

                <input
                    type="text"
                    placeholder="Search by name, email or department..."
                    value={search}
                    onChange={(e) => setSearch(e.target.value)}
                />

                <button type="submit">
                    Search
                </button>

                <button
                    type="button"
                    className="secondary-button"
                    onClick={handleClear}
                >
                    Clear
                </button>

            </form>

            {loading && <p>Loading employees...</p>}

            {error && (
                <div className="error-message">
                    {error}
                </div>
            )}

            {!loading && !error && (

                <>

                    <div className="table-container">

                        <table className="data-table">

                            <thead>
                                <tr>
                                    <th>ID</th>
                                    <th>Name</th>
                                    <th>Email</th>
                                    <th>Department</th>
                                    <th>Job Title</th>
                                    <th>Status</th>
                                    <th>Actions</th>
                                </tr>
                            </thead>

                            <tbody>

                                {employees.length === 0 ? (

                                    <tr>
                                        <td colSpan={7}>
                                            No employees found
                                        </td>
                                    </tr>

                                ) : (

                                    employees.map((employee) => (

                                        <tr key={employee.id}>

                                            <td>{employee.id}</td>

                                            <td>
                                                {employee.firstName}{" "}
                                                {employee.lastName}
                                            </td>

                                            <td>{employee.email}</td>

                                            <td>{employee.departmentName}</td>

                                            <td>{employee.jobTitle}</td>

                                            <td>
                                                <span
                                                    className={`status-badge ${employee.employmentStatus.toLowerCase()}`}
                                                >
                                                    {employee.employmentStatus.replaceAll("_", " ")}
                                                </span>
                                            </td>

                                            <td>
                                                <div className="action-buttons">

                                                    <button
                                                        className="edit-button"
                                                        title="Edit employee"
                                                        aria-label="Edit employee"
                                                        onClick={() => handleEdit(employee)}
                                                        disabled={showForm}
                                                    >
                                                        <Pencil size={16} />
                                                    </button>

                                                    <button
                                                        className="delete-button"
                                                        title="Delete employee"
                                                        aria-label="Delete employee"
                                                        onClick={() => handleDelete(employee)}
                                                        disabled={showForm}
                                                    >
                                                        <Trash2 size={16} />
                                                    </button>

                                                </div>
                                            </td>

                                        </tr>

                                    ))

                                )}

                            </tbody>

                        </table>

                    </div>

                    <div className="pagination">

                        <span>
                            Total employees: {totalEmployees}
                        </span>

                        <div className="pagination-buttons">

                            <button
                                disabled={page === 0}
                                onClick={() => setPage(page - 1)}
                            >
                                Previous
                            </button>

                            <span>
                                Page {totalPages === 0 ? 0 : page + 1}
                                {" "}of {totalPages}
                            </span>

                            <button
                                disabled={page + 1 >= totalPages}
                                onClick={() => setPage(page + 1)}
                            >
                                Next
                            </button>

                        </div>

                    </div>

                </>

            )}

        </div>
    );
}

export default Employees;