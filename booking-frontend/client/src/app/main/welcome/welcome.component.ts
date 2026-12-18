import { Component, inject } from '@angular/core';
import { TokenStorage } from '../../shared/services/token.storage';

@Component({
  standalone: false,
  selector: 'app-welcome',
  templateUrl: './welcome.component.html',
  styleUrls: ['./welcome.component.css']
})
export class WelcomeComponent {
  private readonly tokenStorage = inject(TokenStorage);

  get isAuthenticated(): boolean {
    return this.tokenStorage.isAuthenticated();
  }
}
