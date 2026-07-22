import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatChipsModule } from '@angular/material/chips';
import { Project } from '../../../core/models/project.model';
import { ProjectService } from '../../../core/services/project.service';
import {
  Task,
  TASK_STATUSES,
  TASK_STATUS_LABELS,
  TaskPriority,
  TaskStatus,
} from '../../../core/models/task.model';
import { TaskService } from '../../../core/services/task.service';

@Component({
  selector: 'app-board',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    RouterLink,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatChipsModule,
  ],
  templateUrl: './board.component.html',
  styleUrl: './board.component.scss',
})
export class BoardComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly projectService = inject(ProjectService);
  private readonly taskService = inject(TaskService);
  private readonly fb = inject(FormBuilder);

  readonly projectId = this.route.snapshot.paramMap.get('id')!;
  readonly project = signal<Project | null>(null);
  readonly tasks = signal<Task[]>([]);
  readonly showForm = signal(false);
  readonly errorMessage = signal<string | null>(null);

  readonly statuses = TASK_STATUSES;
  readonly statusLabels = TASK_STATUS_LABELS;

  readonly columns = computed(() => {
    const grouped: Record<TaskStatus, Task[]> = { TODO: [], IN_PROGRESS: [], DONE: [] };
    for (const task of this.tasks()) {
      grouped[task.status].push(task);
    }
    return grouped;
  });

  readonly form = this.fb.group({
    title: ['', [Validators.required, Validators.maxLength(200)]],
    description: [''],
    priority: ['MEDIUM' as TaskPriority, [Validators.required]],
    dueDate: [''],
  });

  ngOnInit(): void {
    this.projectService.get(this.projectId).subscribe((project) => this.project.set(project));
    this.loadTasks();
  }

  loadTasks(): void {
    this.taskService.listByProject(this.projectId).subscribe((tasks) => this.tasks.set(tasks));
  }

  toggleForm(): void {
    this.showForm.update((v) => !v);
    this.errorMessage.set(null);
  }

  createTask(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const raw = this.form.getRawValue();
    this.taskService
      .create(this.projectId, {
        title: raw.title!,
        description: raw.description || null,
        priority: raw.priority!,
        assigneeId: null,
        dueDate: raw.dueDate || null,
      })
      .subscribe({
        next: () => {
          this.form.reset({ priority: 'MEDIUM' });
          this.showForm.set(false);
          this.loadTasks();
        },
        error: (err) => this.errorMessage.set(err?.error?.message ?? 'No se pudo crear la tarea'),
      });
  }

  moveTask(task: Task, status: TaskStatus): void {
    if (task.status === status) {
      return;
    }
    this.taskService.updateStatus(task.id, status).subscribe(() => this.loadTasks());
  }

  deleteTask(task: Task): void {
    this.taskService.delete(task.id).subscribe(() => this.loadTasks());
  }

  priorityClass(priority: TaskPriority): string {
    return `priority-${priority.toLowerCase()}`;
  }
}
