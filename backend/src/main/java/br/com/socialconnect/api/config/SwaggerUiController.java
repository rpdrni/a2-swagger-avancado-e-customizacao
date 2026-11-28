package br.com.socialconnect.api.config;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SwaggerUiController {

    @GetMapping("/documentacao")
    public String abrirDocumentacao() {
        return "redirect:/documentacao/index.html";
    }

    @GetMapping("/favicon.ico")
    public String favicon() {
        return "redirect:/documentacao/favicon.svg";
    }
}
