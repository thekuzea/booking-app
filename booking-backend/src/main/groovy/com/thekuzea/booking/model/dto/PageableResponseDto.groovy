package com.thekuzea.booking.model.dto

import groovy.transform.builder.Builder

@Builder
class PageableResponseDto<T> {

  int offset

  int size

  long totalItems

  List<T> content
}
