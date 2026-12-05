package com.thekuzea.booking

import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.GetMapping;

@Controller
class SpaController {

    @GetMapping(path = ["/{path:[^\\.]*}", "/**/{path:[^\\.]}"])
    String forward() {
        return "forward:/index.html";
    }
}
