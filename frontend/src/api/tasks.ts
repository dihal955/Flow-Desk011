import { api } from "./client";
import type {
  BoardResponse,
  TaskRequest,
  TaskResponse,
  TaskStatusUpdateRequest,
  TaskPositionRequest,
} from "../types/api";

export async function getBoard(projectId: number): Promise<BoardResponse> {
  const { data } = await api.get<BoardResponse>(
    `/api/projects/${projectId}/board`
  );
  return data;
}

export async function createTask(
  projectId: number,
  req: TaskRequest
): Promise<TaskResponse> {
  const { data } = await api.post<TaskResponse>(
    `/api/projects/${projectId}/tasks`,
    req
  );
  return data;
}

export async function updateTask(
  id: number,
  req: TaskRequest
): Promise<TaskResponse> {
  const { data } = await api.put<TaskResponse>(`/api/tasks/${id}`, req);
  return data;
}

export async function updateTaskStatus(
  id: number,
  req: TaskStatusUpdateRequest
): Promise<TaskResponse> {
  const { data } = await api.patch<TaskResponse>(
    `/api/tasks/${id}/status`,
    req
  );
  return data;
}

export async function deleteTask(id: number): Promise<void> {
  await api.delete(`/api/tasks/${id}`);
}
export async function updateTaskPosition(
  id: number,
  req: TaskPositionRequest
): Promise<TaskResponse> {
  const { data } = await api.patch<TaskResponse>(
    `/api/tasks/${id}/position`,
    req
  );
  return data;
}