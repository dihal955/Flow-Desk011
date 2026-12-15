export type Role = "SUPER_ADMIN" | "USER";
export type ProjectRole = "ADMIN" | "MEMBER" | "VIEWER";
export type TaskStatus = "TODO" | "IN_PROGRESS" | "COMPLETED";
export type TaskPriority = "HIGH" | "MEDIUM" | "LOW";

export interface AuthResponse {
  token: string;
  userId: number;
  name: string;
  email: string;
  role: Role;
}

export interface ProjectResponse {
  id: number;
  name: string;
  projectKey: string;
  myRole: ProjectRole | null;
}

export interface TaskResponse {
  id: number;
  title: string;
  description: string | null;
  status: TaskStatus;
  priority: TaskPriority;
  projectId: number;
  createdById: number;
  createdByName: string;
  position: number;
}

export interface BoardResponse {
  todo: TaskResponse[];
  inProgress: TaskResponse[];
  completed: TaskResponse[];
}

export interface CommentResponse {
  id: number;
  taskId: number;
  authorId: number;
  authorName: string;
  body: string;
  createdAt: string;
}

export interface ProjectMemberResponse {
  userId: number;
  name: string;
  email: string;
  role: ProjectRole;
}

export interface UserResponse {
  role: Role;
  userId: number;
  name: string;
  email: string;
}

export interface SprintResponse {
  id: number;
  projectId: number;
  name: string;
  startDate: string | null;
  endDate: string | null;
}
// ---- Request payloads ----

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  name: string;
  email: string;
  password: string;
}

export interface ProjectRequest {
  name: string;
  projectKey: string;
}

export interface TaskRequest {
  title: string;
  description: string | null;
  priority: TaskPriority;
}

export interface TaskStatusUpdateRequest {
  status: TaskStatus;
}

export interface TaskPositionRequest {
  status: TaskStatus;
  position: number;
}

export interface CommentRequest {
  body: string;
}

export interface AddProjectMemberRequest {
  userId: number;
  role: ProjectRole;
}

export interface UpdateProjectMemberRoleRequest {
  role: ProjectRole;
}

export interface RoleUpdateRequest {
  role: Role;
}