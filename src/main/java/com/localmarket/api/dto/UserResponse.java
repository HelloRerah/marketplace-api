
package com.localmarket.api.dto;

import com.localmarket.api.domain.Role;
import com.localmarket.api.domain.User;
import java.time.LocalDateTime;

/**
 *
 * @author rerah
 */
public record UserResponse(
        
        Long id, 
        String fullName,
        String email,
        String phone,
        boolean phoneVerified,
        Role role,
        String city,
        LocalDateTime createdAt
        
        ) {
        
        public static UserResponse from(User user){
            return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.isPhoneVerified(),
                user.getRole(),
                user.getCity(),
                user.getCreatedAt()
            );
        }
        
}
