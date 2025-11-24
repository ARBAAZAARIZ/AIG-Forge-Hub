// This is the file: src/app/auth-token.interceptor.ts

import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Auth } from './auth'; // <-- 1. Use YOUR "Auth" class from "auth.ts"

/**
 * This is our "Interceptor" function.
 * It will run on *every* single HTTP request the app makes.
 */
export const authTokenInterceptor: HttpInterceptorFn = (req, next) => {
  
  // 2. Get our "Key Holder" (Auth) service
  const authService = inject(Auth);
  
  // 3. Get the "Key Card" (the accessToken) from in-memory
  const token = authService.getToken();

  // 4. Check if this is a "public" URL that doesn't need a token
  if (req.url.includes('/auth/login') || req.url.includes('/auth/refresh')) {
    // If it's a login or refresh request, send it
    // *without* a token.
    return next(req);
  }

  // 5. If it's NOT a public URL, and we *have* a token...
  if (token) {
    
    // 6. We "clone" the request (requests are unchangeable).
    const clonedReq = req.clone({
      setHeaders: {
        // 7. We add the all-important "Authorization" header
        Authorization: `Bearer ${token}`
      }
    });

    // 8. We send the *new, cloned* request on its way.
    return next(clonedReq);
  }

  // 9. If it's not a public URL and we have no token,
  //    just send the original request. (The "Bouncer" will block it).
  return next(req);
};