import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { LogoFull } from "../Logo/Logo";
import PasswordInput from "./PasswordInput";
import ErrorMessage from "./ErrorMessage";
import Loader from "./Loader";

import { login as loginService } from "../../services/authService";
import { useAuth } from "../../context/AuthContext";

const ROLES = [
  { id: "student", label: "Student" },
  { id: "faculty", label: "Faculty" },
  { id: "superadmin", label: "Head Admin" },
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

      login(response.data.user, response.data.token);

      navigate("/dashboard");
    } catch (err: any) {
      setError(err.response?.data?.message || "Unable to login.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-slate-100 flex items-center justify-center px-4">

      <div className="w-full max-w-md rounded-2xl bg-white shadow-xl p-8">

        <div className="flex justify-center mb-6">
          <LogoFull width={220} />
        </div>

        <h2 className="text-3xl font-bold text-center text-slate-800">
          Welcome Back
        </h2>

        <p className="text-center text-slate-500 mt-2 mb-8">
          Login to continue
        </p>

        <div className="space-y-5">

          <div>
            <label className="block text-sm font-medium text-slate-700 mb-2">
              Role
            </label>

            <select
              value={role}
              onChange={(e) => setRole(e.target.value)}
              className="w-full rounded-lg border border-slate-300 px-4 py-3 focus:outline-none focus:ring-2 focus:ring-blue-500"
            >
              {ROLES.map((item) => (
                <option key={item.id} value={item.id}>
                  {item.label}
                </option>
              ))}
            </select>
          </div>

          <div>
            <label className="block text-sm font-medium text-slate-700 mb-2">
              Email
            </label>

            <input
              type="email"
              placeholder="Enter Email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              className="w-full rounded-lg border border-slate-300 px-4 py-3 focus:outline-none focus:ring-2 focus:ring-blue-500"
            />
          </div>

          <div>
            <label className="block text-sm font-medium text-slate-700 mb-2">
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
            onClick={handleLogin}
            disabled={loading}
            className="w-full rounded-lg bg-blue-600 hover:bg-blue-700 text-white font-semibold py-3 transition disabled:opacity-50"
          >
            {loading ? <Loader text="Signing In..." /> : "Sign In"}
          </button>

          <p className="text-center text-sm text-slate-500 mt-6">
            By signing in you agree to follow the examination guidelines.
          </p>

        </div>

      </div>

    </div>
  );
};

export default LoginForm;