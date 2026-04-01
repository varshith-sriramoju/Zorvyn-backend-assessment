package com.finance.security;

import com.finance.entity.User;
import com.finance.exception.UnauthorizedException;
import com.finance.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class SecurityUtil {
    private final UserRepository userRepository;

    public SecurityUtil(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthorizedException("User not authenticated");
        }
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UnauthorizedException("User not found"));
    }

    public String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthorizedException("User not authenticated");
        }
        return authentication.getName();
    }

    public boolean hasRole(String roleName) {
        User user = getCurrentUser();
        return user.getRole().getName().equals(roleName);
    }

    public boolean isAdmin() {
        return hasRole("ADMIN");
    }

    public void checkAdminAccess() {
        if (!isAdmin()) {
            throw new UnauthorizedException("Admin access required");
        }
    }

    public void checkUserOwnership(User ownerUser) {
        User currentUser = getCurrentUser();
        if (!currentUser.getId().equals(ownerUser.getId()) && !isAdmin()) {
            throw new UnauthorizedException("You do not have permission to access this resource");
        }
    }
}
