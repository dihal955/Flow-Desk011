import { useState } from "react";
import { useParams, Link, useNavigate } from "react-router-dom";
import { useQuery, useQueryClient } from "@tanstack/react-query";
import {
  DndContext,
  type DragEndEvent,
  PointerSensor,
  useSensor,
  useSensors,
  useDroppable,
  closestCorners,
} from "@dnd-kit/core";
import {
  SortableContext,
  verticalListSortingStrategy,
} from "@dnd-kit/sortable";
import { Plus, ArrowLeft, Users } from "lucide-react";
import toast from "react-hot-toast";
import { getProject } from "../api/projects";
import { getBoard, updateTaskPosition } from "../api/tasks";
import TaskModal from "../components/TaskModal";
import MembersModal from "../components/MembersModal";
import TaskCard from "../components/TaskCard";
import { useAuth } from "../auth/AuthContext";
import type { BoardResponse, TaskResponse, TaskStatus } from "../types/api";

const COLUMNS: {
  status: TaskStatus;
  label: string;
  bg: string;
  dot: string;
  text: string;
}[] = [
  { status: "TODO", label: "To do", bg: "bg-zinc-100", dot: "bg-zinc-400", text: "text-zinc-700" },
  { status: "IN_PROGRESS", label: "In progress", bg: "bg-blue-50", dot: "bg-blue-500", text: "text-blue-700" },
  { status: "COMPLETED", label: "Completed", bg: "bg-emerald-50", dot: "bg-emerald-500", text: "text-emerald-700" },
];

function ColumnDropzone({
  status,
  bg,
  children,
}: {
  status: TaskStatus;
  bg: string;
  children: React.ReactNode;
}) {
  const { setNodeRef, isOver } = useDroppable({ id: status });
  return (
    <div
      ref={setNodeRef}
      className={`${bg} rounded-lg p-3 min-h-[500px] flex flex-col transition-all ${
        isOver ? "ring-2 ring-blue-400 ring-inset" : ""
      }`}
    >
      {children}
    </div>
  );
}

export default function BoardPage() {
  const { id } = useParams();
  const projectId = Number(id);
  const navigate = useNavigate();
  const { user } = useAuth();
  const queryClient = useQueryClient();

  const [modalOpen, setModalOpen] = useState(false);
  const [modalStatus, setModalStatus] = useState<TaskStatus>("TODO");
  const [editingTask, setEditingTask] = useState<TaskResponse | undefined>();
  const [membersOpen, setMembersOpen] = useState(false);

  const sensors = useSensors(
    useSensor(PointerSensor, { activationConstraint: { distance: 8 } })
  );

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
            <div key={i} className="animate-pulse bg-zinc-100 rounded-lg h-[500px]" />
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

  function findTaskStatus(taskId: number): TaskStatus | null {
    for (const s of ["TODO", "IN_PROGRESS", "COMPLETED"] as TaskStatus[]) {
      if (tasksByStatus[s].some((t) => t.id === taskId)) return s;
    }
    return null;
  }

  function handleDragEnd(event: DragEndEvent) {
    const { active, over } = event;
    if (!over || active.id === over.id) return;

    const activeId = Number(active.id);
    const fromStatus = findTaskStatus(activeId);
    if (!fromStatus) return;
    const activeTask = tasksByStatus[fromStatus].find((t) => t.id === activeId);
    if (!activeTask) return;

    let toStatus: TaskStatus;
    let toPosition: number;

    const overStr = String(over.id);
    if (["TODO", "IN_PROGRESS", "COMPLETED"].includes(overStr)) {
      toStatus = overStr as TaskStatus;
      toPosition = tasksByStatus[toStatus].filter((t) => t.id !== activeId).length;
    } else {
      const overTaskId = Number(over.id);
      const overStatus = findTaskStatus(overTaskId);
      if (!overStatus) return;
      toStatus = overStatus;
      const column = tasksByStatus[toStatus].filter((t) => t.id !== activeId);
      const idx = column.findIndex((t) => t.id === overTaskId);
      toPosition = idx >= 0 ? idx : column.length;
    }

    const queryKey = ["board", projectId];
    const previous = queryClient.getQueryData<BoardResponse>(queryKey);

    if (previous) {
      const removeFrom = (list: TaskResponse[]) =>
        list.filter((t) => t.id !== activeId);
      const newBoard: BoardResponse = {
        todo: fromStatus === "TODO" ? removeFrom(previous.todo) : [...previous.todo],
        inProgress:
          fromStatus === "IN_PROGRESS"
            ? removeFrom(previous.inProgress)
            : [...previous.inProgress],
        completed:
          fromStatus === "COMPLETED"
            ? removeFrom(previous.completed)
            : [...previous.completed],
      };
      const moved = { ...activeTask, status: toStatus, position: toPosition };
      const insert = (list: TaskResponse[]) => {
        const arr = [...list];
        arr.splice(toPosition, 0, moved);
        return arr;
      };
      if (toStatus === "TODO") newBoard.todo = insert(newBoard.todo);
      else if (toStatus === "IN_PROGRESS") newBoard.inProgress = insert(newBoard.inProgress);
      else newBoard.completed = insert(newBoard.completed);

      queryClient.setQueryData(queryKey, newBoard);
    }

    updateTaskPosition(activeId, { status: toStatus, position: toPosition })
      .then(() => {
        queryClient.invalidateQueries({ queryKey });
      })
      .catch(() => {
        if (previous) queryClient.setQueryData(queryKey, previous);
        toast.error("Failed to move task");
        queryClient.invalidateQueries({ queryKey });
      });
  }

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

      <DndContext
        sensors={sensors}
        collisionDetection={closestCorners}
        onDragEnd={handleDragEnd}
      >
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          {COLUMNS.map(({ status, label, bg, dot, text }) => {
            const tasks = tasksByStatus[status];
            return (
              <ColumnDropzone key={status} status={status} bg={bg}>
                <div className="flex items-center gap-2 mb-3 px-1">
                  <span className={`w-2 h-2 rounded-full ${dot}`} />
                  <h3 className={`text-sm font-medium ${text}`}>{label}</h3>
                  <span className="text-xs text-zinc-600 bg-white border border-zinc-200 rounded px-1.5 py-0.5">
                    {tasks.length}
                  </span>
                </div>

                <SortableContext
                  items={tasks.map((t) => t.id)}
                  strategy={verticalListSortingStrategy}
                >
                  <div className="space-y-2 flex-1">
                    {tasks.length === 0 && (
                      <div className="text-xs text-zinc-400 text-center py-10 border border-dashed border-zinc-300 rounded-md">
                        No tasks in this column
                      </div>
                    )}
                    {tasks.map((task) => (
                      <TaskCard
                        key={task.id}
                        task={task}
                        isMine={user?.userId === task.createdById}
                        canEdit={canEdit}
                        onClick={() => openEdit(task)}
                      />
                    ))}
                  </div>
                </SortableContext>

                {canEdit && (
                  <button
                    onClick={() => openCreate(status)}
                    className="mt-2 w-full text-left inline-flex items-center gap-1.5 text-xs text-zinc-600 hover:text-zinc-900 px-2 py-2 rounded-md hover:bg-white/70 transition-colors"
                  >
                    <Plus size={12} />
                    Add a card
                  </button>
                )}
              </ColumnDropzone>
            );
          })}
        </div>
      </DndContext>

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