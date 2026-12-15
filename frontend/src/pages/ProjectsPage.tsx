import { useState, useEffect, type FormEvent } from "react";
import { useNavigate } from "react-router-dom";
import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import { Plus, X } from "lucide-react";
import { listProjects, createProject } from "../api/projects";

export default function ProjectsPage() {
  const [name, setName] = useState("");
  const [projectKey, setProjectKey] = useState("");
  const [modalOpen, setModalOpen] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const navigate = useNavigate();
  const queryClient = useQueryClient();

  const { data: projects, isLoading, isError } = useQuery({
    queryKey: ["projects"],
    queryFn: listProjects,
  });

  const createMutation = useMutation({
    mutationFn: createProject,
    onSuccess: (project) => {
      queryClient.invalidateQueries({ queryKey: ["projects"] });
      setName("");
      setProjectKey("");
      setModalOpen(false);
      navigate(`/projects/${project.id}`);
    },
    onError: (err: any) => {
      setError(err?.response?.data?.detail ?? "Failed to create project");
    },
  });

  useEffect(() => {
    function onKey(e: KeyboardEvent) {
      if (e.key === "Escape") setModalOpen(false);
    }
    if (modalOpen) {
      window.addEventListener("keydown", onKey);
      return () => window.removeEventListener("keydown", onKey);
    }
  }, [modalOpen]);

  function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setError(null);
    createMutation.mutate({ name, projectKey });
  }

  function openModal() {
    setName("");
    setProjectKey("");
    setError(null);
    setModalOpen(true);
  }

  if (isLoading) {
  return (
    <div>
      <div className="flex items-end justify-between mb-6">
        <div>
          <div className="animate-pulse bg-zinc-200 rounded h-7 w-32 mb-2" />
          <div className="animate-pulse bg-zinc-200 rounded h-4 w-20" />
        </div>
        <div className="animate-pulse bg-zinc-200 rounded h-9 w-32" />
      </div>
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
        {[0, 1, 2].map((i) => (
          <div key={i} className="animate-pulse bg-zinc-200 rounded-lg h-32" />
        ))}
      </div>
    </div>
  );
}

  if (isError) {
    return (
      <div className="text-sm text-red-600 bg-red-50 border border-red-200 rounded-md px-4 py-3">
        Failed to load projects.
      </div>
    );
  }

  return (
    <div>
      <div className="flex items-end justify-between mb-6">
        <div>
          <h1 className="text-2xl font-semibold text-zinc-900 tracking-tight">
            Projects
          </h1>
          <p className="text-sm text-zinc-500 mt-1">
            {projects?.length ?? 0} project
            {projects?.length === 1 ? "" : "s"}
          </p>
        </div>
        <button
          onClick={openModal}
          className="inline-flex items-center gap-1.5 px-3 py-2 bg-zinc-900 hover:bg-zinc-800 text-white text-sm font-medium rounded-md active:scale-[0.98] transition-colors"
        >
          <Plus size={16} />
          New project
        </button>
      </div>

      {projects && projects.length === 0 && (
        <div className="text-center py-16 bg-white border border-zinc-200 border-dashed rounded-lg">
          <p className="text-sm text-zinc-500 mb-4">
            No projects yet. Create one to get started.
          </p>
          <button
            onClick={openModal}
            className="inline-flex items-center gap-1.5 px-3 py-2 bg-zinc-900 hover:bg-zinc-800 text-white text-sm font-medium rounded-md active:scale-[0.98] transition-colors"
          >
            <Plus size={16} />
            Create your first project
          </button>
        </div>
      )}

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
        {projects?.map((p) => (
          <button
            key={p.id}
            onClick={() => navigate(`/projects/${p.id}`)}
            className="group text-left p-5 bg-white border border-zinc-200 rounded-lg hover:border-zinc-300 hover:shadow-sm transition-all"
          >
            <div className="flex items-start gap-3 mb-3">
              <div className="shrink-0 w-9 h-9 rounded-md bg-zinc-100 text-zinc-700 flex items-center justify-center text-xs font-semibold">
                {p.projectKey.slice(0, 2)}
              </div>
              <div className="min-w-0 flex-1">
                <h3 className="text-zinc-900 font-medium text-sm truncate">
                  {p.name}
                </h3>
                <p className="text-zinc-500 text-xs mt-0.5 font-mono">
                  {p.projectKey}
                </p>
              </div>
            </div>
            {p.myRole && (
              <span className="inline-block text-xs px-2 py-0.5 rounded bg-zinc-100 text-zinc-600 font-medium">
                {p.myRole.toLowerCase()}
              </span>
            )}
          </button>
        ))}
      </div>

      {modalOpen && (
        <div
          className="fixed inset-0 bg-zinc-900/50 flex items-center justify-center z-50 p-4"
          onClick={() => setModalOpen(false)}
        >
          <div
            className="bg-white rounded-lg border border-zinc-200 w-full max-w-md shadow-lg"
            onClick={(e) => e.stopPropagation()}
          >
            <div className="flex items-center justify-between px-6 py-4 border-b border-zinc-200">
              <h2 className="text-base font-medium text-zinc-900">
                Create project
              </h2>
              <button
                onClick={() => setModalOpen(false)}
                className="text-zinc-400 hover:text-zinc-600 p-1 rounded hover:bg-zinc-100 transition-colors"
                aria-label="Close"
              >
                <X size={16} />
              </button>
            </div>

            <form onSubmit={handleSubmit} className="p-6 space-y-4">
              <div>
                <label
                  htmlFor="proj-name"
                  className="block text-xs font-medium text-zinc-700 mb-1.5"
                >
                  Name
                </label>
                <input
                  id="proj-name"
                  type="text"
                  value={name}
                  onChange={(e) => setName(e.target.value)}
                  required
                  autoFocus
                  placeholder="My Awesome Project"
                  className="w-full px-3 py-2 text-sm bg-white border border-zinc-300 rounded-md text-zinc-900 placeholder-zinc-400 focus:outline-none focus:ring-2 focus:ring-blue-500/20 focus:border-blue-500 transition"
                />
              </div>
              <div>
                <label
                  htmlFor="proj-key"
                  className="block text-xs font-medium text-zinc-700 mb-1.5"
                >
                  Key
                </label>
                <input
                  id="proj-key"
                  type="text"
                  value={projectKey}
                  onChange={(e) => setProjectKey(e.target.value.toUpperCase())}
                  required
                  pattern="[A-Z]{2,10}"
                  maxLength={10}
                  placeholder="MAP"
                  className="w-full px-3 py-2 text-sm bg-white border border-zinc-300 rounded-md text-zinc-900 placeholder-zinc-400 font-mono uppercase focus:outline-none focus:ring-2 focus:ring-blue-500/20 focus:border-blue-500 transition"
                />
                <p className="text-xs text-zinc-500 mt-1">
                  2–10 uppercase letters, must be unique
                </p>
              </div>

              {error && (
                <div className="text-sm text-red-600 bg-red-50 border border-red-200 rounded-md px-3 py-2">
                  {error}
                </div>
              )}

              <div className="flex justify-end gap-2 pt-2">
                <button
                  type="button"
                  onClick={() => setModalOpen(false)}
                  className="px-3 py-2 text-sm text-zinc-700 hover:bg-zinc-100 rounded-md transition-colors"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={createMutation.isPending}
                  className="px-3 py-2 bg-blue-600 hover:bg-blue-700 text-white text-sm font-medium rounded-md active:scale-[0.98] transition-colors disabled:opacity-50 disabled:cursor-not-allowed"

                >
                  {createMutation.isPending ? "Creating..." : "Create project"}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}