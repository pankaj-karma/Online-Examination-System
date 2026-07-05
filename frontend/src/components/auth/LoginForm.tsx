import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { LogoFull } from "../Logo/Logo";
import PasswordInput from "./PasswordInput";
import ErrorMessage from "./ErrorMessage";
import Loader from "./Loader";

import { login as loginService } from "../../services/authService";
import { useAuth } from "../../context/AuthContext";

const ROLES = [
  {
    id: "student",
    label: "Student",
  },
  {
    id: "faculty",
    label: "Faculty",
  },
  {
    id: "superadmin",
    label: "Head Admin",
  },
];

const LoginForm = () => {
  const navigate = useNavigate();

  const { login } = useAuth();

  const [role, setRole] = useState("student");

  const [email, setEmail] = useState("");

  const [password, setPassword] = useState("");

  const [loading, setLoading] = useState(false);

  const [error, setError] = useState("");

  const validate = () => {
    if (!email.trim()) {
      setError("Email is required.");
      return false;
    }

    const emailRegex = /\S+@\S+\.\S+/;

    if (!emailRegex.test(email)) {
      setError("Please enter a valid email.");
      return false;
    }

    if (!password.trim()) {
      setError("Password is required.");
      return false;
    }

    if (password.length < 6) {
      setError("Password should be at least 6 characters.");
      return false;
    }

    if (!role) {
      setError("Please select a role.");
      return false;
    }

    setError("");

    return true;
  };

  const handleLogin = async () => {
    if (!validate()) return;

    try {
      setLoading(true);

      const response = await loginService({
        email,
        password,
        role,
      });

      login(
        response.data.user,
        response.data.token
      );

      navigate("/dashboard");
    } catch (err: any) {
      if (err.response?.data?.message) {
        setError(err.response.data.message);
      } else {
        setError("Unable to login.");
      }
    } finally {
      setLoading(false);
    }
  };

  const handleKeyDown = (
    event: React.KeyboardEvent<HTMLInputElement>
  ) => {
    if (event.key === "Enter") {
      handleLogin();
    }
  };

  return (
    <div className="auth-card">

      <LogoFull width={220} />

      <h2 className="auth-title">
        Welcome Back
      </h2>

      <p className="auth-subtitle">
        Login to continue
      </p>

      <div className="form-group">

        <label>
          Role
        </label>

        <select
          value={role}
          onChange={(e) =>
            setRole(e.target.value)
          }
        >
          {ROLES.map((item) => (
            <option
              key={item.id}
              value={item.id}
            >
              {item.label}
            </option>
          ))}
        </select>

      </div>

      <div className="form-group">

        <label>
          Email
        </label>

        <input
          type="email"
          placeholder="Enter Email"
          value={email}
          onChange={(e) =>
            setEmail(e.target.value)
          }
          onKeyDown={handleKeyDown}
        />

      </div>

      <div className="form-group">

        <label>
          Password
        </label>

        <PasswordInput
          value={password}
          onChange={setPassword}
          onEnter={handleLogin}
        />
              </div>

      <ErrorMessage message={error} />

      <button
        type="button"
        className="auth-btn"
        onClick={handleLogin}
        disabled={loading}
      >
        {loading ? <Loader text="Signing In..." /> : "Sign In"}
      </button>

      <div className="auth-footer">
        <p>
          By signing in you agree to follow the examination guidelines.
        </p>
      </div>

    </div>
  );
};

export default LoginForm;