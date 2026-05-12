package com.vehicle_rental_system.rental.security;

import com.vehicle_rental_system.rental.model.User;
import com.vehicle_rental_system.rental.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // 🔍 Email se user dhundho database mein
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User nahi mila with email: " + email));

        // 🎭 Spring Security ke liye authority (role) create karo
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority(user.getRole().getRoleCode());

        // 📦 UserDetails object return karo (Spring Security samajh jayega)
        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                Collections.singletonList(authority)  // Single role for now
        );
    }
}