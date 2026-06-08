package com.lineage.security;

import com.lineage.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        var user =
                userRepository
                        .findByEmailIgnoreCase(username)
                        .orElseThrow(() -> new UsernameNotFoundException(username));
        return new UserPrincipal(user);
    }

    public UserPrincipal loadUserById(Long id) {
        var user =
                userRepository
                        .findById(id)
                        .orElseThrow(() -> new UsernameNotFoundException("id:" + id));
        return new UserPrincipal(user);
    }
}
