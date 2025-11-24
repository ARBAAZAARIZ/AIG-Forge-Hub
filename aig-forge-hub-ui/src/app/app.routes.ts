// This is the file: src/app/app.routes.ts

import { Routes } from '@angular/router';

import { Layout } from './layout/layout';
import { authGuard } from './auth-guard';
import { AdminDashboard } from './admin/admin-dashboard/admin-dashboard';
import { roleGuard } from './role-guard';
import { VendorDashboard } from './vendor/vendor-dashboard/vendor-dashboard';
import { Login } from './login/login';
import { UserManagement } from './user-management/user-management';
import { RfqManagement } from './rfq-management/rfq-management';
import { LiveBids } from './live-bids/live-bids';
import { RfqDetails } from './rfq-details/rfq-details';
import { VendorBidDetails } from './vendor-bid-details/vendor-bid-details';





export const routes: Routes = [
  
  // --- PUBLIC ROUTE ---
  // This is the login page. It has no guard.
  { 
    path: '', 
    component: Login
  },

  // --- PROTECTED ROUTES (THE "APP") ---
  // This is the parent route for our main "Layout" (Sidenav + Header).
  {
    path: '', // It "shares" the root path
    component: Layout,
    canActivate: [ authGuard ], // 1. We check: Are you logged in?
    
    // These "children" are the "dynamic pages" that will
    // load inside the <router-outlet> of the LayoutComponent.
    children: [
      
      // 2. The Admin Dashboard
      { 
        path: 'admin-dashboard', 
        component: AdminDashboard,
        canActivate: [ roleGuard ], // 3. We check: Are you an Admin?
        data: { expectedRoles: ['ROLE_ADMIN', 'ROLE_SUB_ADMIN'] } // 4. We tell the guard what to look for
      },
      { 
        path: 'live-bids', 
        component: LiveBids,
        canActivate: [ roleGuard ],
        data: { expectedRoles: ['ROLE_VENDOR'] } 
      },

      // 5. The Vendor Dashboard
      { 
        path: 'vendor-dashboard', 
        component: VendorDashboard,
        canActivate: [ roleGuard ], // 6. We check: Are you a Vendor?
        data: { expectedRoles: ['ROLE_VENDOR'] } // 7. We tell the guard what to look for
      },
      {
        path:'users',
        component: UserManagement,
        canActivate:[roleGuard],
        data: { expectedRoles: ['ROLE_ADMIN', 'ROLE_SUB_ADMIN'] } // Only ADMINS can see this page
      },
      {
        path: 'rfqs', // This matches our Sidenav link
        component: RfqManagement,
        canActivate: [ roleGuard ],
        // Both Admins and Sub-Admins can manage RFQs
        data: { expectedRoles: ['ROLE_ADMIN', 'ROLE_SUB_ADMIN'] }
      },
      
      // --- NEW ROUTE ---
      {
        path: 'rfq/:id', // We pass the ID in the URL
        component: RfqDetails,
        canActivate: [ roleGuard ],
        data: { expectedRoles: ['ROLE_ADMIN', 'ROLE_SUB_ADMIN'] }
      },
      {
        path: 'vendor/bid-details/:rfqId', // We pass the RFQ ID
        component: VendorBidDetails,
        canActivate: [ roleGuard ],
        data: { expectedRoles: ['ROLE_VENDOR'] }
      },

      // 8. A "default" page. If a logged-in user just goes to "/",
      //    we'll send them to the login page to be redirected.
      //    (The login page logic will handle this).
      { path: '', redirectTo: '/', pathMatch: 'full' }
    ]
  },

  // --- FALLBACK ROUTE ---
  // This will redirect any other path back to the login page.
  { path: '**', redirectTo: '' } 
];