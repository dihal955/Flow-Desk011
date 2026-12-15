import { useState, type FormEvent } from "react";
import { useNavigate, Link } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";
import { login, demoLogin } from "../api/auth";

export default function LoginPage() {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [loading, setLoading] = useState(false);
  const [demoLoading, setDemoLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const { login: setAuth } = useAuth();
  const navigate = useNavigate();

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setLoading(true);
    try {
      const res = await login({ email, password });
      setAuth(res);
      navigate("/projects");
    } catch (err: any) {
      setError(err?.response?.data?.detail ?? "Invalid email or password");
    } finally {
      setLoading(false);
    }
  }

  async function handleDemo() {
    setError(null);
    setDemoLoading(true);
    try {
      const res = await demoLogin();
      setAuth(res);
      navigate("/projects");
    } catch (err: any) {
      setError(err?.response?.data?.detail ?? "Demo login failed");
    } finally {
      setDemoLoading(false);
    }
  }

  return (
    <div
      className="min-h-screen relative flex items-center justify-center px-4"
      style={{
        backgroundColor: "#fafafa",
        backgroundImage:
          "radial-gradient(circle, #e4e4e7 1px, transparent 1px)",
        backgroundSize: "24px 24px",
      }}
    >
      <div className="absolute inset-0 bg-gradient-to-br from-blue-50/60 via-transparent to-blue-100/40 pointer-events-none" />

      <div className="relative w-full max-w-sm">
        <Link
          to="/"
          className="text-center mb-8 block hover:opacity-80 transition-opacity"
        >
          <div className="inline-flex items-center justify-center w-11 h-11 bg-blue-600 rounded-lg mb-3 shadow-sm">
            <span className="text-white font-bold text-lg">F</span>
          </div>
          <h1 className="text-xl font-semibold text-zinc-900 tracking-tight">
            Flowdesk
          </h1>
          <p className="text-sm text-zinc-500 mt-1">
            Kanban boards that flow with your team
          </p>
        </Link>

        <div className="bg-white border border-zinc-200 rounded-lg p-8 shadow-sm">
          <div className="mb-6">
            <h2 className="text-base font-medium text-zinc-900">Welcome back</h2>
            <p className="text-sm text-zinc-500 mt-0.5">Sign in to continue</p>
          </div>

          <form onSubmit={handleSubmit} className="space-y-4">
            <div>
              <label
                htmlFor="email"
                className="block text-xs font-medium text-zinc-700 mb-1.5"
              >
                Email
              </label>
              <input
                id="email"
                type="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                required
                autoComplete="email"
                placeholder="you@example.com"
                className="w-full px-3 py-2 text-sm bg-white border border-zinc-300 rounded-md text-zinc-900 placeholder-zinc-400 focus:outline-none focus:ring-2 focus:ring-blue-500/20 focus:border-blue-500 transition"
              />
            </div>
            <div>
              <label
                htmlFor="password"
                className="block text-xs font-medium text-zinc-700 mb-1.5"
              >
                Password
              </label>
              <input
                id="password"
                type="password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                required
                autoComplete="current-password"
                className="w-full px-3 py-2 text-sm bg-white border border-zinc-300 rounded-md text-zinc-900 focus:outline-none focus:ring-2 focus:ring-blue-500/20 focus:border-blue-500 transition"
              />
            </div>

            {error && (
              <div className="text-sm text-red-600 bg-red-50 border border-red-200 rounded-md px-3 py-2">
                {error}
              </div>
            )}

            <button
              type="submit"
              disabled={loading}
              className="w-full px-4 py-2 bg-blue-600 hover:bg-blue-700 active:scale-[0.98] text-white text-sm font-medium rounded-md transition disabled:opacity-50 disabled:cursor-not-allowed"
            >
              {loading ? "Signing in..." : "Sign in"}
            </button>
          </form>

          <p className="text-center text-sm text-zinc-500 mt-6">
            Don't have an account?{" "}
            <Link
              to="/register"
              className="text-blue-600 hover:text-blue-700 font-medium"
            >
              Sign up
            </Link>
          </p>

          <div className="relative my-6">
            <div className="absolute inset-0 flex items-center">
              <div className="w-full border-t border-zinc-200" />
            </div>
            <div className="relative flex justify-center">
              <span className="px-3 bg-white text-xs text-zinc-400 uppercase tracking-wider">
                or
              </span>
            </div>
          </div>

          <button
            onClick={handleDemo}
            disabled={demoLoading}
            className="w-full px-4 py-2 bg-white border border-blue-600 text-blue-600 hover:bg-blue-50 active:scale-[0.98] text-sm font-medium rounded-md transition disabled:opacity-50 disabled:cursor-not-allowed"
          >
            {demoLoading ? "Setting up demo..." : "Try the live demo"}
          </button>
          <p className="text-xs text-zinc-500 text-center mt-2">
            No signup required · Explore with sample data
          </p>
        </div>
      </div>
    </div>
  );
}