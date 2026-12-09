package com.thekuzea.booking.config

import org.modelmapper.ModelMapper
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class MapperConfig {

  @Bean
  ModelMapper modelMapper() {
    return new ModelMapper()
  }
}
