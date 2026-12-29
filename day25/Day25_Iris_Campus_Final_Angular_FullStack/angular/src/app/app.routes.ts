import { Routes } from '@angular/router';
import { DashboardComponent } from './dashboard.component';
import { StudentFormComponent } from './student-form.component';
import { StudentDetailComponent } from './student-detail.component';

export const routes: Routes = [
  { path: '', component: DashboardComponent },
  { path: 'students/new', component: StudentFormComponent },
  { path: 'students/:id/edit', component: StudentFormComponent },
  { path: 'students/:id', component: StudentDetailComponent },
  { path: '**', redirectTo: '' }
];
