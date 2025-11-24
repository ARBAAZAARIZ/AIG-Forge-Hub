package com.aig_forge_hub.admin_service.service;

import com.aig_forge_hub.admin_service.client.AuthServiceClient;
import com.aig_forge_hub.admin_service.dto.CreateUserRequest;
import com.aig_forge_hub.admin_service.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;


@RequiredArgsConstructor
@Service
public class UserService {

    //  Inject our "Remote Control"
    private final AuthServiceClient authServiceClient;

    /**
     * This is the main logic for creating a new user.
     * It checks the *admin's role* before proceeding.
     */

    public UserResponse createUser(CreateUserRequest request,String adminRole){
        // "sub-admins will create venders and subadmins not the admins"
        if (adminRole.equals("ROLE_SUB_ADMIN") && request.getRole().equals("ROLE_ADMIN")) {
            // A Sub-Admin is trying to create a full Admin. Block it!
            throw new RuntimeException("Access Denied: Sub-Admins cannot create full Admin users.");
        }

        //  If the logic passes, call the "Remote Control"
        //    to tell the auth-service to create the user.
        ResponseEntity<UserResponse> responseEntity=authServiceClient.internalRegister(request);
        //  Return the new user's data (which came from the auth-service)
        return responseEntity.getBody();
    }

    public List<UserResponse>   getAllUsers(){
        return authServiceClient.getAllUsers().getBody();
    }

    public UserResponse updateUser(Long id, CreateUserRequest request, String adminRole) {

        // 1.  BUSINESS LOGIC: A Sub-Admin cannot edit a full Admin
        if (adminRole.equals("ROLE_SUB_ADMIN") && request.getRole().equals("ROLE_ADMIN")) {
            throw new RuntimeException("Access Denied: Sub-Admins cannot edit full Admin users.");
        }

        // 2. Call the "Remote Control"
        return authServiceClient.updateUser(id, request).getBody();
    }


    public UserResponse toggleUserStatus(Long id) {
        // Just pass the call through
        return authServiceClient.toggleUserStatus(id).getBody();
    }



}
