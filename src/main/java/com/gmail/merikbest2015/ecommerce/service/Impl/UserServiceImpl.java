package com.gmail.merikbest2015.ecommerce.service.Impl;

import com.gmail.merikbest2015.ecommerce.domain.Product;
import com.gmail.merikbest2015.ecommerce.domain.Review;
import com.gmail.merikbest2015.ecommerce.dto.PasswordResetDto;
import com.gmail.merikbest2015.ecommerce.repository.ProductRepository;
import com.gmail.merikbest2015.ecommerce.repository.ReviewRepository;
import com.gmail.merikbest2015.ecommerce.domain.Role;
import com.gmail.merikbest2015.ecommerce.domain.User;
import com.gmail.merikbest2015.ecommerce.repository.UserRepository;
import com.gmail.merikbest2015.ecommerce.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The service layer class implements the accessor methods of {@link User} objects
 * in the {@link UserService} interface database.
 * The class is marked with the @Service annotation - an annotation announcing that this class
 * is a service - a component of the service layer. Service is a subtype of @Component class.
 * Using this annotation will automatically search for service beans.
 *
 * @version 1.0
 * @see User
 * @see UserService
 * @see UserRepository
 * @see MailSender
 */
@Service("userDetailsServiceImpl")
public class UserServiceImpl implements UserService {
    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    /**
     * Implementation of the {@link UserRepository} interface
     * for working with users with a database.
     */
    private final UserRepository userRepository;

    // Doc
    private final ProductRepository ProductRepository;

    // Doc
    private final ReviewRepository reviewRepository;

    /**
     * Host name.
     */
    @Value("${hostname}")
    private String hostname;

    /**
     * Constructor for initializing the main variables of the user service.
     * The @Autowired annotation will allow Spring to automatically initialize objects.
     * @param userRepository  implementation of the {@link UserRepository} interface
     *                        for working with users with a database.
     * @param ProductRepository
     * @param reviewRepository
     */
    @Autowired
    public UserServiceImpl(UserRepository userRepository,
                           ProductRepository ProductRepository,
                           ReviewRepository reviewRepository) {
        this.userRepository = userRepository;
        this.ProductRepository = ProductRepository;
        this.reviewRepository = reviewRepository;
    }

    /**
     * Retrieves an User by its id.
     *
     * @param id must not be null.
     * @return User with the given id.
     */
    @Override
    public User getOne(Long id) {
        return userRepository.getOne(id);
    }

    /**
     * Returns the user with the same email as the value of the input parameter.
     *
     * @param email user name to return.
     * @return The {@link User} class object.
     */
    @Override
    public User findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    /**
     * Return list of all registered users.
     *
     * @return list of {@link User}.
     */
    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }

    /**
     * Returns the user with the same name as the value of the input parameter.
     *
     * @param username user name to return.
     * @return The {@link User} class object.
     */
    @Override
    public User findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    /**
     * Returns the user that has the same password reset code as the value of the input parameter.
     *
     * @param code password reset code.
     * @return The {@link User} class object.
     */
    @Override
    public User findByPasswordResetCode(String code){
        return userRepository.findByPasswordResetCode(code);
    }

    /**
     * Save user info.
     *
     * @param user user object to return.
     * @return The {@link User} class object which will be saved in the database.
     */
    @Override
    public User save(User user) {
        logger.info("Saving user: {}", user.getEmail());
        return userRepository.save(user);
    }

    /**
     * Save user in database and send activation code to user email.
     *
     * @param user user who has registered.
     * @return true if the user is not exists.
     */
    @Override
    public boolean addUser(User user) {
        logger.info("Attempting to add user: {}", user.getEmail());
        User userFromDb = userRepository.findByEmail(user.getEmail());
        if (userFromDb != null) {
            logger.warn("User already exists: {}", user.getEmail());
            return false;
        }

        user.setRoles(Collections.singleton(Role.USER));
        userRepository.save(user);

        logger.info("User added: {}", user.getEmail());
        return true;
    }

    /**
     * Send password reset code to user email.
     *
     * @param email users email.
     * @return true if user email is exists.
     */
    @Override
    public boolean sendPasswordResetCode(String email) {
        User user = userRepository.findByEmail(email);

        if (user == null) {
            return false;
        }

        user.setPasswordResetCode(UUID.randomUUID().toString());
        userRepository.save(user);

        // Email sending removed
        return true;
    }

    /**
     * Reset user password.
     *
     * @param passwordReset data transfer object with user email and password.
     */
    @Override
    public void passwordReset(PasswordResetDto passwordReset) {
        User user = userRepository.findByEmail(passwordReset.getEmail());
        // Store password as plain text
        user.setPassword(passwordReset.getPassword());
        user.setPasswordResetCode(null);

        userRepository.save(user);
    }

    /**
     * Save updated user with set of roles.
     *
     * @param username user name of registered user.
     * @param form     form of user roles.
     * @param user     user from the database.
     */
    @Override
    public void userSave(String username, Map<String, String> form, User user) {
        user.setUsername(username);
        Set<String> roles = Arrays.stream(Role.values())
                .map(Role::name)
                .collect(Collectors.toSet());

        user.getRoles().clear();

        for (String key : form.keySet()) {
            if (roles.contains(key)) {
                user.getRoles().add(Role.valueOf(key));
            }
        }
        userRepository.save(user);
    }

    /**
     * Save updated user profile with new password or email.
     *
     * @param user     user from the database.
     * @param password the user's password to be changed.
     * @param email    the user's email to be changed.
     */
    @Override
    public void updateProfile(User user, String password, String email) {
        logger.info("Updating profile for user: {}", user.getEmail());
        String userEmail = user.getEmail();

        boolean isEmailChanged = (email != null && !email.equals(userEmail)) ||
                (userEmail != null && !userEmail.equals(email));

        if (isEmailChanged) {
            user.setEmail(email);
            // Removed activation code logic
        }
        if (!StringUtils.isEmpty(password)) {
            // Store password as plain text
            user.setPassword(password);
        }

        userRepository.save(user);
        logger.info("Profile updated for user: {}", user.getEmail());
    }

    /**
     * Save Product review.
     *
     * @param review    review for current Product with author and message.
     * @param ProductId Product id in database.
     */
    @Override
    public void addReviewToProduct(Review review, Long ProductId) {
        logger.info("Adding review to ProductId: {} by author: {}", ProductId, review.getAuthor());
        Product Product = ProductRepository.getOne(ProductId);
        Review ProductReview = new Review();
        ProductReview.setAuthor(review.getAuthor());
        ProductReview.setMessage(review.getMessage());
        ProductReview.setDate(LocalDate.now());
        Product.getReviews().add(ProductReview);

        reviewRepository.save(ProductReview);
        logger.info("Review added to ProductId: {}", ProductId);
    }
}