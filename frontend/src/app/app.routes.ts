import { Routes } from '@angular/router';
import { adminGuard } from './core/admin.guard';
import { authGuard } from './core/auth.guard';
import { LoginComponent } from './pages/login/login.component';
import { TaskFormComponent } from './pages/task-form/task-form.component';
import { TaskListComponent } from './pages/task-list/task-list.component';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'tasks' },
  { path: 'login', component: LoginComponent, title: 'QuestLog - Login' },
  { path: 'tasks', component: TaskListComponent, canActivate: [authGuard], title: 'QuestLog - Tasks' },
  { path: 'tasks/new', component: TaskFormComponent, canActivate: [authGuard, adminGuard], title: 'QuestLog - New task' },
  { path: 'tasks/:id/edit', component: TaskFormComponent, canActivate: [authGuard, adminGuard], title: 'QuestLog - Edit task' },
  { path: '**', redirectTo: 'tasks' }
];
