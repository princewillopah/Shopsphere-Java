package com.shopsphere.config;

import com.shopsphere.product.Product;
import com.shopsphere.product.ProductRepository;
import com.shopsphere.user.Role;
import com.shopsphere.user.User;
import com.shopsphere.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Idempotent bootstrap data. Runs on startup when {@code app.seed.enabled=true}:
 * creates an admin user (only if no users exist and a password is provided) and
 * a few sample products (only if none exist).
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository users;
    private final ProductRepository products;
    private final PasswordEncoder passwordEncoder;
    private final AppProperties props;

    public DataSeeder(UserRepository users, ProductRepository products,
                      PasswordEncoder passwordEncoder, AppProperties props) {
        this.users = users;
        this.products = products;
        this.passwordEncoder = passwordEncoder;
        this.props = props;
    }

    @Override
    public void run(String... args) {
        if (!props.seed().enabled()) {
            return;
        }
        seedAdmin();
        seedProducts();
    }

    private void seedAdmin() {
        if (users.count() > 0) {
            return;
        }
        String password = props.seed().adminPassword();
        if (password == null || password.isBlank()) {
            log.warn("Seeding enabled but SEED_ADMIN_PASSWORD is blank — skipping admin creation.");
            return;
        }
        User admin = User.builder()
                .name(props.seed().adminName())
                .email(props.seed().adminEmail())
                .password(passwordEncoder.encode(password))
                .role(Role.ADMIN)
                .build();
        users.save(admin);
        log.info("Seeded admin user: {}", props.seed().adminEmail());
    }

    private void seedProducts() {
        if (products.count() > 0) {
            return;
        }
        String placeholder = props.storage().placeholderUrl();
        products.saveAll(List.of(
                Product.builder()
                        .name("iPhone 15").description("Latest Apple smartphone")
                        .price(new BigDecimal("999.00")).category("Electronics")
                        .image(placeholder).stock(50).build(),
                Product.builder()
                        .name("Samsung Galaxy S24").description("Powerful Android flagship")
                        .price(new BigDecimal("899.00")).category("Electronics")
                        .image(placeholder).stock(30).build(),
                Product.builder()
                        .name("Blue T-Shirt").description("Comfortable cotton t-shirt")
                        .price(new BigDecimal("29.99")).category("Clothing")
                        .image(placeholder).stock(100).build()
        ));
        log.info("Seeded 3 sample products");
    }
}
