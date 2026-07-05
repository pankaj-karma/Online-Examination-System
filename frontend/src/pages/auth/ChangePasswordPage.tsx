import { useState } from "react";
import { useNavigate } from "react-router-dom";

import PasswordInput from "../../components/auth/PasswordInput";
import ErrorMessage from "../../components/auth/ErrorMessage";
import Loader from "../../components/auth/Loader";

import { changePassword } from "../../services/authService";

const ChangePasswordPage = () => {
  const navigate = useNavigate();

  const [oldPassword, setOldPassword] = useState("");
  const [newPassword, setNewPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");

  const [loading, setLoading] = useState(false);

  const [error, setError] = useState("");

  const [success, setSuccess] = useState("");

  const handleSubmit = async () => {
    setError("");
    setSuccess("");

    if (!oldPassword) {
      setError("Current password is required.");
      return;
    }

    if (!newPassword) {
      setError("New password is required.");
      return;
    }

    if (newPassword.length < 6) {
      setError("Password should contain at least 6 characters.");
      return;
    }

    if (newPassword !== confirmPassword) {
      setError("Passwords do not match.");
      return;
    }

    try {
      setLoading(true);

      await changePassword(oldPassword, newPassword);

      setSuccess("Password changed successfully.");

      setOldPassword("");
      setNewPassword("");
      setConfirmPassword("");

      setTimeout(() => {
        navigate("/dashboard");
      }, 1200);
    } catch (err: any) {
      if (err.response?.data?.message) {
        setError(err.response.data.message);
      } else {
        setError("Unable to change password.");
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-card">

      <h2>Change Password</h2>

      <p>Please update your password.</p>

      <div className="form-group">
        <label>Current Password</label>

        <PasswordInput
          value={oldPassword}
          onChange={setOldPassword}
        />
      </div>

      <div className="form-group">
        <label>New Password</label>

        <PasswordInput
          value={newPassword}
          onChange={setNewPassword}
        />
      </div>

      <div className="form-group">
        <label>Confirm Password</label>

        <PasswordInput
          value={confirmPassword}
          onChange={setConfirmPassword}
        />
      </div>

      <ErrorMessage message={error} />

      {success && (
        <div
          style={{
            color: "green",
            marginBottom: "15px",
          }}
        >
          {success}
        </div>
      )}

      <button
        type="button"
        onClick={handleSubmit}
        disabled={loading}
      >
        {loading ? (
          <Loader text="Updating..." />
        ) : (
          "Update Password"
        )}
      </button>

    </div>
  );
};

export default ChangePasswordPage;