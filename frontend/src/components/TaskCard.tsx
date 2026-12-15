import { useSortable } from "@dnd-kit/sortable";
import { CSS } from "@dnd-kit/utilities";
import Avatar from "./Avatar";
import type { TaskResponse } from "../types/api";

const PRIORITY_STYLES: Record<string, { badge: string; label: string }> = {
  HIGH: { badge: "bg-red-100 text-red-700 border-red-200", label: "High" },
  MEDIUM: { badge: "bg-amber-100 text-amber-700 border-amber-200", label: "Medium" },
  LOW: { badge: "bg-zinc-100 text-zinc-600 border-zinc-200", label: "Low" },
};

interface Props {
  task: TaskResponse;
  isMine: boolean;
  canEdit: boolean;
  onClick: () => void;
}

export default function TaskCard({ task, isMine, canEdit, onClick }: Props) {
  const {
    attributes,
    listeners,
    setNodeRef,
    transform,
    transition,
    isDragging,
  } = useSortable({ id: task.id, disabled: !canEdit });

  const style = {
    transform: CSS.Transform.toString(transform),
    transition,
    opacity: isDragging ? 0.4 : 1,
    zIndex: isDragging ? 50 : 1,
  };

  const p = PRIORITY_STYLES[task.priority] ?? PRIORITY_STYLES.LOW;

  return (
    <div
      ref={setNodeRef}
      style={style}
      {...attributes}
      {...listeners}
      onClick={onClick}
      className={`w-full text-left bg-white border rounded-md p-3 hover:border-zinc-300 hover:shadow-sm transition-all select-none ${
        canEdit ? "cursor-grab active:cursor-grabbing" : ""
      } ${
        isMine
          ? "border-l-2 border-l-blue-500 border-zinc-200"
          : "border-zinc-200"
      } ${isDragging ? "shadow-lg ring-2 ring-blue-500/40" : ""}`}
    >
      <h4 className="text-sm font-medium text-zinc-900 mb-1.5 line-clamp-2">
        {task.title}
      </h4>
      {task.description && (
        <p className="text-xs text-zinc-500 line-clamp-2 mb-2">
          {task.description}
        </p>
      )}
      <div className="flex items-center justify-between gap-2">
        <span
          className={`text-[11px] px-1.5 py-0.5 rounded border font-medium ${p.badge}`}
        >
          {p.label}
        </span>
        <div className="flex items-center gap-1.5 min-w-0">
          <Avatar name={task.createdByName} size="sm" />
          <span className="text-xs text-zinc-500 truncate">
            {task.createdByName.split(" ")[0]}
          </span>
        </div>
      </div>
    </div>
  );
}