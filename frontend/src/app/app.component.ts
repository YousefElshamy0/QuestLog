import { Component, inject } from '@angular/core';
import { Router, RouterOutlet } from '@angular/router';
import { AuthService } from './core/auth.service';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent {
  readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  logout(): void {
    const goToLogin = () => {
      this.auth.clear();
      this.router.navigate(['/login']);
    };
    this.auth.logout().subscribe({ complete: goToLogin, error: goToLogin });
  }
}
