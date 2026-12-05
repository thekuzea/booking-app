package com.thekuzea.booking.service

import com.thekuzea.booking.model.entity.Plane

interface PlaneService {

    List<Plane> getAll()

    Plane getById(String id)

    Plane getByName(String name)

    Plane save(Plane plane)

    Plane update(String id, Plane plane)

    Plane delete(String id)

}