import { Sprint, SprintRequest } from '../types';
import { get, post, put, patch, del } from './api';

export function getSprints(): Promise<Sprint[]> {
  return get<Sprint[]>('/sprints');
}

export function getSprintById(id: number): Promise<Sprint> {
  return get<Sprint>(`/sprints/${id}`);
}

export function createSprint(request: SprintRequest): Promise<Sprint> {
  return post<Sprint>('/sprints', request);
}

export function updateSprint(id: number, request: SprintRequest): Promise<Sprint> {
  return put<Sprint>(`/sprints/${id}`, request);
}

export function activateSprint(id: number): Promise<Sprint> {
  return patch<Sprint>(`/sprints/${id}/activate`);
}

export function completeSprint(id: number): Promise<Sprint> {
  return patch<Sprint>(`/sprints/${id}/complete`);
}

export function deleteSprint(id: number): Promise<void> {
  return del(`/sprints/${id}`);
}
