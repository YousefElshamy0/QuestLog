import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterOutlet } from '@angular/router';
import { AuthService } from './core/auth.service';
import { QuestIconComponent } from './shared/quest-icon/quest-icon.component';
import { ToastComponent } from './shared/toast/toast.component';

@Component({
  selector: 'app-root',
  imports: [QuestIconComponent, RouterLink, RouterOutlet, ToastComponent],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent {
  readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  initials(name: string): string {
    return name
      .split(' ')
      .filter(Boolean)
      .slice(0, 2)
      .map(part => part[0].toUpperCase())
      .join('');
  }

  logout(): void {
    const goToLogin = () => {
      this.auth.clear();
      this.router.navigate(['/login']);
    };
    this.auth.logout().subscribe({ complete: goToLogin, error: goToLogin });
  }
}
