package com.shopsphere.review;

import com.shopsphere.common.exception.BadRequestException;
import com.shopsphere.common.exception.ResourceNotFoundException;
import com.shopsphere.product.Product;
import com.shopsphere.product.ProductRepository;
import com.shopsphere.review.dto.CreateReviewRequest;
import com.shopsphere.review.dto.ReviewResponse;
import com.shopsphere.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ReviewService {

    private final ReviewRepository reviews;
    private final ProductRepository products;

    public ReviewService(ReviewRepository reviews, ProductRepository products) {
        this.reviews = reviews;
        this.products = products;
    }

    @Transactional
    public ReviewResponse create(User user, UUID productId, CreateReviewRequest request) {
        Product product = products.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        if (reviews.existsByProductIdAndUserId(productId, user.getId())) {
            throw new BadRequestException("You already reviewed this product");
        }
        Review review = Review.builder()
                .user(user)
                .product(product)
                .rating(request.rating())
                .comment(request.comment())
                .build();
        reviews.save(review);

        // Recompute the product's aggregate rating.
        List<Review> productReviews = reviews.findByProductId(productId);
        double average = productReviews.stream().mapToInt(Review::getRating).average().orElse(0);
        product.setRating(average);
        product.setNumReviews(productReviews.size());
        products.save(product);

        return ReviewResponse.from(review);
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> listForProduct(UUID productId) {
        return reviews.findByProductIdOrderByCreatedAtDesc(productId)
                .stream()
                .map(ReviewResponse::from)
                .toList();
    }
}
