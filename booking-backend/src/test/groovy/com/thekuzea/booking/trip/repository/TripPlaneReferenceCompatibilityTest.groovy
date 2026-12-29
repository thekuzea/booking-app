package com.thekuzea.booking.trip.repository

import org.bson.Document
import org.bson.types.ObjectId
import org.junit.jupiter.api.Test
import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.convert.MappingMongoConverter
import org.springframework.data.mongodb.core.convert.MongoCustomConversions
import org.springframework.data.mongodb.core.convert.NoOpDbRefResolver
import org.springframework.data.mongodb.core.mapping.DocumentReference
import org.springframework.data.mongodb.core.mapping.MongoMappingContext

import com.thekuzea.booking.plane.model.entity.Plane
import com.thekuzea.booking.trip.model.entity.Trip

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertInstanceOf

class TripPlaneReferenceCompatibilityTest {

  private static final String PLANE_ID = "507f1f77bcf86cd799439011"

  @Test
  void tripPlaneIdReadsAndWritesTheLegacyDocumentReferenceRepresentation() {
    final MappingMongoConverter converter = createConverter()
    final Document legacyDocument = new Document()
    converter.write(new LegacyTripDocument(id: "507f1f77bcf86cd799439012",
        plane: new Plane(id: PLANE_ID)), legacyDocument)

    assertInstanceOf(ObjectId, legacyDocument.get("plane"))

    final Trip trip = converter.read(Trip, legacyDocument)
    assertEquals(PLANE_ID, trip.getPlaneId())

    final Document rewrittenDocument = new Document()
    converter.write(trip, rewrittenDocument)

    assertEquals(legacyDocument.get("plane"), rewrittenDocument.get("plane"))
  }

  private static MappingMongoConverter createConverter() {
    final MongoCustomConversions customConversions = new MongoCustomConversions([])
    final MongoMappingContext mappingContext = new MongoMappingContext()
    mappingContext.setSimpleTypeHolder(customConversions.getSimpleTypeHolder())
    mappingContext.setInitialEntitySet([LegacyTripDocument, Plane, Trip] as Set)
    mappingContext.afterPropertiesSet()

    final MappingMongoConverter converter =
        new MappingMongoConverter(NoOpDbRefResolver.INSTANCE, mappingContext)
    converter.setCustomConversions(customConversions)
    converter.afterPropertiesSet()
    return converter
  }
}

@org.springframework.data.mongodb.core.mapping.Document(collection = "trips")
class LegacyTripDocument {

  @Id
  String id

  @DocumentReference
  Plane plane
}
