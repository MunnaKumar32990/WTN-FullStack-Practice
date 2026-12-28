import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { Auth } from '../../services/auth';

@Component({ selector: 'app-login', imports: [FormsModule], templateUrl: './login.html' })
export class Login {
  private readonly auth = inject(Auth);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  protected name = '';
  protected email = '';
  protected role = 'student';
  protected readonly error = signal('');

  protected submit(): void {
    if (!this.name.trim()) { this.error.set('Please enter your name.'); return; }
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(this.email.trim())) {
      this.error.set('Enter a valid email address.'); return;
    }
    this.auth.login({ name: this.name.trim(), email: this.email.trim(), role: this.role });
    const returnUrl = this.route.snapshot.queryParamMap.get('returnUrl') || '/students';
    void this.router.navigateByUrl(returnUrl);
  }
}
