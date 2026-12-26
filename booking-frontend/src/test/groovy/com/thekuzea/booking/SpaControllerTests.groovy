package com.thekuzea.booking

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.web.servlet.MockMvc

import static org.hamcrest.Matchers.containsString
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@SpringBootTest
@AutoConfigureMockMvc
class SpaControllerTests {

  @Autowired
  MockMvc mockMvc

  @Test
  void servesAngularAtTheRoot() {
    mockMvc.perform(get("/"))
        .andExpect(status().isOk())
        .andExpect(forwardedUrl("/index.html"))
  }

  @Test
  void forwardsAngularRoutesToTheApplicationShell() {
    mockMvc.perform(get("/trip-search"))
        .andExpect(status().isOk())
        .andExpect(forwardedUrl("/index.html"))
  }

  @Test
  void forwardsNestedAngularRoutesToTheApplicationShell() {
    mockMvc.perform(get("/admin/users"))
        .andExpect(status().isOk())
        .andExpect(forwardedUrl("/index.html"))
  }

  @Test
  void servesTheAngularApplicationShell() {
    mockMvc.perform(get("/index.html"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("<app-root>")))
  }

  @Test
  void servesStaticAssetsDirectly() {
    mockMvc.perform(get("/favicon.ico"))
        .andExpect(status().isOk())
  }
}
