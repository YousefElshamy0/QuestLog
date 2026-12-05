export type TaskStatus = 'TODO' | 'IN_PROGRESS' | 'DONE';

export const STATUSES: TaskStatus[] = ['TODO', 'IN_PROGRESS', 'DONE'];

export const STATUS_LABELS: Record<TaskStatus, string> = {
  TODO: 'To Do',
  IN_PROGRESS: 'In Progress',
  DONE: 'Done'
};

export interface Task {
  id: number;
  title: string;
  description: string | null;
  dueDate: string; // yyyy-MM-dd
  status: TaskStatus;
  assigneeId: number;
  assigneeName: string;
  createdByName: string;
  createdAt: string;
  updatedAt: string;
}

export interface TaskRequest {
  title: string;
  description: string | null;
  dueDate: string;
  assigneeId: number;
}

export interface TaskSummary {
  total: number;
  todo: number;
  inProgress: number;
  done: number;
}

export interface HistoryEntry {
  id: number;
  oldStatus: TaskStatus;
  newStatus: TaskStatus;
  changedByName: string;
  changedAt: string;
}

/** A task is overdue when its due date has passed and it is not done yet. */
export function isOverdue(task: Task, today: Date = new Date()): boolean {
  return task.status !== 'DONE' && task.dueDate < toIsoDate(today);
}

function toIsoDate(date: Date): string {
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  return `${date.getFullYear()}-${month}-${day}`;
}
