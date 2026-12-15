import { useState } from "react";
import { useParams, Link, useNavigate } from "react-router-dom";
import { useQuery } from "@tanstack/react-query";
import { Plus, ArrowLeft, Users } from "lucide-react";
import { getProject } from "../api/projects";
import { getBoard } from "../api/tasks";
import TaskModal from "../components/TaskModal";
import MembersModal from "../components/MembersModal";
import type { TaskResponse, TaskStatus } from "../types/api";

const PRIORITY_STYLES: Record<string, { dot: string; label: string }> = {
  HIGH: { dot: "bg-red-500", label: "High" },
  MEDIUM: { dot: "bg-amber-500", label: "Medium" },
  LOW: { dot: "bg-zinc-400", label: "Low" },
};

const COLUMNS: { status: TaskStatus; label: string }[] = [
  { status: "TODO", label: "To do" },
  { status: "IN_PROGRESS", label: "In progress" },
  { status: "COMPLETED", label: "Completed" },
];

export default function BoardPage() {
  const { id } = useParams();
  const projectId = Number(id);
  const navigate = useNavigate();

  const [modalOpen, setModalOpen] = useState(false);
  const [modalStatus, setModalStatus] = useState<TaskStatus>("TODO");
  const [editingTask, setEditingTask] = useState<TaskResponse | undefined>();
  const [membersOpen, setMembersOpen] = useState(false);

  const {
    data: project,
    isLoading: projectLoading,
    isError: projectError,
  } = useQuery({
    queryKey: ["project", projectId],
    queryFn: () => getProject(projectId),
    enabled: !!projectId,
  });

  const {
    data: board,
    isLoading: boardLoading,
    isError: boardError,
  } = useQuery({
    queryKey: ["board", projectId],
    queryFn: () => getBoard(projectId),
    enabled: !!projectId,
  });

  if (projectLoading || boardLoading) {
    return (
      <div>
        <div className="flex items-center gap-3 mb-6">
          <div className="animate-pulse bg-zinc-200 rounded-md w-8 h-8" />
          <div className="animate-pulse bg-zinc-200 rounded h-6 w-48" />
        </div>
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          {[0, 1, 2].map((i) => (
            <div
              key={i}
              className="animate-pulse bg-zinc-100 rounded-lg h-[500px]"
            />
          ))}
        </div>
      </div>
    );
  }

  if (projectError || boardError || !project || !board) {
    return (
      <div className="text-sm text-red-600 bg-red-50 border border-red-200 rounded-md px-4 py-3">
        Couldn't load this board.{" "}
        <Link to="/projects" className="underline">
          Back to projects
        </Link>
      </div>
    );
  }

  const canEdit = project.myRole !== "VIEWER";
  const tasksByStatus: Record<TaskStatus, TaskResponse[]> = {
    TODO: board.todo,
    IN_PROGRESS: board.inProgress,
    COMPLETED: board.completed,
  };

  function openCreate(status: TaskStatus) {
    setEditingTask(undefined);
    setModalStatus(status);
    setModalOpen(true);
  }

  function openEdit(task: TaskResponse) {
    setEditingTask(task);
    setModalOpen(true);
  }

  return (
    <div>
      <div className="flex items-center justify-between mb-6">
        <div className="flex items-center gap-3">
          <button
            onClick={() => navigate("/projects")}
            className="inline-flex items-center justify-center w-8 h-8 text-zinc-600 hover:text-zinc-900 hover:bg-zinc-100 rounded-md transition-colors"
            aria-label="Back to projects"
          >
            <ArrowLeft size={16} />
          </button>
          <div>
            <div className="flex items-center gap-2">
              <h1 className="text-xl font-semibold text-zinc-900 tracking-tight">
                {project.name}
              </h1>
              <span className="text-xs font-mono px-2 py-0.5 rounded bg-zinc-100 text-zinc-600">
                {project.projectKey}
              </span>
            </div>
            {project.myRole && (
              <p className="text-xs text-zinc-500 mt-0.5">
                Your role: {project.myRole.toLowerCase()}
              </p>
            )}
          </div>
        </div>

        <button
          onClick={() => setMembersOpen(true)}
          className="inline-flex items-center gap-1.5 px-3 py-1.5 text-sm text-zinc-700 hover:text-zinc-900 hover:bg-zinc-100 rounded-md transition-colors border border-zinc-200 bg-white"
        >
          <Users size={14} />
          Members
        </button>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        {COLUMNS.map(({ status, label }) => {
          const tasks = tasksByStatus[status];
          return (
            <div
              key={status}
              className="bg-zinc-100 rounded-lg p-3 min-h-[500px] flex flex-col"
            >
              <div className="flex items-center justify-between mb-3 px-1">
                <div className="flex items-center gap-2">
                  <h3 className="text-sm font-medium text-zinc-700">{label}</h3>
                  <span className="text-xs text-zinc-500 bg-white border border-zinc-200 rounded px-1.5 py-0.5">
                    {tasks.length}
                  </span>
                </div>
                {canEdit && (
                  <button
                    onClick={() => openCreate(status)}
                    className="inline-flex items-center gap-1 text-xs text-zinc-600 hover:text-zinc-900 px-2 py-1 rounded hover:bg-white transition-colors"
                  >
                    <Plus size={12} />
                    Add
                  </button>
                )}
              </div>

              <div className="space-y-2 flex-1">
                {tasks.length === 0 && (
                  <div className="text-xs text-zinc-400 text-center py-10 border border-dashed border-zinc-300 rounded-md">
                    No tasks in this column
                  </div>
                )}
                {tasks.map((task) => {
                  const p = PRIORITY_STYLES[task.priority] ?? PRIORITY_STYLES.LOW;
                  return (
                    <button
                      key={task.id}
                      onClick={() => openEdit(task)}
                      className="w-full text-left bg-white border border-zinc-200 rounded-md p-3 hover:border-zinc-300 hover:shadow-sm active:scale-[0.99] transition-all"
                    >
                      <h4 className="text-sm font-medium text-zinc-900 mb-1.5 line-clamp-2">
                        {task.title}
                      </h4>
                      {task.description && (
                        <p className="text-xs text-zinc-500 line-clamp-2 mb-2">
                          {task.description}
                        </p>
                      )}
                      <div className="flex items-center justify-between">
                        <span className="inline-flex items-center gap-1.5 text-xs text-zinc-600">
                          <span className={`w-1.5 h-1.5 rounded-full ${p.dot}`} />
                          {p.label}
                        </span>
                        <span className="text-xs text-zinc-400 truncate ml-2">
                          {task.createdByName}
                        </span>
                      </div>
                    </button>
                  );
                })}
              </div>
            </div>
          );
        })}
      </div>

      {modalOpen && (
        <TaskModal
          projectId={projectId}
          defaultStatus={modalStatus}
          task={editingTask}
          onClose={() => setModalOpen(false)}
        />
      )}

      {membersOpen && (
        <MembersModal
          projectId={projectId}
          canManage={project.myRole === "ADMIN"}
          onClose={() => setMembersOpen(false)}
        />
      )}
    </div>
  );
}