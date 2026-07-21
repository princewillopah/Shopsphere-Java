package com.shopsphere.admin;

import com.shopsphere.admin.dto.AdminStatsResponse;
import com.shopsphere.common.exception.BadRequestException;
import com.shopsphere.common.exception.ResourceNotFoundException;
import com.shopsphere.order.OrderRepository;
import com.shopsphere.product.ProductRepository;
import com.shopsphere.product.dto.ProductResponse;
import com.shopsphere.user.User;
import com.shopsphere.user.UserRepository;
import com.shopsphere.user.dto.UserResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class AdminService {

    private final UserRepository users;
    private final ProductRepository products;
    private final OrderRepository orders;

    public AdminService(UserRepository users, ProductRepository products, OrderRepository orders) {
        this.users = users;
        this.products = products;
        this.orders = orders;
    }

    @Transactional(readOnly = true)
    public AdminStatsResponse stats() {
        return new AdminStatsResponse(
                users.count(),
                products.count(),
                orders.count(),
                orders.sumTotalRevenue()
        );
    }

    @Transactional(readOnly = true)
    public List<UserResponse> listUsers() {
        return users.findAll().stream().map(UserResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> listProducts() {
        return products.findAll().stream().map(ProductResponse::from).toList();
    }

    @Transactional
    public void deleteUser(UUID currentUserId, UUID targetId) {
        User target = users.findById(targetId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (target.getId().equals(currentUserId)) {
            throw new BadRequestException("You cannot delete yourself");
        }
        if (target.isAdmin()) {
            throw new BadRequestException("Cannot delete another admin");
        }
        users.delete(target);
    }
}
