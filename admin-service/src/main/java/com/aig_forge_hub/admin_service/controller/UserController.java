package com.aig_forge_hub.admin_service.controller;
import com.aig_forge_hub.admin_service.dto.CreateUserRequest;
import com.aig_forge_hub.admin_service.dto.UserResponse;
import com.aig_forge_hub.admin_service.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RequestMapping("/api/admin/users") // 1. This is our base URL
@RequiredArgsConstructor
@RestController
public class UserController {

    private final UserService userService;

    @PostMapping("/create")
    public ResponseEntity<UserResponse> createUser(
            // 2. This is the "envelope" from the Angular app
            @RequestBody CreateUserRequest request,
            // 3. THIS IS THE KEY: We read the "X-User-Role" header
            //    that the "Bouncer" (api-gateway) added for us.
            @RequestHeader("X-User-Role") String adminRole

    ){
        //  We pass both to our "Brain"
        UserResponse newUser=userService.createUser(request, adminRole);
        //  We send the response back to the Angular app
        return ResponseEntity.ok(newUser);
    }

    @GetMapping("all")
    public ResponseEntity<List<UserResponse>> getAllUsers(){
        return ResponseEntity.ok(userService.getAllUsers());
    }


    @PutMapping("/update/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long id,
            @RequestBody CreateUserRequest request,
            @RequestHeader("X-User-Role") String adminRole
    ) {
        System.out.println(request);
        return ResponseEntity.ok(userService.updateUser(id, request, adminRole));
    }


    @PutMapping("/toggle-status/{id}")
    public ResponseEntity<UserResponse> toggleUserStatus(
            @PathVariable Long id
            // We don't need the role, but this is still protected by
            // the gateway's "Bouncer"
    ) {
        return ResponseEntity.ok(userService.toggleUserStatus(id));
    }

}
