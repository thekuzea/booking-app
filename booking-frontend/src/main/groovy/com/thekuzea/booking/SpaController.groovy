package com.thekuzea.booking

import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.GetMapping

@Controller
class SpaController {

  @GetMapping(path = ["/", "/{path:[^\\.]+}", "/admin/users"])
  String forward() {
    return "forward:/index.html";
  }
}
