import {Routes} from '@angular/router';
import {HomeComponent} from './pages/home.component';
import {StudentsComponent} from './pages/students.component';
import {TemplateFormComponent} from './pages/template-form.component';
import {ReactiveFormComponent} from './pages/reactive-form.component';
export const routes:Routes=[
{path:'home',component:HomeComponent},{path:'students',component:StudentsComponent},
{path:'template-form',component:TemplateFormComponent},{path:'reactive-form',component:ReactiveFormComponent},
{path:'',redirectTo:'home',pathMatch:'full'},{path:'**',redirectTo:'home'}];
