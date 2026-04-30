package com.location.event.security;

import com.location.event.entity.User;
import com.location.event.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        return new CustomUserDetails(user);
    }
    
    public static class CustomUserDetails extends org.springframework.security.core.userdetails.User {
        private final String name;
        private final String photo;
        
        public CustomUserDetails(User user) {
            super(user.getEmail(), user.getPassword(), 
                  Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole())));
            this.name = user.getName();
            this.photo = user.getPhoto();
        }
        
        public String getName() {
            return name;
        }
        
        public String getPhoto() {
            return photo;
        }
    }
}