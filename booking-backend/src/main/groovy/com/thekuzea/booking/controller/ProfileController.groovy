package com.thekuzea.booking.controller

import groovy.transform.TupleConstructor
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

import com.thekuzea.booking.model.dto.RegistrationProfileDto
import com.thekuzea.booking.model.dto.RegistrationProfileResponseDto
import com.thekuzea.booking.model.entity.Profile
import com.thekuzea.booking.service.ProfileService

@RestController
@RequestMapping("/profiles")
@TupleConstructor(includeFields = true, defaults = false)
class ProfileController {

    private final ProfileService profileService

    @GetMapping("{username}")
    Profile getOne(@PathVariable("username") String username) {
        return profileService.getByUsername(username)
    }

    @GetMapping("")
    List<Profile> getAll() {
        return profileService.getAll()
    }

    @PostMapping("/registration")
    ResponseEntity<RegistrationProfileResponseDto> addProfile(@RequestBody @Validated RegistrationProfileDto registrationProfileDto) {
        RegistrationProfileResponseDto registeredProfile = profileService.register(registrationProfileDto)
        return ResponseEntity.status(HttpStatus.CREATED).body(registeredProfile)
    }

    @PutMapping(value = "{username}")
    ResponseEntity<?> updateProfile(@PathVariable("username") String username, @RequestBody Profile profile) {
        Profile currentProfile = profileService.update(username, profile)

        if (currentProfile == null) {
            return new ResponseEntity(new String("Unable to update profile with username " + username + ". It's not found."),
                    HttpStatus.NOT_FOUND)
        }

        return new ResponseEntity<Profile>(currentProfile, HttpStatus.OK)
    }

    @DeleteMapping(value = "{username}")
    ResponseEntity<?> deleteClient(@PathVariable("username") String username) {
        Profile currentProfile = profileService.delete(username)

        if (currentProfile == null) {
            return new ResponseEntity(new String("Unable to delete profile with username " + username + ". It's not found."),
                    HttpStatus.NOT_FOUND)
        }

        return new ResponseEntity<>(HttpStatus.OK)
    }
}
