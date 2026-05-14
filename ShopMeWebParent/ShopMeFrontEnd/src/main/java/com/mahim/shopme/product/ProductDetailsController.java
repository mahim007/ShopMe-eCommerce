package com.mahim.shopme.product;

import com.mahim.shopme.category.CategoryService;
import com.mahim.shopme.common.entity.Category;
import com.mahim.shopme.common.entity.Customer;
import com.mahim.shopme.common.entity.Product;
import com.mahim.shopme.common.entity.Review;
import com.mahim.shopme.common.exception.CustomerNotFoundException;
import com.mahim.shopme.common.exception.ProductNotFoundException;
import com.mahim.shopme.customer.CustomerService;
import com.mahim.shopme.review.ReviewService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@Controller
@RequestMapping("/p")
public class ProductDetailsController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final ReviewService reviewService;
    private final CustomerService customerService;

    public ProductDetailsController(ProductService productService, CategoryService categoryService,
                                    ReviewService reviewService, CustomerService customerService) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.reviewService = reviewService;
        this.customerService = customerService;
    }

    @GetMapping("/{product_alias}")
    public String viewProductDetails(@PathVariable(name = "product_alias") String alias, HttpServletRequest request, Model model) {
        try {
            var customerOpt = customerService.getCustomer(request);
            Product product = productService.getProduct(alias);
            List<Category> categoryParents = categoryService.getCategoryParents(product.getCategory());
            List<Review> reviews = reviewService.getReviewsByProductId(product.getId())
                    .stream()
                    .limit(3)
                    .toList();

            if (customerOpt.isPresent()) {
                var customer = customerOpt.get();
                boolean reviewed = reviewService.didCustomerReviewProduct(customer, product.getId());
                boolean canReview = reviewService.canCustomerReviewProduct(customer, product.getId());

                model.addAttribute("reviewed", reviewed);
                model.addAttribute("canReview", canReview);
            } else {
                model.addAttribute("reviewed", false);
                model.addAttribute("canReview", false);
            }



            model.addAttribute("pageTitle", product.getShortName());
            model.addAttribute("product", product);
            model.addAttribute("listCategoryParents", categoryParents);
            model.addAttribute("reviews", reviews);


            return "product/product_details";
        } catch (ProductNotFoundException | CustomerNotFoundException e) {
            return "error";
        }
    }
}
