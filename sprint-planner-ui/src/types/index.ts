export type Role = 'DEVELOPER' | 'ANALYST' | 'TESTER';
export type SprintStatus = 'PLANNED' | 'ACTIVE' | 'COMPLETED' | 'CANCELLED';
export type TaskStatus = 'BACKLOG' | 'TODO' | 'IN_PROGRESS' | 'IN_REVIEW' | 'DONE' | 'BLOCKED';
export type Priority = 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';

export interface User {
  id: number;
  fullName: string;
  email: string;
  roles: Role[];
  capacityHours: number;
  active: boolean;
}

export interface UserRequest {
  fullName: string;
  email: string;
  password?: string;
  roles: Role[];
  capacityHours: number;
  active?: boolean;
}

export interface Sprint {
  id: number;
  name: string;
  goal: string;
  startDate: string;
  endDate: string;
  status: SprintStatus;
  totalTasks: number;
  totalEffort: number;
  completedTasks: number;
  completionPercentage: number;
}

export interface SprintRequest {
  name: string;
  goal?: string;
  startDate: string;
  endDate: string;
  status?: SprintStatus;
}

export interface Task {
  id: number;
  title: string;
  description: string;
  sprintId: number | null;
  sprintName: string | null;
  status: TaskStatus;
  priority: Priority;
  effortDeveloper: number;
  effortAnalyst: number;
  effortTester: number;
  totalEffort: number;
  assignments: TaskAssignment[];
  createdById: number | null;
  createdByName: string | null;
  deletable: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface TaskRequest {
  title: string;
  description?: string;
  sprintId?: number;
  status?: TaskStatus;
  priority?: Priority;
  effortDeveloper?: number;
  effortAnalyst?: number;
  effortTester?: number;
}

export interface TaskAssignment {
  id: number;
  taskId: number;
  userId: number;
  userFullName: string;
  assignedRole: Role;
}

export interface TaskAssignmentRequest {
  taskId: number;
  userId: number;
  assignedRole: Role;
}

export interface CapacityInfo {
  userId: number;
  userFullName: string;
  capacityHours: number;
  totalLoad: number;
  usagePercentage: number;
  overloaded: boolean;
  roleLoads: RoleLoad[];
}

export interface RoleLoad {
  role: Role;
  load: number;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface LoginResponse {
  id: number;
  fullName: string;
  email: string;
  roles: Role[];
  admin: boolean;
  message: string;
}

export interface ApiError {
  timestamp: string;
  status: number;
  error: string;
  ruleCode?: string;
  fieldErrors?: Record<string, string>;
}
