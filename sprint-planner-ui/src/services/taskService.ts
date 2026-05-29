import { Task, TaskRequest, TaskAssignment, TaskAssignmentRequest, TaskStatus } from '../types';
import { get, post, put, patch, del } from './api';

export function getTasksBySprint(sprintId: number): Promise<Task[]> {
  return get<Task[]>(`/tasks?sprintId=${sprintId}`);
}

export function getTasksByUser(userId: number): Promise<Task[]> {
  return get<Task[]>(`/tasks?userId=${userId}`);
}

export function getTasksByUserAndSprint(userId: number, sprintId: number): Promise<Task[]> {
  return get<Task[]>(`/tasks?userId=${userId}&sprintId=${sprintId}`);
}

export function getTaskById(id: number): Promise<Task> {
  return get<Task>(`/tasks/${id}`);
}

export function createTask(request: TaskRequest): Promise<Task> {
  return post<Task>('/tasks', request);
}

export function updateTask(id: number, request: TaskRequest): Promise<Task> {
  return put<Task>(`/tasks/${id}`, request);
}

export function updateTaskStatus(id: number, status: TaskStatus): Promise<Task> {
  return patch<Task>(`/tasks/${id}/status?status=${status}`);
}

export function deleteTask(id: number): Promise<void> {
  return del(`/tasks/${id}`);
}

export function assignUser(request: TaskAssignmentRequest): Promise<TaskAssignment> {
  return post<TaskAssignment>('/tasks/assignments', request);
}

export function removeAssignment(id: number): Promise<void> {
  return del(`/tasks/assignments/${id}`);
}

export function getTaskAssignments(taskId: number): Promise<TaskAssignment[]> {
  return get<TaskAssignment[]>(`/tasks/${taskId}/assignments`);
}
