package com.thekuzea.booking.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.convert.converter.Converter
import org.springframework.data.mongodb.core.convert.MongoCustomConversions

@Configuration
class MongoConfig {

  @Bean
  MongoCustomConversions mongoCustomConversions(final List<Converter<?, ?>> converters) {
    return new MongoCustomConversions(converters);
  }
}
