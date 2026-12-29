import { Component } from '@angular/core';
import { RouterLink, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterLink, RouterOutlet],
  template: `
    <div class="shell">
      <aside class="sidebar">
        <div class="brand"><div class="brand-mark">I</div><div><strong>Iris Campus</strong><small>STUDENT PORTAL</small></div></div>
        <nav><a routerLink="/" class="nav-link">▦ &nbsp; Dashboard</a><a routerLink="/" class="nav-link">♙ &nbsp; Students</a></nav>
        <div class="side-note"><span class="live-dot"></span> Academic system online</div>
      </aside>
      <main class="main">
        <header class="topbar"><div><span class="eyebrow">CAMPUS MANAGEMENT</span><h1>Student Dashboard</h1></div><div class="profile"><div class="avatar">AD</div><span>Admin User<br><small>Administrator</small></span></div></header>
        <router-outlet></router-outlet>
        <footer>© 2026 Iris Campus <span>Student Management System · Day 25 Final Evaluation</span></footer>
      </main>
    </div>
  `
})
export class AppComponent {}
