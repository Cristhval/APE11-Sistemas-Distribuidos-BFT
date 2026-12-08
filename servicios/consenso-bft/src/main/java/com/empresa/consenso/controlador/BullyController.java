package com.empresa.consenso.controlador;

import com.empresa.consenso.servicio.BullyService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/bully")
public class BullyController {

    private final BullyService bullyService;

    public BullyController(BullyService bullyService) {
        this.bullyService = bullyService;
    }

    @GetMapping("/estado")
    public Map<String, Object> obtenerEstado() {
        return bullyService.obtenerEstado();
    }

    @PostMapping("/reiniciar")
    public Map<String, Object> reiniciar() {
        return bullyService.reiniciar();
    }

    @PostMapping("/desactivar/{id}")
    public Map<String, Object> desactivar(
            @PathVariable int id) {

        return bullyService.desactivarNodo(id);
    }

    @PostMapping("/activar/{id}")
    public Map<String, Object> activar(
            @PathVariable int id) {

        return bullyService.activarNodo(id);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public void manejarError(IllegalArgumentException e) {
        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, e.getMessage());
    }
    @PostMapping("/bizantino/{id}")
    public Map<String, Object> activarBizantino(
            @PathVariable int id) {

        return bullyService.configurarBizantino(id, true);
    }

    @PostMapping("/honesto/{id}")
    public Map<String, Object> desactivarBizantino(
            @PathVariable int id) {

        return bullyService.configurarBizantino(id, false);
    }
}