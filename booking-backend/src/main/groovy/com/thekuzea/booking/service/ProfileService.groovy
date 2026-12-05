package com.thekuzea.booking.service

import com.thekuzea.booking.model.entity.Profile

interface ProfileService {

    Profile getByUsername(String username)

    List<Profile> getAll()

    Profile save(Profile profile)

    Profile update(String username, Profile profile)

    Profile delete (String username)

}
