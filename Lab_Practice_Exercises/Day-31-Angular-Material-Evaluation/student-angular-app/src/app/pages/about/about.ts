import { Component } from '@angular/core';
@Component({ selector: 'app-about', template: `
  <section class="card"><h2>About</h2>
  <p>Day 29 - Angular Routing and REST API Integration. The frontend
  talks to the API gateway at http://localhost:8080/api, which routes
  /api/students, /api/courses and /api/marks to the student, course
  and marks microservices.</p></section>` })
export class About {}
