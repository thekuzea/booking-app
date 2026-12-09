package com.thekuzea.booking.config.covert

import java.time.ZonedDateTime

import org.bson.Document
import org.springframework.core.convert.converter.Converter
import org.springframework.data.convert.WritingConverter
import org.springframework.stereotype.Component

@Component
@WritingConverter
class ZonedDateTimeWriteConverter implements Converter<ZonedDateTime, Document> {

  @Override
  Document convert(final ZonedDateTime source) {
    return new Document("instant", Date.from(source.toInstant()))
        .append("zone", source.getZone().getId())
  }
}
