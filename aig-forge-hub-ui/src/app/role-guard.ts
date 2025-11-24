// This is the file: src/app/role-guard.ts

import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { Auth } from './auth'; // Use your class name 'Auth'

/**
 * This is our "Role Bouncer" function.
 * It will check if the user's role is *included* in the list of expected roles.
 */
export const roleGuard: CanActivateFn = (route, state) => {

  const authService = inject(Auth); 
  const router = inject(Router);

  // 1. THIS IS THE CHANGE:
  //    We now read "expectedRoles" (plural) which will be an ARRAY.
  const expectedRoles = route.data['expectedRoles'] as Array<string>;

  if (!expectedRoles || expectedRoles.length === 0) {
    // Safety check.
    console.error("RoleGuard: No 'expectedRoles' array defined for this route.");
    router.navigate(['']);
    return false;
  }

  // 2. Get the user's *actual* role
  const currentUser = authService.currentUserValue;

  // 3. THIS IS THE NEW LOGIC:
  //    We check if the user's role is *INCLUDED* in the array.
  if (!currentUser || !expectedRoles.includes(currentUser.role)) {

    // --- WRONG ROLE or NOT LOGGED IN ---
    console.error(`RoleGuard: Blocked! User role (${currentUser?.role}) is not in the required list (${expectedRoles.join(', ')}).`);
    router.navigate(['']);
    return false;

  } else {

    // --- CORRECT ROLE ---
    // The user's role was found in the list.
    return true; // "OK, you can see the page."
  }
};