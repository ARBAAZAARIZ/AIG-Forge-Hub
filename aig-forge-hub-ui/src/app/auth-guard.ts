// This is the file: src/app/auth.guard.ts
import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { Auth } from './auth';
/**
 * This is our "Bouncer" function.
 * Angular will run this function *before* loading the protected route.
 */
export const authGuard: CanActivateFn = (route, state) => {

  // 2. We "inject" (get) the tools our bouncer needs:
  const authService = inject(Auth); // Our "Key Holder"

  const router = inject(Router);// The "Page Navigator"

  // 3. This is the main logic
  if(authService.isAuthenticated()){

    // --- LOGGED IN ---
    // The "isAuthenticated()" method (from Step 18) returned true.
    // The token exists and is not expired.
    return true;
    
  }else{

   // --- NOT LOGGED IN ---
    // The user has no valid token.

    // Log this to the console for debugging
    console.error("AuthGuard: Blocked! User is not authenticated.");

    // 4. Redirect the "mischievous user" back to the login page
    router.navigate(['']); // We navigate to '' (our login page route)

    return false; // "NO, you cannot see this page."
  }


};
