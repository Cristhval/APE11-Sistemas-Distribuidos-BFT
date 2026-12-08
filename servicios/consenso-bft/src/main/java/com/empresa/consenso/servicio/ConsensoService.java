package com.empresa.consenso.servicio;

import com.empresa.consenso.modelo.Nodo;
import com.empresa.consenso.modelo.Voto;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ConsensoService {

    private final BullyService bullyService;
    private int numeroRonda = 0;

    public ConsensoService(BullyService bullyService) {
        this.bullyService = bullyService;
    }

    public Map<String, Object> ejecutarRonda() {

        synchronized (bullyService) {

            numeroRonda++;

            List<Nodo> nodos =
                    bullyService.obtenerNodosActivos();

            String coordinador =
                    bullyService.obtenerCoordinador();

            int totalNodos = 7;

            int bizantinos = (int) nodos.stream()
                    .filter(Nodo::isBizantino)
                    .count();

            int maximoTolerable = (totalNodos - 1) / 3;

            int quorum = 2 * maximoTolerable + 1;

            boolean cumpleBFT =
                    totalNodos >= 3 * bizantinos + 1;

            List<Map<String, Object>> mensajes =
                    new ArrayList<>();

            List<Map<String, Object>> resultadosNodos =
                    new ArrayList<>();

            Map<Integer, Set<Voto>> votosPorEmisor =
                    new LinkedHashMap<>();

            Set<String> decisionesHonestas =
                    new LinkedHashSet<>();

            int votosSiCoordinador = 0;
            int votosNoCoordinador = 0;

            String decisionCoordinador = "SIN CONSENSO";

            System.out.println(
                    "\n========== RONDA "
                            + numeroRonda + " =========="
            );

            for (Nodo receptor : nodos) {

                int votosSi = 0;
                int votosNo = 0;

                for (Nodo emisor : nodos) {

                    Voto voto;

                    if (emisor.isBizantino()) {

                        voto = (receptor.getId()
                                + numeroRonda) % 2 == 0
                                ? Voto.SI : Voto.NO;

                    } else {
                        voto = Voto.SI;
                    }

                    if (voto == Voto.SI) {
                        votosSi++;
                    } else {
                        votosNo++;
                    }

                    votosPorEmisor
                            .computeIfAbsent(
                                    emisor.getId(),
                                    id -> new HashSet<>()
                            )
                            .add(voto);

                    mensajes.add(Map.of(
                            "emisor", emisor.getId(),
                            "receptor", receptor.getId(),
                            "voto", voto.name(),
                            "bizantino", emisor.isBizantino()
                    ));

                    System.out.println(
                            "N" + emisor.getId()
                                    + " -> N" + receptor.getId()
                                    + ": " + voto
                                    + (emisor.isBizantino()
                                    ? " [BIZANTINO]" : "")
                    );
                }

                String decision;

                if (votosSi >= quorum) {
                    decision = "TRANSACCION APROBADA";

                } else if (votosNo >= quorum) {
                    decision = "TRANSACCION RECHAZADA";

                } else {
                    decision = "SIN CONSENSO";
                }

                resultadosNodos.add(Map.of(
                        "nodo", receptor.getId(),
                        "nombre", receptor.getNombre(),
                        "bizantino", receptor.isBizantino(),
                        "votosSI", votosSi,
                        "votosNO", votosNo,
                        "decision", decision
                ));

                if (!receptor.isBizantino()) {
                    decisionesHonestas.add(decision);
                }

                String nombreNodo =
                        "N" + receptor.getId()
                                + " - " + receptor.getNombre();

                if (coordinador.equals(nombreNodo)) {

                    votosSiCoordinador = votosSi;
                    votosNoCoordinador = votosNo;
                    decisionCoordinador = decision;
                }
            }

            List<Integer> inconsistencias =
                    votosPorEmisor.entrySet()
                            .stream()
                            .filter(e -> e.getValue().size() > 1)
                            .map(Map.Entry::getKey)
                            .toList();

            boolean consensoHonesto =
                    decisionesHonestas.size() == 1
                            && !decisionesHonestas.contains(
                            "SIN CONSENSO"
                    );

            String decisionFinal = consensoHonesto
                    ? decisionesHonestas.iterator().next()
                    : "SIN CONSENSO";

            Map<String, Object> resultado =
                    new LinkedHashMap<>();

            resultado.put("ronda", numeroRonda);

            resultado.put("transaccion",
                    "Aprobar reserva de vuelo");

            resultado.put("coordinador", coordinador);
            resultado.put("totalNodos", totalNodos);
            resultado.put("nodosActivos", nodos.size());
            resultado.put("nodosBizantinos", bizantinos);

            resultado.put("maximoBizantinosTolerables",
                    maximoTolerable);

            resultado.put("quorumNecesario", quorum);
            resultado.put("cumpleCondicionBFT", cumpleBFT);

            resultado.put("votosSICoordinador",
                    votosSiCoordinador);

            resultado.put("votosNOCoordinador",
                    votosNoCoordinador);

            resultado.put("decisionCoordinador",
                    decisionCoordinador);

            resultado.put("nodosInconsistentes",
                    inconsistencias);

            resultado.put("consensoEntreHonestos",
                    consensoHonesto);

            resultado.put("decisionFinal", decisionFinal);

            resultado.put("totalMensajes", mensajes.size());
            resultado.put("resultadosNodos", resultadosNodos);
            resultado.put("mensajes", mensajes);

            System.out.println(
                    "Nodos inconsistentes: " + inconsistencias
            );

            System.out.println(
                    "Decision final: " + decisionFinal
            );

            return resultado;
        }
    }
}