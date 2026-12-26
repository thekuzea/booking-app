import { Component, inject } from '@angular/core';
import { Router } from '@angular/router';
import { TokenStorage } from './shared/services/token.storage';

@Component({
  standalone: false,
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent {
  private readonly tokenStorage = inject(TokenStorage);
  private readonly router = inject(Router);

  get isAuthenticated(): boolean {
    return this.tokenStorage.isAuthenticated();
  }

  get isAdmin(): boolean {
    return this.tokenStorage.isAdmin();
  }

  logOut(): void {
    this.tokenStorage.signOut();
    void this.router.navigate(['/login']);
  }
}
