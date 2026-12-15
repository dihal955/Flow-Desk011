import { useState, useEffect, type FormEvent } from "react";
import { X, UserPlus, Trash2 } from "lucide-react";
import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import toast from "react-hot-toast";
import { listMembers, inviteMember, removeMember } from "../api/members";
import type { ProjectRole } from "../types/api";

interface Props {
  projectId: number;
  canManage: boolean;
  onClose: () => void;
}

export default function MembersModal({ projectId, canManage, onClose }: Props) {
  const [email, setEmail] = useState("");
  const [role, setRole] = useState<ProjectRole>("MEMBER");
  const queryClient = useQueryClient();

  useEffect(() => {
    function onKey(e: KeyboardEvent) {
      if (e.key === "Escape") onClose();
    }
    window.addEventListener("keydown", onKey);
    return () => window.removeEventListener("keydown", onKey);
  }, [onClose]);

  const { data: members, isLoading } = useQuery({
    queryKey: ["members", projectId],
    queryFn: () => listMembers(projectId),
  });

  const inviteMutation = useMutation({
    mutationFn: () => inviteMember(projectId, email, role),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["members", projectId] });
      toast.success(`Invited ${email}`);
      setEmail("");
    },
    onError: (err: any) => {
      toast.error(err?.response?.data?.detail ?? "Invite failed");
    },
  });

  const removeMutation = useMutation({
    mutationFn: (userId: number) => removeMember(projectId, userId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["members", projectId] });
      toast.success("Member removed");
    },
    onError: (err: any) => {
      toast.error(err?.response?.data?.detail ?? "Remove failed");
    },
  });

  function handleInvite(e: FormEvent) {
    e.preventDefault();
    inviteMutation.mutate();
  }

  return (
    <div
      className="fixed inset-0 bg-zinc-900/50 flex items-center justify-center z-50 p-4 backdrop-blur-sm"
      onClick={onClose}
    >
      <div
        className="bg-white rounded-lg border border-zinc-200 w-full max-w-lg shadow-xl"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="flex items-center justify-between px-6 py-4 border-b border-zinc-200">
          <h2 className="text-base font-medium text-zinc-900">Members</h2>
          <button
            onClick={onClose}
            className="text-zinc-400 hover:text-zinc-600 p-1 rounded hover:bg-zinc-100 transition-colors"
            aria-label="Close"
          >
            <X size={16} />
          </button>
        </div>

        <div className="p-6 space-y-5 max-h-[70vh] overflow-y-auto">
          {canManage && (
            <form onSubmit={handleInvite} className="space-y-2">
              <label className="block text-xs font-medium text-zinc-700">
                Invite by email
              </label>
              <div className="flex gap-2">
                <input
                  type="email"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  required
                  placeholder="teammate@example.com"
                  className="flex-1 px-3 py-2 text-sm bg-white border border-zinc-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500/20 focus:border-blue-500 transition"
                />
                <select
                  value={role}
                  onChange={(e) => setRole(e.target.value as ProjectRole)}
                  className="px-2 py-2 text-sm bg-white border border-zinc-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500/20 focus:border-blue-500"
                >
                  <option value="MEMBER">Member</option>
                  <option value="VIEWER">Viewer</option>
                </select>
                <button
                  type="submit"
                  disabled={inviteMutation.isPending}
                  className="inline-flex items-center gap-1.5 px-3 py-2 bg-blue-600 hover:bg-blue-700 active:scale-[0.98] text-white text-sm font-medium rounded-md transition disabled:opacity-50 disabled:cursor-not-allowed"
                >
                  <UserPlus size={14} />
                  {inviteMutation.isPending ? "Inviting..." : "Invite"}
                </button>
              </div>
              <p className="text-xs text-zinc-500">
                They need an existing account. Ask them to register first.
              </p>
            </form>
          )}

          <div>
            <p className="text-xs font-medium text-zinc-700 mb-2">
              Current members {members && `(${members.length})`}
            </p>
            {isLoading && (
              <div className="space-y-2">
                <div className="animate-pulse bg-zinc-200 rounded h-14" />
                <div className="animate-pulse bg-zinc-200 rounded h-14" />
              </div>
            )}
            <div className="space-y-1.5">
              {members?.map((m) => (
                <div
                  key={m.userId}
                  className="flex items-center justify-between px-3 py-2.5 bg-zinc-50 border border-zinc-200 rounded-md"
                >
                  <div className="min-w-0">
                    <p className="text-sm font-medium text-zinc-900 truncate">
                      {m.name}
                    </p>
                    <p className="text-xs text-zinc-500 truncate">{m.email}</p>
                  </div>
                  <div className="flex items-center gap-2 shrink-0">
                    <span
                      className={`text-xs px-2 py-0.5 rounded font-medium ${
                        m.role === "ADMIN"
                          ? "bg-blue-100 text-blue-700"
                          : m.role === "MEMBER"
                          ? "bg-zinc-200 text-zinc-700"
                          : "bg-zinc-100 text-zinc-500"
                      }`}
                    >
                      {m.role.toLowerCase()}
                    </span>
                    {canManage && m.role !== "ADMIN" && (
                      <button
                        onClick={() => removeMutation.mutate(m.userId)}
                        disabled={removeMutation.isPending}
                        className="text-zinc-400 hover:text-red-600 p-1 rounded hover:bg-red-50 transition"
                        aria-label={`Remove ${m.name}`}
                      >
                        <Trash2 size={14} />
                      </button>
                    )}
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}