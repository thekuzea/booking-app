package com.thekuzea.booking.config.covert

import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

import org.bson.Document
import org.springframework.core.convert.converter.Converter
import org.springframework.data.convert.ReadingConverter
import org.springframework.stereotype.Component

@Component
@ReadingConverter
class ZonedDateTimeReadConverter implements Converter<Document, ZonedDateTime> {

  @Override
  ZonedDateTime convert(final Document source) {
    final Instant instant = source.getDate("instant").toInstant()
    final ZoneId zone = ZoneId.of(source.getString("zone"))
    return ZonedDateTime.ofInstant(instant, zone)
  }
}
