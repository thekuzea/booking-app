package com.thekuzea.booking.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.mongodb.MongoDatabaseFactory
import org.springframework.data.mongodb.MongoTransactionManager

@Configuration
class MongoConfig {

  @Bean
  MongoTransactionManager transactionManager(final MongoDatabaseFactory dbFactory) {
    return new MongoTransactionManager(dbFactory)
  }
}
