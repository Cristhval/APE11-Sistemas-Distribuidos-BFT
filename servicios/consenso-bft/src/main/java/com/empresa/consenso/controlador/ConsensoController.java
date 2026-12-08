package com.empresa.consenso.controlador;

import com.empresa.consenso.servicio.ConsensoService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/consenso")
public class ConsensoController {

    private final ConsensoService consensoService;

    public ConsensoController(
            ConsensoService consensoService) {

        this.consensoService = consensoService;
    }

    @PostMapping("/ronda")
    public Map<String, Object> ejecutarRonda() {

        return consensoService.ejecutarRonda();
    }
}