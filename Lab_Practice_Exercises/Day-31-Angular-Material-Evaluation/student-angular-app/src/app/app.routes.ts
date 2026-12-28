import { Routes } from '@angular/router';
import { Home } from './pages/home/home';
import { Students } from './pages/students/students';
import { Courses } from './pages/courses/courses';
import { About } from './pages/about/about';
import { Login } from './pages/login/login';
import { Register } from './pages/register/register';
import { MaterialStudents } from './pages/material/material-students';
import { NotFound } from './pages/not-found/not-found';
import { authGuard } from './guards/auth-guard';

export const routes: Routes = [
  { path: '', component: Home },
  { path: 'students', component: Students, canActivate: [authGuard] },
  { path: 'courses', component: Courses },
  { path: 'about', component: About },
  { path: 'login', component: Login },
  { path: 'register', component: Register },
  { path: 'material', component: MaterialStudents },
  { path: '**', component: NotFound },
];
