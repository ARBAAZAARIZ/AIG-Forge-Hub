// This is the file: src/app/header/header.ts

import { Component } from '@angular/core';
import { Auth, UserProfile } from '../auth'; // 1. IMPORT
import { Router } from '@angular/router';
import { Observable } from 'rxjs'; // 2. IMPORT
import { CommonModule } from '@angular/common'; // 3. IMPORT

@Component({
  selector: 'app-header',
  standalone: true, // 4. MAKE IT STANDALONE
  imports: [
    CommonModule // 5. ADD CommonModule (for AsyncPipe)
  ],
  templateUrl: './header.html',
  styleUrls: ['./header.scss']
})
export class Header { // Using your class name "Header"

  // 6. This is our "stream" of user data
  public currentUser$: Observable<UserProfile | null>;

  constructor(
    private authService: Auth, 
    private router: Router
  ) {
    // 7. We "connect" our stream to the stream from the AuthService
    this.currentUser$ = this.authService.currentUser$;
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['']);
  }
}