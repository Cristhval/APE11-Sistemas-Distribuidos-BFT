package com.empresa.consenso.servicio;

import com.empresa.consenso.modelo.Nodo;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class BullyService {

    private final List<Nodo> nodos = new ArrayList<>();
    private final List<String> mensajes = new ArrayList<>();

    private Nodo coordinador;

    public BullyService() {
        reiniciar();
    }

    public synchronized Map<String, Object> reiniciar() {

        nodos.clear();
        mensajes.clear();

        nodos.add(new Nodo(1, "Vuelos"));
        nodos.add(new Nodo(2, "Inventario de asientos"));
        nodos.add(new Nodo(3, "Pagos"));
        nodos.add(new Nodo(4, "Usuarios"));
        nodos.add(new Nodo(5, "Notificaciones"));
        nodos.add(new Nodo(6, "API Gateway"));
        nodos.add(new Nodo(7, "Reservas"));

        coordinador = null;

        mensajes.add("Sistema iniciado con 7 nodos.");

        realizarEleccion(nodos.get(0));

        return obtenerEstado();
    }

    private void registrar(String mensaje) {
        mensajes.add(mensaje);
        System.out.println(mensaje);
    }

    private void realizarEleccion(Nodo iniciador) {

        registrar("N" + iniciador.getId()
                + " inicia una eleccion.");

        Nodo siguiente = null;

        for (Nodo nodo : nodos) {

            if (nodo.getId() > iniciador.getId()) {

                registrar("N" + iniciador.getId()
                        + " -> N" + nodo.getId()
                        + ": ELECTION");

                if (nodo.isActivo()) {

                    registrar("N" + nodo.getId()
                            + " -> N" + iniciador.getId()
                            + ": OK");

                    if (siguiente == null
                            || nodo.getId() < siguiente.getId()) {
                        siguiente = nodo;
                    }

                } else {
                    registrar("N" + nodo.getId()
                            + " no responde.");
                }
            }
        }

        if (siguiente != null) {
            realizarEleccion(siguiente);
        } else {

            coordinador = iniciador;

            registrar("N" + coordinador.getId()
                    + " ha sido elegido coordinador.");

            for (Nodo nodo : nodos) {

                if (nodo.isActivo()
                        && nodo.getId() != coordinador.getId()) {

                    registrar("N" + coordinador.getId()
                            + " -> N" + nodo.getId()
                            + ": COORDINATOR");
                }
            }
        }
    }

    public synchronized Map<String, Object> desactivarNodo(int id) {

        Nodo nodo = buscarNodo(id);

        nodo.setActivo(false);

        registrar("N" + id + " (" + nodo.getNombre()
                + ") ha sufrido una caida.");

        if (coordinador != null
                && coordinador.getId() == id) {

            coordinador = null;

            nodos.stream()
                    .filter(Nodo::isActivo)
                    .findFirst()
                    .ifPresent(this::realizarEleccion);
        }

        return obtenerEstado();
    }

    public synchronized Map<String, Object> activarNodo(int id) {

        Nodo nodo = buscarNodo(id);

        nodo.setActivo(true);

        registrar("N" + id + " se ha recuperado.");

        realizarEleccion(nodo);

        return obtenerEstado();
    }

    private Nodo buscarNodo(int id) {

        return nodos.stream()
                .filter(nodo -> nodo.getId() == id)
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Nodo inexistente: " + id));
    }

    public synchronized Map<String, Object> obtenerEstado() {

        List<Map<String, Object>> estadoNodos = nodos.stream()
                .map(nodo -> Map.<String, Object>of(
                        "id", nodo.getId(),
                        "nombre", nodo.getNombre(),
                        "activo", nodo.isActivo(),
                        "bizantino", nodo.isBizantino()
                ))
                .toList();

        return Map.of(
                "totalNodos", nodos.size(),
                "coordinador", coordinador == null
                        ? "Sin coordinador"
                        : "N" + coordinador.getId()
                        + " - " + coordinador.getNombre(),
                "nodos", estadoNodos,
                "mensajes", List.copyOf(mensajes)
        );
    }
    public synchronized List<Nodo> obtenerNodosActivos() {

        return nodos.stream()
                .filter(Nodo::isActivo)
                .map(nodo -> {
                    Nodo copia = new Nodo(
                            nodo.getId(),
                            nodo.getNombre()
                    );

                    copia.setBizantino(nodo.isBizantino());

                    return copia;
                })
                .toList();
    }
    public synchronized String obtenerCoordinador() {

        if (coordinador == null) {
            return "Sin coordinador";
        }

        return "N" + coordinador.getId()
                + " - " + coordinador.getNombre();
    }

    public synchronized Map<String, Object> configurarBizantino(
            int id, boolean bizantino) {

        Nodo nodo = buscarNodo(id);

        nodo.setBizantino(bizantino);

        registrar("N" + id + " (" + nodo.getNombre()
                + ") configurado como "
                + (bizantino ? "BIZANTINO" : "HONESTO"));

        return obtenerEstado();
    }

}