import { Component } from '@angular/core';
import { RouterLink,RouterLinkActive,RouterOutlet } from '@angular/router';
@Component({selector:'app-root',standalone:true,imports:[RouterLink,RouterLinkActive,RouterOutlet],template:`
<header class="topbar"><a class="brand" routerLink="/home"><span class="brand-mark">I</span> Iris Campus</a><nav><a routerLink="/home" routerLinkActive="active">Home</a><a routerLink="/students" routerLinkActive="active">Students</a><a routerLink="/add-student" routerLinkActive="active" class="nav-cta">+ Add Student</a></nav></header>
<main><router-outlet /></main><footer>IRIS CAMPUS <span>Student Management • Day 23 Lab</span></footer>`})
export class AppComponent {}
