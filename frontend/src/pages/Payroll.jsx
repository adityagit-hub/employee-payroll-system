import { useEffect, useState } from "react";
import { Plus } from "lucide-react";

import api from "../api/axios";
import PayrollForm from "../components/PayrollForm";

function Payroll() {

    const user = JSON.parse(localStorage.getItem("user"));
    const isAdmin = user?.role === "ADMIN";

    const [payrolls, setPayrolls] = useState([]);
    const [showForm, setShowForm] = useState(false);

    const [page, setPage] = useState(0);
    const [totalPages, setTotalPages] = useState(0);
    const [totalRecords, setTotalRecords] = useState(0);

    const [refreshKey, setRefreshKey] = useState(0);
    const [loading, setLoading] = useState(true);
    const [updating, setUpdating] = useState(false);

    const [error, setError] = useState("");
    const [actionError, setActionError] = useState("");
    const [successMessage, setSuccessMessage] = useState("");

    // Fetch payroll records

    useEffect(() => {

        const fetchPayrolls = async () => {

            setLoading(true);
            setError("");

            try {

                const response = await api.get("/payrolls", {
                    params: {
                        page: page,
                        size: 5
                    }
                });

                setPayrolls(response.data.content);
                setTotalPages(response.data.totalPages);
                setTotalRecords(response.data.totalElements);

            } catch (err) {

                setError("Failed to load payroll records");

            } finally {

                setLoading(false);
            }
        };

        fetchPayrolls();

    }, [page, refreshKey]);

    // After generating payroll

    const handleSuccess = () => {

        setShowForm(false);
        setSuccessMessage("Payroll generated successfully");
        setPage(0);
        setRefreshKey(previous => previous + 1);
    };

    // Approve or mark payroll as paid

    const handleStatusUpdate = async (payroll, status) => {

        const message = status === "APPROVED"
            ? `Approve payroll for ${payroll.employeeName}?`
            : `Mark payroll for ${payroll.employeeName} as paid?`;

        if (!window.confirm(message)) {
            return;
        }

        setUpdating(true);
        setActionError("");
        setSuccessMessage("");

        try {

            await api.patch(
                `/payrolls/${payroll.id}/status`,
                { status: status }
            );

            setSuccessMessage(
                status === "APPROVED"
                    ? "Payroll approved successfully"
                    : "Payroll marked as paid successfully"
            );

            setRefreshKey(previous => previous + 1);

        } catch (err) {

            setActionError(
                err.response?.data?.message ||
                "Failed to update payroll status"
            );

        } finally {

            setUpdating(false);
        }
    };

    // Format salary amounts

    const formatCurrency = (amount) => {

        return Number(amount).toLocaleString("en-IN", {
            style: "currency",
            currency: "INR"
        });
    };

    // Format payroll month

    const formatMonth = (date) => {

        return new Date(date + "T00:00:00").toLocaleDateString(
            "en-IN",
            {
                month: "short",
                year: "numeric"
            }
        );
    };

    return (
        <div className="payroll-page">

            <div className="page-heading heading-row">

                <div>
                    <h1>Payroll Management</h1>
                    <p>Generate and manage monthly payroll</p>
                </div>

                <button
                    className="add-button"
                    disabled={showForm || updating}
                    onClick={() => {
                        setSuccessMessage("");
                        setActionError("");
                        setShowForm(true);
                    }}
                >
                    <Plus size={18} />
                    Generate Payroll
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

            {actionError && (
                <div className="error-message">{actionError}</div>
            )}

            {showForm && (
                <PayrollForm
                    onSuccess={handleSuccess}
                    onCancel={() => setShowForm(false)}
                />
            )}

            {loading && <p>Loading payroll records...</p>}

            {!loading && !error && (

                <>

                    <div className="table-container">

                        <table className="data-table">

                            <thead>
                                <tr>
                                    <th>ID</th>
                                    <th>Employee</th>
                                    <th>Department</th>
                                    <th>Month</th>
                                    <th>Gross Salary</th>
                                    <th>Deductions</th>
                                    <th>Net Salary</th>
                                    <th>Status</th>
                                    <th>Actions</th>
                                </tr>
                            </thead>

                            <tbody>

                                {payrolls.length === 0 && (
                                    <tr>
                                        <td colSpan={9}>
                                            No payroll records found
                                        </td>
                                    </tr>
                                )}

                                {payrolls.map(payroll => (

                                    <tr key={payroll.id}>

                                        <td>{payroll.id}</td>

                                        <td>{payroll.employeeName}</td>

                                        <td>{payroll.departmentName}</td>

                                        <td>
                                            {formatMonth(payroll.payrollMonth)}
                                        </td>

                                        <td>
                                            {formatCurrency(
                                                payroll.salary.grossSalary
                                            )}
                                        </td>

                                        <td>
                                            {formatCurrency(
                                                payroll.salary.totalDeductions
                                            )}
                                        </td>

                                        <td className="net-salary">
                                            {formatCurrency(
                                                payroll.salary.netSalary
                                            )}
                                        </td>

                                        <td>
                                            <span className={
                                                `status-badge ${payroll.status.toLowerCase()}`
                                            }>
                                                {payroll.status}
                                            </span>
                                        </td>

                                        <td>

                                            {isAdmin &&
                                                payroll.status === "GENERATED" && (

                                                <button
                                                    className="approve-button"
                                                    disabled={updating || showForm}
                                                    onClick={() =>
                                                        handleStatusUpdate(
                                                            payroll,
                                                            "APPROVED"
                                                        )
                                                    }
                                                >
                                                    Approve
                                                </button>

                                            )}

                                            {isAdmin &&
                                                payroll.status === "APPROVED" && (

                                                <button
                                                    className="paid-button"
                                                    disabled={updating || showForm}
                                                    onClick={() =>
                                                        handleStatusUpdate(
                                                            payroll,
                                                            "PAID"
                                                        )
                                                    }
                                                >
                                                    Mark Paid
                                                </button>

                                            )}

                                            {payroll.status === "PAID"
                                                ? "Completed"
                                                : !isAdmin
                                                    ? "View Only"
                                                    : null}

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
                                disabled={page === 0 || updating}
                                onClick={() => setPage(p => p - 1)}
                            >
                                Previous
                            </button>

                            <span>
                                Page {totalPages === 0 ? 0 : page + 1}
                                {" "}of {totalPages}
                            </span>

                            <button
                                disabled={
                                    page + 1 >= totalPages || updating
                                }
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

export default Payroll;