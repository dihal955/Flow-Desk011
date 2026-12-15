import { api } from "./client";
import type { ProjectMemberResponse, ProjectRole } from "../types/api";

export async function listMembers(
  projectId: number
): Promise<ProjectMemberResponse[]> {
  const { data } = await api.get<ProjectMemberResponse[]>(
    `/api/projects/${projectId}/members`
  );
  return data;
}

export async function inviteMember(
  projectId: number,
  email: string,
  role: ProjectRole
): Promise<ProjectMemberResponse> {
  const { data } = await api.post<ProjectMemberResponse>(
    `/api/projects/${projectId}/members/by-email`,
    { email, role }
  );
  return data;
}

export async function removeMember(
  projectId: number,
  userId: number
): Promise<void> {
  await api.delete(`/api/projects/${projectId}/members/${userId}`);
}