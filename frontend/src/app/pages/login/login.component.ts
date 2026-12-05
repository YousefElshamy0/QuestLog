import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { QuestIconComponent } from '../../shared/quest-icon/quest-icon.component';

@Component({
  selector: 'app-login',
  imports: [QuestIconComponent, ReactiveFormsModule],
  templateUrl: './login.component.html',
  styleUrl: './login.component.css'
})
export class LoginComponent implements OnInit {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly form = inject(FormBuilder).nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', Validators.required]
  });
  readonly error = signal<string | null>(null);
  readonly loading = signal(false);

  ngOnInit(): void {
    // Also fetches the CSRF cookie the login request needs.
    this.auth.loadCurrentUser().subscribe(user => {
      if (user) {
        this.router.navigate(['/tasks']);
      }
    });
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const { email, password } = this.form.getRawValue();
    this.loading.set(true);
    this.error.set(null);
    this.auth.login(email, password).subscribe({
      next: () => this.router.navigate(['/tasks']),
      error: () => {
        this.error.set('Invalid email or password');
        this.loading.set(false);
      }
    });
  }
}
