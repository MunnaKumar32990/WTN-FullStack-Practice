import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
@Component({ selector: 'app-not-found', imports: [RouterLink], template: `
  <section class="card"><h2>Page not found</h2>
  <p>The page you asked for does not exist.</p>
  <a class="btn" routerLink="/">Go home</a></section>` })
export class NotFound {}
