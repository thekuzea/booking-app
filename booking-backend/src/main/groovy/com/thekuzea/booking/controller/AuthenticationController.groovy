package com.thekuzea.booking.controller

import com.thekuzea.booking.config.JwtTokenUtil
import com.thekuzea.booking.model.entity.AuthToken
import com.thekuzea.booking.model.entity.LoginUser
import com.thekuzea.booking.model.entity.Profile
import com.thekuzea.booking.repository.ProfileRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.security.core.AuthenticationException
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/token")
class AuthenticationController {

    @Autowired
    AuthenticationManager authenticationManager

    @Autowired
    JwtTokenUtil jwtTokenUtil

    @Autowired
    ProfileRepository profileRepository

    @GetMapping(value = "/generate-token")
    ResponseEntity<?> check() {
        return ResponseEntity.ok("Access - yes")
    }

    @PostMapping(value = "/generate-token")
    ResponseEntity<?> register(@RequestBody LoginUser loginUser) throws AuthenticationException {

        final Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginUser.getUsername(),
                        loginUser.getPassword()
                )
        )

        SecurityContextHolder.getContext().setAuthentication(authentication)

        final Profile profile = profileRepository.findById(loginUser.getUsername()).get()
        final String token = jwtTokenUtil.generateToken(profile)

        return ResponseEntity.ok(new AuthToken(token))
    }

}
