
package com.example.secureaccess.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/test/citizen")
    public String citizenAccess() {
        return "Welcome Citizen! JWT authentication successful.";
    }

    @GetMapping("/test/admin")
    public String adminAccess() {
        return "Welcome Admin! JWT authentication successful.";
    }

    @GetMapping("/test/protected")
    public String protectedAccess() {
        return "Access granted! Valid JWT token detected.";
    }
}
