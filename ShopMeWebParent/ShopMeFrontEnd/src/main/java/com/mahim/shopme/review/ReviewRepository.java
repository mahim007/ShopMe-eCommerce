package com.mahim.shopme.review;

import com.mahim.shopme.common.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends PagingAndSortingRepository<Review, Integer> {

    @Query("select r from Review r where r.product.id = :productId and r.customer.id = :customerEmail")
    Optional<Review> findByProductIdAndCustomerEmail(Integer productId, String customerEmail);

    @Query("select r from Review r where r.product.id = :productId order by r.reviewTime desc")
    List<Review> findByProductId(Integer productId);

    @Query("select r from Review r where r.customer.email = :customerEmail")
    List<Review> getReviewsByCustomerEmail(String customerEmail);

    @Query("select r from Review r where concat(r.comment, ' ', r.headline, ' ', r.product.name) like %:keyword%" +
            " and r.customer.email like %:customerEmail%")
    Page<Review> searchAllReviews(String keyword, String customerEmail, Pageable pageable);

    @Query("select r from Review r where r.product.alias = :alias")
    Page<Review> findAllByProductId(String alias, Pageable pageRequest);

    @Query("select count(r) from Review r where r.customer.id = :customerId and r.product.id = :productId")
    Long countByCustomerAndProductId(Integer customerId, Integer productId);

    @Modifying
    @Query("UPDATE Product p SET p.reviewCount = COALESCE((SELECT COUNT (r.id) FROM Review r WHERE r.product.id = :productId), 0) , " +
            "p.averageRating = COALESCE((SELECT AVG(r.rating) FROM Review r WHERE r.product.id = :productId), 0.0) " +
            "WHERE p.id = :productId")
    void updateReviewCountAndAverageRating(Integer productId);
}
