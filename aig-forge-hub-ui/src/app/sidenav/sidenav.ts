// This is the file: src/app/sidenav/sidenav.component.ts

import { Component } from '@angular/core';
import { CommonModule } from '@angular/common'; // 1. IMPORT CommonModule

import { Observable } from 'rxjs'; // 3. IMPORT
import { Auth, UserProfile } from '../auth';
import { RouterLink, RouterLinkActive } from '@angular/router';

@Component({
  selector: 'app-sidenav',
  standalone: true,
  imports: [
    CommonModule, // 4. ADD CommonModule (for *ngIf and AsyncPipe)
    RouterLinkActive,
    RouterLink
  ],
  templateUrl: './sidenav.html',
  styleUrls: ['./sidenav.scss']
})
export class Sidenav {
  
  // 5. This is our "stream" of user data
  public currentUser$: Observable<UserProfile | null>;

  constructor(private authService: Auth) {
    // 6. We "connect" our stream to the stream from the AuthService
    this.currentUser$ = this.authService.currentUser$;
  }
}