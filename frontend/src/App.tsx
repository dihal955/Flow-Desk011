import { Routes, Route, Navigate, Link } from "react-router-dom";
import { ProtectedRoute, SuperAdminRoute } from "./auth/ProtectedRoute";
import Layout from "./components/Layout";
import LoginPage from "./pages/LoginPage";
import RegisterPage from "./pages/RegisterPage";
import ProjectsPage from "./pages/ProjectsPage";
import BoardPage from "./pages/BoardPage";

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<Navigate to="/projects" replace />} />
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />

      <Route element={<ProtectedRoute />}>
        <Route element={<Layout />}>
          <Route path="/projects" element={<ProjectsPage />} />
          <Route path="/projects/:id" element={<BoardPage />} />

          <Route element={<SuperAdminRoute />}>
            <Route
              path="/admin"
              element={
                <div className="text-sm text-zinc-500">
                  Admin panel — coming next
                </div>
              }
            />
          </Route>
        </Route>
      </Route>

      <Route
        path="*"
        element={
          <div className="min-h-screen bg-zinc-50 flex items-center justify-center px-4">
            <div className="text-center">
              <p className="text-sm font-medium text-zinc-900">Page not found</p>
              <p className="text-sm text-zinc-500 mt-1">
                The page you're looking for doesn't exist.
              </p>
              <Link
                to="/projects"
                className="inline-block mt-4 text-sm text-blue-600 hover:text-blue-700 font-medium"
              >
                Back to projects
              </Link>
            </div>
          </div>
        }
      />
    </Routes>
  );
}