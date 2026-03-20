// AuthService.java
package com.rental.service;

import com.rental.dao.UserDAO;
import com.rental.exception.BusinessException;
import com.rental.exception.DatabaseException;
import com.rental.exception.EntityNotFoundException;
import com.rental.exception.ValidationException;
import com.rental.model.Admin;
import com.rental.model.Customer;
import com.rental.model.User;
import com.rental.util.Constants;
import com.rental.util.SecurityUtil;
import com.rental.util.ValidationUtil;

import java.util.List;

public class AuthService {
    private final UserDAO userDAO;

    public AuthService() {
        this.userDAO = new UserDAO();
    }

    public AuthService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public User login(String username, String password) {
        ValidationUtil.validateNotEmpty(username, "Username");
        ValidationUtil.validateNotEmpty(password, "Password");

        try {
            // First try to find user by username
            User user = userDAO.getUserByUsername(username);

            if (user == null) {
                throw new BusinessException("Invalid username or password");
            }

            // Verify password (hash or plain text for legacy)
            boolean valid = SecurityUtil.verifyPassword(password, user.getPassword())
                    || user.getPassword().equals(password);

            if (!valid) {
                throw new BusinessException("Invalid username or password");
            }
            return user;
        } catch (DatabaseException e) {
            throw new BusinessException("Login failed: " + e.getMessage(), e);
        }
    }

    public Customer registerCustomer(String username, String password, String email, String fullName, String phone) {
        validateRegistrationData(username, password, email, fullName);

        try {
            if (userDAO.usernameExists(username)) {
                throw new BusinessException("Username already exists");
            }

            if (userDAO.emailExists(email)) {
                throw new BusinessException("Email already exists");
            }

            String hashedPassword = SecurityUtil.hashPassword(password);
            Customer customer = new Customer(username, hashedPassword, email, fullName, phone);
            boolean success = userDAO.createUser(customer);
            if (!success) {
                throw new BusinessException("Failed to register customer");
            }
            return customer;
        } catch (DatabaseException e) {
            throw new BusinessException("Registration failed: " + e.getMessage(), e);
        }
    }

    public Admin registerAdmin(String username, String password, String email, String fullName, String phone) {
        validateRegistrationData(username, password, email, fullName);

        try {
            if (userDAO.usernameExists(username)) {
                throw new BusinessException("Username already exists");
            }

            if (userDAO.emailExists(email)) {
                throw new BusinessException("Email already exists");
            }

            String hashedPassword = SecurityUtil.hashPassword(password);
            Admin admin = new Admin(username, hashedPassword, email, fullName, phone);
            boolean success = userDAO.createUser(admin);
            if (!success) {
                throw new BusinessException("Failed to register admin");
            }
            return admin;
        } catch (DatabaseException e) {
            throw new BusinessException("Registration failed: " + e.getMessage(), e);
        }
    }

    public User getUserById(int userId) {
        ValidationUtil.validatePositive(userId, "User ID");
        try {
            return userDAO.getUserById(userId);
        } catch (EntityNotFoundException e) {
            throw e;
        } catch (DatabaseException e) {
            throw new BusinessException("Failed to get user: " + e.getMessage(), e);
        }
    }

    public User getUserByUsername(String username) {
        ValidationUtil.validateNotEmpty(username, "Username");
        try {
            return userDAO.getUserByUsername(username);
        } catch (DatabaseException e) {
            throw new BusinessException("Failed to get user: " + e.getMessage(), e);
        }
    }

    public User getUserByEmail(String email) {
        ValidationUtil.validateEmail(email);
        try {
            return userDAO.getUserByEmail(email);
        } catch (DatabaseException e) {
            throw new BusinessException("Failed to get user: " + e.getMessage(), e);
        }
    }

    public List<User> getAllUsers() {
        try {
            return userDAO.getAllUsers();
        } catch (DatabaseException e) {
            throw new BusinessException("Failed to get users: " + e.getMessage(), e);
        }
    }

    public List<User> getUsersByRole(String role) {
        ValidationUtil.validateNotEmpty(role, "Role");
        if (!Constants.UserRole.ADMIN.equals(role) && !Constants.UserRole.CUSTOMER.equals(role)) {
            throw new ValidationException("Invalid role. Must be ADMIN or CUSTOMER");
        }
        try {
            return userDAO.getUsersByRole(role);
        } catch (DatabaseException e) {
            throw new BusinessException("Failed to get users by role: " + e.getMessage(), e);
        }
    }

    public boolean updateUser(User user) {
        ValidationUtil.validateNotNull(user, "User");
        ValidationUtil.validatePositive(user.getUserId(), "User ID");

        try {
            User existingUser = userDAO.getUserById(user.getUserId());

            if (!existingUser.getUsername().equals(user.getUsername()) && userDAO.usernameExists(user.getUsername())) {
                throw new BusinessException("Username already exists");
            }

            if (!existingUser.getEmail().equals(user.getEmail()) && userDAO.emailExists(user.getEmail())) {
                throw new BusinessException("Email already exists");
            }

            return userDAO.updateUser(user);
        } catch (EntityNotFoundException e) {
            throw new BusinessException("User not found", e);
        } catch (DatabaseException e) {
            throw new BusinessException("Failed to update user: " + e.getMessage(), e);
        }
    }

    public boolean deleteUser(int userId) {
        ValidationUtil.validatePositive(userId, "User ID");
        try {
            return userDAO.deleteUser(userId);
        } catch (DatabaseException e) {
            throw new BusinessException("Failed to delete user: " + e.getMessage(), e);
        }
    }

    public boolean changePassword(int userId, String oldPassword, String newPassword) {
        ValidationUtil.validatePositive(userId, "User ID");
        ValidationUtil.validateNotEmpty(oldPassword, "Old password");
        ValidationUtil.validatePassword(newPassword);

        try {
            User user = userDAO.getUserById(userId);

            if (!SecurityUtil.verifyPassword(oldPassword, user.getPassword())
                    && !user.getPassword().equals(oldPassword)) {
                throw new BusinessException("Old password is incorrect");
            }

            user.setPassword(SecurityUtil.hashPassword(newPassword));
            return userDAO.updateUser(user);
        } catch (EntityNotFoundException e) {
            throw new BusinessException("User not found", e);
        } catch (DatabaseException e) {
            throw new BusinessException("Failed to change password: " + e.getMessage(), e);
        }
    }

    private void validateRegistrationData(String username, String password, String email, String fullName) {
        ValidationUtil.validateUsername(username);
        ValidationUtil.validatePassword(password);
        ValidationUtil.validateEmail(email);
        ValidationUtil.validateNotEmpty(fullName, "Full name");
    }
}
