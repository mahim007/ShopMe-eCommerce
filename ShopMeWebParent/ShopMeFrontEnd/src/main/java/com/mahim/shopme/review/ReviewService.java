package com.mahim.shopme.review;

import com.mahim.shopme.common.entity.Customer;
import com.mahim.shopme.common.entity.Review;
import com.mahim.shopme.common.enums.OrderStatus;
import com.mahim.shopme.common.exception.ReviewNotFoundException;
import com.mahim.shopme.order.OrderDetailsRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class ReviewService {
    public static final int REVIEWS_PER_PAGE = 10;
    private final ReviewRepository reviewRepository;
    private final OrderDetailsRepository orderDetailsRepository;

    public ReviewService(ReviewRepository reviewRepository, OrderDetailsRepository orderDetailsRepository) {
        this.reviewRepository = reviewRepository;
        this.orderDetailsRepository = orderDetailsRepository;
    }

    public Review getReviewByProductAndCustomerEmail(Integer productId, String customerEmail) {
        Optional<Review> reviewOpt = reviewRepository.findByProductIdAndCustomerEmail(productId, customerEmail);
        return reviewOpt.orElse(null);
    }

    public List<Review> getReviewsByProductId(Integer productId) {
        return reviewRepository.findByProductId(productId);

    }

    public List<Review> getReviewsByCustomerEmail(String customerEmail) {
        return reviewRepository.getReviewsByCustomerEmail(customerEmail);
    }

    public Page<Review> listReviewsForCustomerByPage(String customerEmail, int pageNum, String sortField, String sortDir, String keyword) {
        Sort sort = Sort.by(sortField);
        sort = sortDir.equals("asc") ? sort.ascending() : sort.descending();
        Pageable pageRequest = PageRequest.of(pageNum - 1, REVIEWS_PER_PAGE, sort);

        return reviewRepository.searchAllReviews(keyword, customerEmail, pageRequest);
    }

    @Transactional
    public Review save(Review review) {
        review.setReviewTime(new Date());
        Review saved = reviewRepository.save(review);
        updateReviewCountAndRatingAvg(review.getProduct().getId());
        return saved;
    }

    public Review getReviewById(Integer id) {
        return findById(id);
    }

    public Review findById(Integer id) {
        Optional<Review> reviewOptional = reviewRepository.findById(id);
        if (reviewOptional.isEmpty()) throw new ReviewNotFoundException("Review with id: " + id + " not found.");
        return reviewOptional.get();
    }

    public boolean didCustomerReviewProduct(Customer customer, Integer productId) {
        Long count = reviewRepository.countByCustomerAndProductId(customer.getId(), productId);
        return count > 0;
    }

    public boolean canCustomerReviewProduct(Customer customer, Integer productId) {
        Long count = orderDetailsRepository.countByProductAndCustomerAndOrderStatus(productId, customer.getId(), OrderStatus.DELIVERED);
        return count > 0;
    }

    public void updateReviewCountAndRatingAvg(Integer productId) {
        reviewRepository.updateReviewCountAndAverageRating(productId);
    }
}
