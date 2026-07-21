package com.shopsphere.admin;

import com.shopsphere.admin.dto.AdminStatsResponse;
import com.shopsphere.product.dto.ProductResponse;
import com.shopsphere.security.UserPrincipal;
import com.shopsphere.user.dto.UserResponse;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/stats")
    public AdminStatsResponse stats() {
        return adminService.stats();
    }

    @GetMapping("/users")
    public List<UserResponse> users() {
        return adminService.listUsers();
    }

    @GetMapping("/products")
    public List<ProductResponse> products() {
        return adminService.listProducts();
    }

    @DeleteMapping("/users/{id}")
    public Map<String, String> deleteUser(@AuthenticationPrincipal UserPrincipal principal,
                                          @PathVariable UUID id) {
        adminService.deleteUser(principal.getId(), id);
        return Map.of("message", "User deleted successfully");
    }
}
