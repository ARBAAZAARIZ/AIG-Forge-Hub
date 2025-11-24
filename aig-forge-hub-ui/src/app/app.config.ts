import { APP_INITIALIZER, ApplicationConfig, importProvidersFrom, provideBrowserGlobalErrorListeners, provideZoneChangeDetection } from '@angular/core';
import { provideRouter } from '@angular/router';

import { routes } from './app.routes';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { Auth } from './auth';
import { Observable } from 'rxjs';
import { authTokenInterceptor } from './auth-token-interceptor';

function initializeAuth(authService:Auth):()=> Observable<any>{
  return ()=>  authService.silentRefresh();
}

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideZoneChangeDetection({ eventCoalescing: true }),
    provideRouter(routes),
    // This "provides" the client *and* "registers" our interceptor.
    provideHttpClient(withInterceptors([
      authTokenInterceptor
    ])),
    importProvidersFrom(),
    {
      provide: APP_INITIALIZER,
      useFactory: initializeAuth,
      deps:[Auth],
      multi: true
    }
  ]
};
