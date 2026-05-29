import { User, UserRequest, CapacityInfo } from '../types';
import { get, post, put, del } from './api';

export function getUsers(activeOnly?: boolean): Promise<User[]> {
  const query = activeOnly ? '?active=true' : '';
  return get<User[]>(`/users${query}`);
}

export function getUserById(id: number): Promise<User> {
  return get<User>(`/users/${id}`);
}

export function createUser(request: UserRequest): Promise<User> {
  return post<User>('/users', request);
}

export function updateUser(id: number, request: UserRequest): Promise<User> {
  return put<User>(`/users/${id}`, request);
}

export function deleteUser(id: number): Promise<void> {
  return del(`/users/${id}`);
}

export function getSprintCapacities(sprintId: number): Promise<CapacityInfo[]> {
  return get<CapacityInfo[]>(`/users/capacities?sprintId=${sprintId}`);
}

export function getUserCapacity(userId: number, sprintId: number): Promise<CapacityInfo> {
  return get<CapacityInfo>(`/users/${userId}/capacity?sprintId=${sprintId}`);
}
