package com.gmail.merikbest2015.ecommerce.controller;

import com.gmail.merikbest2015.ecommerce.domain.Product;
import com.gmail.merikbest2015.ecommerce.domain.User;
import com.gmail.merikbest2015.ecommerce.dto.AuthenticationRequestDTO;
import com.gmail.merikbest2015.ecommerce.dto.PasswordResetDto;
import com.gmail.merikbest2015.ecommerce.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


@RestController
@RequestMapping("/api/v1/rest")
public class AuthenticationRestController {
    private static final Logger logger = LoggerFactory.getLogger(AuthenticationRestController.class);

    private final UserService userService;

    @Autowired
    public AuthenticationRestController(UserService userService) {
        this.userService = userService;
    }


    @PostMapping("/login")
    public ResponseEntity<?> authenticate(@RequestBody AuthenticationRequestDTO request) {
        logger.info("Login attempt for email: {}", request.getEmail());
        User user = userService.findByEmail(request.getEmail());
        if (user == null) {
            logger.warn("Login failed: email not found - {}", request.getEmail());
            return new ResponseEntity<>("Email not found", HttpStatus.FORBIDDEN);
        }
        if (!request.getPassword().equals(user.getPassword())) {
            logger.warn("Login failed: incorrect password for email - {}", request.getEmail());
            return new ResponseEntity<>("Incorrect password", HttpStatus.FORBIDDEN);
        }
        String userRole = user.getRoles().iterator().next().name();
        List<Product> ProductList = user.getProductList();
        Map<Object, Object> response = new HashMap<>();
        response.put("email", user.getEmail());
        response.put("userRole", userRole);
        response.put("ProductList", ProductList);
        logger.info("Login successful for email: {}", request.getEmail());
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping("/forgot")
    public ResponseEntity<?> forgotPassword(@RequestBody PasswordResetDto passwordReset) {
        logger.info("Password reset requested for email: {}", passwordReset.getEmail());
        boolean forgotPassword = userService.sendPasswordResetCode(passwordReset.getEmail());
        if (!forgotPassword) {
            logger.warn("Password reset failed: email not found - {}", passwordReset.getEmail());
            return new ResponseEntity<>("Email not found", HttpStatus.BAD_REQUEST);
        }
        logger.info("Password reset code sent to email: {}", passwordReset.getEmail());
        return new ResponseEntity<>("Reset password code is sent to your E-mail", HttpStatus.OK);
    }

    @GetMapping("/reset/{code}")
    public ResponseEntity<?> getPasswordResetCode(@PathVariable String code) {
        logger.info("Password reset code validation attempt: {}", code);
        User user = userService.findByPasswordResetCode(code);
        if (user == null) {
            logger.warn("Invalid password reset code: {}", code);
            return new ResponseEntity<>("Password reset code is invalid!", HttpStatus.BAD_REQUEST);
        }
        logger.info("Password reset code valid for user: {}", user.getEmail());
        return new ResponseEntity<>(user, HttpStatus.OK);
    }

    @PostMapping("/reset")
    public ResponseEntity<?> passwordReset(@RequestBody PasswordResetDto passwordReset) {
        logger.info("Password reset attempt for email: {}", passwordReset.getEmail());
        Map<String, String> errors = new HashMap<>();
        boolean isConfirmEmpty = StringUtils.isEmpty(passwordReset.getPassword2());
        boolean isPasswordDifferent = passwordReset.getPassword() != null &&
                !passwordReset.getPassword().equals(passwordReset.getPassword2());
        if (isConfirmEmpty) {
            logger.warn("Password reset failed: confirmation empty for email: {}", passwordReset.getEmail());
            errors.put("password2Error", "Password confirmation cannot be empty");
            return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
        }
        if (isPasswordDifferent) {
            logger.warn("Password reset failed: passwords do not match for email: {}", passwordReset.getEmail());
            errors.put("passwordError", "Passwords do not match");
            return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
        }
        userService.passwordReset(passwordReset);
        logger.info("Password reset successful for email: {}", passwordReset.getEmail());
        return new ResponseEntity<>("Password successfully changed!", HttpStatus.OK);
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request, HttpServletResponse response) {
        logger.info("Logout attempt");
        request.getSession().invalidate();
        logger.info("Logout successful");
        return new ResponseEntity<>("Logged out successfully", HttpStatus.OK);
    }
}