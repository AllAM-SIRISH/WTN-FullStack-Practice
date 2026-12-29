import { Routes } from '@angular/router';
import { HomeComponent } from './pages/home.component';
import { StudentsComponent } from './pages/students.component';
import { StudentDetailsComponent } from './pages/student-details.component';
import { AddStudentComponent } from './pages/add-student.component';
export const routes:Routes=[
{path:'home',component:HomeComponent},{path:'students',component:StudentsComponent},
{path:'students/:id',component:StudentDetailsComponent},{path:'add-student',component:AddStudentComponent},
{path:'',redirectTo:'home',pathMatch:'full'},{path:'**',redirectTo:'home'}];
