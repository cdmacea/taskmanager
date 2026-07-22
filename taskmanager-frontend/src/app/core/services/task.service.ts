import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Task, TaskRequest, TaskStatus } from '../models/task.model';

@Injectable({ providedIn: 'root' })
export class TaskService {
  constructor(private http: HttpClient) {}

  listByProject(projectId: string): Observable<Task[]> {
    return this.http.get<Task[]>(`${environment.apiUrl}/projects/${projectId}/tasks`);
  }

  create(projectId: string, request: TaskRequest): Observable<Task> {
    return this.http.post<Task>(`${environment.apiUrl}/projects/${projectId}/tasks`, request);
  }

  update(taskId: string, request: TaskRequest): Observable<Task> {
    return this.http.put<Task>(`${environment.apiUrl}/tasks/${taskId}`, request);
  }

  updateStatus(taskId: string, status: TaskStatus): Observable<Task> {
    return this.http.patch<Task>(`${environment.apiUrl}/tasks/${taskId}/status`, { status });
  }

  delete(taskId: string): Observable<void> {
    return this.http.delete<void>(`${environment.apiUrl}/tasks/${taskId}`);
  }
}
