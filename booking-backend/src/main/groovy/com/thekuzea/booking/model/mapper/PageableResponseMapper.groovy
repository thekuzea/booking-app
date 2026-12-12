package com.thekuzea.booking.model.mapper

import org.springframework.data.domain.Page
import org.springframework.stereotype.Component

import com.thekuzea.booking.model.dto.PageableResponseDto

@Component
class PageableResponseMapper {

  <T> PageableResponseDto<T> toPageableResponseDto(final Page<T> page) {
    return PageableResponseDto<T>.builder()
        .offset(page.getPageable().getPageNumber())
        .size(page.getPageable().getPageSize())
        .totalItems(page.getTotalElements())
        .content(page.getContent())
        .build()
  }
}
