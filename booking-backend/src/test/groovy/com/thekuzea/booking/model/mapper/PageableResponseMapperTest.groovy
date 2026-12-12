package com.thekuzea.booking.model.mapper

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

import com.thekuzea.booking.model.dto.PageableResponseDto

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertSame
import static org.mockito.Mockito.when

@ExtendWith(MockitoExtension)
class PageableResponseMapperTest {

  @Mock
  private Page<String> page

  @Mock
  private Pageable pageable

  @InjectMocks
  private PageableResponseMapper pageableResponseMapper

  @Test
  @DisplayName("""
    GIVEN: A page with content and paging metadata
    WHEN: Mapping it to a response
    THEN: Preserve its content
    AND: Map all paging values
    """)
  void toPageableResponseDtoMapsPagingMetadataAndContent() {
    final List<String> content = ["first", "second"]
    when(page.getPageable()).thenReturn(pageable)
    when(pageable.getPageNumber()).thenReturn(2)
    when(pageable.getPageSize()).thenReturn(5)
    when(page.getTotalElements()).thenReturn(12L)
    when(page.getContent()).thenReturn(content)

    final PageableResponseDto<String> result = pageableResponseMapper.toPageableResponseDto(page)

    assertEquals(2, result.getOffset())
    assertEquals(5, result.getSize())
    assertEquals(12L, result.getTotalItems())
    assertSame(content, result.getContent())
  }
}
