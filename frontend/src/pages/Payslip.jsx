import { useEffect, useState } from "react";
import { useParams, Link } from "react-router-dom";
import api from "../api/axios";

function Payslip() {

    const { id } = useParams();

    const [payroll, setPayroll] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    // Fetch payroll details

    useEffect(() => {

        const fetchPayslip = async () => {

            setLoading(true);
            setError("");

            try {

                const response = await api.get(`/payrolls/${id}`);
                setPayroll(response.data);

            } catch (err) {

                setError("Failed to load payslip");

            } finally {

                setLoading(false);
            }
        };

        fetchPayslip();

    }, [id]);

    const formatCurrency = (amount) => {
        return Number(amount).toLocaleString("en-IN", {
            style: "currency",
            currency: "INR"
        });
    };

    if (loading) {
        return <p>Loading payslip...</p>;
    }

    if (error || !payroll) {
        return (
            <div>
                <Link to="/payroll">Back to Payroll</Link>
                <p className="error-message">
                    {error || "Payslip not found"}
                </p>
            </div>
        );
    }

    const salary = payroll.salary;

    const payrollMonth = new Date(
        payroll.payrollMonth + "T00:00:00"
    ).toLocaleDateString("en-IN", {
        month: "long",
        year: "numeric"
    });

    const earnings = [
        ["Basic Salary", salary.basicSalary],
        ["HRA", salary.hra],
        ["Transport Allowance", salary.transportAllowance],
        ["Medical Allowance", salary.medicalAllowance],
        ["Other Allowances", salary.otherAllowances]
    ];

    const deductions = [
        ["Provident Fund", salary.providentFund],
        ["Professional Tax", salary.professionalTax],
        ["Income Tax", salary.incomeTax],
        ["Other Deductions", salary.otherDeductions]
    ];

    return (
        <div className="payslip-page">

            <Link to="/payroll" className="back-link">
                ← Back to Payroll
            </Link>

            <div className="payslip-card">

                <div className="payslip-header">
                    <h1>Employee Payroll System</h1>
                    <h2>Monthly Payslip</h2>
                    <p>{payrollMonth}</p>
                </div>

                <div className="payslip-details">

                    <div>
                        <p>Employee Name</p>
                        <strong>{payroll.employeeName}</strong>
                    </div>

                    <div>
                        <p>Employee ID</p>
                        <strong>{payroll.employeeId}</strong>
                    </div>

                    <div>
                        <p>Department</p>
                        <strong>{payroll.departmentName}</strong>
                    </div>

                    <div>
                        <p>Payroll ID</p>
                        <strong>{payroll.id}</strong>
                    </div>

                </div>

                <div className="payslip-breakdown">

                    <div>

                        <h3>Earnings</h3>

                        <table className="payslip-table">
                            <tbody>

                                {earnings.map(([label, amount]) => (
                                    <tr key={label}>
                                        <td>{label}</td>
                                        <td>{formatCurrency(amount)}</td>
                                    </tr>
                                ))}

                                <tr className="salary-total">
                                    <td>Gross Salary</td>
                                    <td>
                                        {formatCurrency(salary.grossSalary)}
                                    </td>
                                </tr>

                            </tbody>
                        </table>

                    </div>

                    <div>

                        <h3>Deductions</h3>

                        <table className="payslip-table">
                            <tbody>

                                {deductions.map(([label, amount]) => (
                                    <tr key={label}>
                                        <td>{label}</td>
                                        <td>{formatCurrency(amount)}</td>
                                    </tr>
                                ))}

                                <tr className="salary-total">
                                    <td>Total Deductions</td>
                                    <td>
                                        {formatCurrency(salary.totalDeductions)}
                                    </td>
                                </tr>

                            </tbody>
                        </table>

                    </div>

                </div>

                <div className="payslip-summary">

                    <div>
                        <p>Net Salary</p>
                        <h2>{formatCurrency(salary.netSalary)}</h2>
                    </div>

                    <div>
                        <p>Payment Status</p>

                        <span className={
                            `status-badge ${payroll.status.toLowerCase()}`
                        }>
                            {payroll.status}
                        </span>

                    </div>

                </div>

                {payroll.paidAt && (
                    <p className="payment-date">
                        Paid on: {payroll.paidAt.split("T")[0]}
                    </p>
                )}

                <div className="payslip-footer">
                    This is a system-generated payslip.
                </div>

            </div>

        </div>
    );
}

export default Payslip;