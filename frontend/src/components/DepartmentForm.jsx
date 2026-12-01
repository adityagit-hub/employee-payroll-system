import { useState } from "react";
import api from "../api/axios";

function DepartmentForm({ department, onSuccess, onCancel }) {

    const [form, setForm] = useState({
        name: department?.name || "",
        description: department?.description || ""
    });

    const [error, setError] = useState("");
    const [saving, setSaving] = useState(false);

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

            if (department) {

                await api.put(
                    `/departments/${department.id}`,
                    form
                );

            } else {

                await api.post("/departments", form);
            }

            onSuccess();

        } catch (err) {

            const data = err.response?.data;

            setError(
                data?.messages
                    ? Object.values(data.messages).join(", ")
                    : data?.message || "Failed to save department"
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
                {department ? "Edit Department" : "Add Department"}
            </h2>

            {error && (
                <div className="error-message">{error}</div>
            )}

            <div className="form-grid">

                <label>
                    Department Name

                    <input
                        name="name"
                        value={form.name}
                        onChange={handleChange}
                        maxLength={100}
                        required
                    />
                </label>

                <label>
                    Description

                    <textarea
                        name="description"
                        value={form.description}
                        onChange={handleChange}
                        maxLength={500}
                        rows={3}
                    />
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

                <button type="submit" disabled={saving}>
                    {saving
                        ? "Saving..."
                        : department
                            ? "Update Department"
                            : "Save Department"}
                </button>

            </div>

        </form>
    );
}

export default DepartmentForm;