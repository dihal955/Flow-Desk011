import { api } from "./client";
import type { AuthResponse, LoginRequest, RegisterRequest } from "../types/api";

export async function demoLogin(): Promise<AuthResponse> {
  const { data } = await api.post<AuthResponse>("/api/auth/demo");
  return data;
}

export async function login(req: LoginRequest): Promise<AuthResponse> {
  const { data } = await api.post<AuthResponse>("/api/auth/login", req);
  return data;
}

export async function register(req: RegisterRequest): Promise<AuthResponse> {
  const { data } = await api.post<AuthResponse>("/api/auth/register", req);
  return data;
}