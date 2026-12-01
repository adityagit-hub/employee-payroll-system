import { useEffect, useState } from "react";
import { Plus, Pencil } from "lucide-react";

import api from "../api/axios";
import SalaryForm from "../components/SalaryForm";

function SalaryStructures() {

    const [salaries, setSalaries] = useState([]);

    const [showForm, setShowForm] = useState(false);
    const [editingSalary, setEditingSalary] = useState(null);

    const [page, setPage] = useState(0);
    const [totalPages, setTotalPages] = useState(0);
    const [totalRecords, setTotalRecords] = useState(0);

    const [refreshKey, setRefreshKey] = useState(0);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [successMessage, setSuccessMessage] = useState("");

    // Fetch salary structures

    useEffect(() => {

        const fetchSalaries = async () => {

            setLoading(true);
            setError("");

            try {

                const response = await api.get("/salary-structures", {
                    params: {
                        page: page,
                        size: 5,
                        sortBy: "id",
                        direction: "ASC"
                    }
                });

                setSalaries(response.data.content);
                setTotalPages(response.data.totalPages);
                setTotalRecords(response.data.totalElements);

            } catch (err) {

                setError("Failed to load salary structures");

            } finally {

                setLoading(false);
            }
        };

        fetchSalaries();

    }, [page, refreshKey]);

    const handleAdd = () => {

        setEditingSalary(null);
        setSuccessMessage("");
        setShowForm(true);
    };

    const handleRevise = (salary) => {

        setEditingSalary(salary);
        setSuccessMessage("");
        setShowForm(true);
    };

    const handleCancel = () => {

        setShowForm(false);
        setEditingSalary(null);
    };

    const handleSuccess = () => {

        setSuccessMessage(
            editingSalary
                ? "Salary revised successfully"
                : "Salary structure created successfully"
        );

        handleCancel();
        setRefreshKey(previous => previous + 1);
    };

    const formatCurrency = (amount) => {

        return Number(amount).toLocaleString("en-IN", {
            style: "currency",
            currency: "INR"
        });
    };

    return (
        <div className="salary-page">

            <div className="page-heading heading-row">

                <div>
                    <h1>Salary Structures</h1>
                    <p>Manage employee salaries and revisions</p>
                </div>

                <button
                    className="add-button"
                    onClick={handleAdd}
                    disabled={showForm}
                >
                    <Plus size={18} />
                    Add Salary
                </button>

            </div>

            {successMessage && (
                <div className="success-message">
                    {successMessage}
                </div>
            )}

            {error && (
                <div className="error-message">{error}</div>
            )}

            {showForm && (

                <SalaryForm
                    key={editingSalary?.id ?? "new"}
                    salary={editingSalary}
                    onSuccess={handleSuccess}
                    onCancel={handleCancel}
                />

            )}

            {loading && <p>Loading salary structures...</p>}

            {!loading && !error && (

                <>

                    <div className="table-container">

                        <table className="data-table">

                            <thead>
                                <tr>
                                    <th>Employee</th>
                                    <th>Department</th>
                                    <th>Basic Salary</th>
                                    <th>Gross Salary</th>
                                    <th>Deductions</th>
                                    <th>Net Salary</th>
                                    <th>Effective From</th>
                                    <th>Actions</th>
                                </tr>
                            </thead>

                            <tbody>

                                {salaries.length === 0 && (
                                    <tr>
                                        <td colSpan={8}>
                                            No salary structures found
                                        </td>
                                    </tr>
                                )}

                                {salaries.map(salary => (

                                    <tr key={salary.id}>

                                        <td>{salary.employeeName}</td>

                                        <td>{salary.departmentName}</td>

                                        <td>
                                            {formatCurrency(salary.basicSalary)}
                                        </td>

                                        <td>
                                            {formatCurrency(salary.grossSalary)}
                                        </td>

                                        <td>
                                            {formatCurrency(salary.totalDeductions)}
                                        </td>

                                        <td className="net-salary">
                                            {formatCurrency(salary.netSalary)}
                                        </td>

                                        <td>{salary.effectiveFrom}</td>

                                        <td>
                                            <button
                                                className="revise-button"
                                                onClick={() => handleRevise(salary)}
                                                disabled={showForm}
                                            >
                                                <Pencil size={14} />
                                                Revise
                                            </button>
                                        </td>

                                    </tr>

                                ))}

                            </tbody>

                        </table>

                    </div>

                    <div className="pagination">

                        <span>Total records: {totalRecords}</span>

                        <div className="pagination-buttons">

                            <button
                                disabled={page === 0}
                                onClick={() => setPage(p => p - 1)}
                            >
                                Previous
                            </button>

                            <span>
                                Page {totalPages === 0 ? 0 : page + 1}
                                {" "}of {totalPages}
                            </span>

                            <button
                                disabled={page + 1 >= totalPages}
                                onClick={() => setPage(p => p + 1)}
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

export default SalaryStructures;