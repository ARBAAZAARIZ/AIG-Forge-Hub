

// This is the file: src/app/auth.service.ts

import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap, BehaviorSubject, of, catchError } from 'rxjs'; // 1. Import BehaviorSubject
import { jwtDecode } from 'jwt-decode';

// 1. We create a "UserProfile" interface to define our user's data
export interface UserProfile {
  exp: number;      // Expiration
  sub: string;      // Subject (this is the USERNAME)
  role: string;
  userId: number;
}



// The "shape" of the data inside our token 
interface DecodedToken {
  exp: number; // Expiration
  sub: string; // Subject (Username)
  role: string;
}

@Injectable({
  providedIn: 'root'
})
export class Auth {

  private loginUrl = 'http://localhost:9191/auth/login';

  private refreshUrl = 'http://localhost:9191/auth/refresh';

  // 2. THIS IS OUR NEW "USER DATA" BOX
  // It holds the user's profile (or null if logged out)
  private currentUserSubject = new BehaviorSubject<UserProfile | null>(null);
  
  // 2. THIS IS OUR NEW "IN-MEMORY" STORAGE
  // A BehaviorSubject is a special "box" that holds a value (our token).
  // It's private, so XSS scripts CANNOT access it.
  private accessTokenSubject = new BehaviorSubject<string | null>(null);

  // 3. This is a "public" stream. Any component (like Sidenav)
  //    can "subscribe" to this to get updates on the current user.
  public currentUser$ = this.currentUserSubject.asObservable();

  // We will still save the "safer" refresh token to localStorage
  private readonly REFRESH_KEY = 'aig_refresh_token';

  constructor(private http: HttpClient) { }

  /**
   * Helper method to get the current user data *right now*.
   */
  public get currentUserValue(): UserProfile | null {
    return this.currentUserSubject.getValue();
  }

 /**
   * Calls the login API.
   */
  login(credentials: any): Observable<any> {
    return this.http.post(this.loginUrl, credentials).pipe(
      tap((response: any) => {
        // On login, save both tokens
        this.saveTokens(response.accessToken, response.refreshToken);
        this.decodeAndStoreTokens(response.accessToken, response.refreshToken);
      })
    );
  }

  /**
   * Logs the user out by clearing everything.
   */
  logout(): void {
    // 5. Clear the in-memory token
    this.accessTokenSubject.next(null);
    
    // 6. Clear the token from localStorage
    localStorage.removeItem(this.REFRESH_KEY);
  }

  /**
   * Gets the access token from IN-MEMORY storage.
   */
  getToken(): string | null {
    return this.accessTokenSubject.getValue();
  }

  /**
   * This is the "Bouncer's" main method!
   * It checks if the IN-MEMORY token exists AND if it is not expired.
   */
  isAuthenticated(): boolean {
    const token = this.getToken(); // Gets token from our private variable

    if (!token) {
      return false; // No token at all
    }

    try {
      const decodedToken: DecodedToken = jwtDecode(token);
      
      // "exp" is in *seconds*, Date.now() is in *milliseconds*
      const isExpired = decodedToken.exp * 1000 < Date.now();
      
      return !isExpired; // True if the token is NOT expired

    } catch (error) {
      // The token is malformed or invalid
      console.error("Failed to decode token", error);
      return false;
    }
  }

  // --- 3. THIS IS THE NEW "SILENT REFRESH" METHOD ---
  /**
   * This method runs *once* when the app starts.
   * It checks for a refreshToken in localStorage and tries to get a 
   * new accessToken without the user doing anything.
   */
  silentRefresh(): Observable<any> {
    const refreshToken = localStorage.getItem(this.REFRESH_KEY);

    if (!refreshToken) {
      // No "membership card" found. We're not logged in.
      // of(null) just returns an empty, successful Observable.
      return of(null);
    }

    // "Membership card" found! Let's try to use it.
    const requestBody = { refreshToken: refreshToken };

    return this.http.post<any>(this.refreshUrl, requestBody).pipe(
      tap((response: any) => {
        // SUCCESS! Backend sent us a new accessToken.
        // We save it to our in-memory "safe".
        this.saveTokens(response.accessToken, response.refreshToken);
      }),
      catchError(() => {
        // FAILED! The refresh token was expired or invalid.
        // We log the user out completely.
        this.logout();
        return of(null); // Return an empty, successful Observable
      })
    );
  }

  // --- 4. THIS IS A NEW HELPER METHOD ---
  /**
   * A single, private method to save tokens.
   */
  private saveTokens(accessToken: string, refreshToken: string): void {
    // Save to in-memory
    this.accessTokenSubject.next(accessToken);
    // Save to localStorage
    localStorage.setItem(this.REFRESH_KEY, refreshToken);

    const decodedToken: UserProfile = jwtDecode(accessToken);
        this.currentUserSubject.next(decodedToken);
  }

  /**
   * A helper for our new Role Bouncer (Step 26).
   */
  hasRole(role: string): boolean {
    const user = this.currentUserValue;
    return !!user && user.role === role;
  }

  /**
   * This is our new "central" method for handling tokens.
   */
  private decodeAndStoreTokens(accessToken: string, refreshToken: string): void {
    try {
      // 7. Decode the *new* accessToken
      const decodedToken: UserProfile = jwtDecode(accessToken);
      
      // 8. Check if it's *really* expired (as a safety check)
      const isExpired = decodedToken.exp * 1000 < Date.now();
      if (isExpired) {
        this.logout(); // If it's already expired, just log out
        return;
      }
      
      // 9. IT'S A VALID, NEW TOKEN!
      // Put the user's profile data into our "in-memory box"
      this.currentUserSubject.next(decodedToken);
      
      // 10. Save the "membership card" to localStorage
      localStorage.setItem(this.REFRESH_KEY, refreshToken);
      
    } catch (error) {
      console.error("Failed to decode token", error);
      this.logout();
    }
  }

}