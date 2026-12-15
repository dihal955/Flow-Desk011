import { Outlet, Link, useNavigate, useLocation } from "react-router-dom";
import { LogOut } from "lucide-react";
import { useAuth } from "../auth/AuthContext";

export default function Layout() {
  const { user, logout, isSuperAdmin } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();

  function handleLogout() {
    logout();
    navigate("/login");
  }

  const linkClass = (active: boolean) =>
    `text-sm px-3 py-1.5 rounded-md transition-colors ${
      active
        ? "text-white bg-blue-800"
        : "text-blue-200 hover:text-white hover:bg-blue-900"
    }`;

  return (
    <div className="min-h-screen bg-zinc-50">
      <nav className="bg-blue-950 border-b border-blue-900 sticky top-0 z-40">
        <div className="max-w-7xl mx-auto px-6 h-14 flex items-center justify-between">
          <div className="flex items-center gap-8">
            <Link
              to="/projects"
              className="flex items-center gap-2 text-white font-semibold text-base tracking-tight"
            >
              <span className="inline-flex items-center justify-center w-7 h-7 bg-blue-600 rounded-md">
                <span className="text-white text-xs font-bold">F</span>
              </span>
              FlowDesk
            </Link>
            <div className="flex items-center gap-1">
              <Link
                to="/projects"
                className={linkClass(location.pathname.startsWith("/projects"))}
              >
                Projects
              </Link>
              {isSuperAdmin && (
                <Link
                  to="/admin"
                  className={linkClass(location.pathname.startsWith("/admin"))}
                >
                  Admin
                </Link>
              )}
            </div>
          </div>

          <div className="flex items-center gap-3">
            <span className="text-sm text-blue-200">{user?.name}</span>
            <button
              onClick={handleLogout}
              className="inline-flex items-center gap-1.5 text-sm text-blue-200 hover:text-white px-3 py-1.5 rounded-md hover:bg-blue-900 transition-colors"
            >
              <LogOut size={14} />
              Sign out
            </button>
          </div>
        </div>
      </nav>

      <main className="max-w-7xl mx-auto px-6 py-8">
        <Outlet />
      </main>
    </div>
  );
}