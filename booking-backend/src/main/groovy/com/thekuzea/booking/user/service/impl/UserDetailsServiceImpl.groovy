package com.thekuzea.booking.user.service.impl

import groovy.transform.TupleConstructor
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

import com.thekuzea.booking.user.model.constant.DefaultProfileConstants
import com.thekuzea.booking.user.model.entity.Profile
import com.thekuzea.booking.user.repository.ProfileRepository

@Service
@Transactional(readOnly = true)
@TupleConstructor(includeFields = true, defaults = false)
class UserDetailsServiceImpl implements UserDetailsService {

  private final ProfileRepository profileRepository

  @Override
  UserDetails loadUserByUsername(final String username) throws UsernameNotFoundException {
    final Profile profile = profileRepository.findById(username)
        .orElseThrow(() -> new UsernameNotFoundException("Invalid username or password."))

    final Set<GrantedAuthority> grantedAuthorities = new HashSet<>()
    final String role = profile.getRole() ?: DefaultProfileConstants.DEFAULT_PROFILE_ROLE
    grantedAuthorities.add(new SimpleGrantedAuthority(role))

    return new User(profile.getUsername(), profile.getPassword(), grantedAuthorities)
  }
}
