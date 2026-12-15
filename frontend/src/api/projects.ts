import { api } from "./client";
import type { ProjectRequest, ProjectResponse } from "../types/api";

export async function listProjects(): Promise<ProjectResponse[]> {
  const { data } = await api.get<ProjectResponse[]>("/api/projects");
  return data;
}

export async function getProject(id: number): Promise<ProjectResponse> {
  const { data } = await api.get<ProjectResponse>(`/api/projects/${id}`);
  return data;
}

export async function createProject(req: ProjectRequest): Promise<ProjectResponse> {
  const { data } = await api.post<ProjectResponse>("/api/projects", req);
  return data;
}

export async function updateProject(id: number, req: ProjectRequest): Promise<ProjectResponse> {
  const { data } = await api.put<ProjectResponse>(`/api/projects/${id}`, req);
  return data;
}

export async function deleteProject(id: number): Promise<void> {
  await api.delete(`/api/projects/${id}`);
}