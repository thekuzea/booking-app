package com.thekuzea.booking.service

import com.thekuzea.booking.model.entity.Plane

interface PlaneService {

  List<Plane> getAll()

  Plane save(Plane plane)
}
