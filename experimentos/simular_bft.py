
import csv
import json
from pathlib import Path
from urllib.request import urlopen, Request
from urllib.error import URLError

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt

BASE_URL = "http://localhost:8087"
RONDAS = 20
TOTAL_NODOS = 7
QUORUM = 5

SALIDA = Path(__file__).resolve().parent / "resultados"
SALIDA.mkdir(exist_ok=True)

NODOS_BIZANTINOS = [2, 5, 3]


def peticion(ruta, metodo="GET"):
    solicitud = Request(
        BASE_URL + ruta,
        method=metodo
    )

    with urlopen(solicitud, timeout=15) as respuesta:
        return json.load(respuesta)


def ejecutar_experimentos():

    registros = []
    resumen = []

    for cantidad in range(4):

        peticion("/api/bully/reiniciar", "POST")

        for nodo in NODOS_BIZANTINOS[:cantidad]:
            peticion(
                f"/api/bully/bizantino/{nodo}",
                "POST"
            )

        exitosas = 0
        aprobadas = 0
        inconsistentes = 0

        print(f"\nESCENARIO: {cantidad} nodos bizantinos")
        print("-" * 60)

        for ronda in range(1, RONDAS + 1):

            resultado = peticion(
                "/api/consenso/ronda",
                "POST"
            )

            consenso = resultado["consensoEntreHonestos"]
            decision = resultado["decisionFinal"]
            inconsistencias = resultado["nodosInconsistentes"]

            exitosas += int(consenso)
            aprobadas += int(
                decision == "TRANSACCION APROBADA"
            )
            inconsistentes += int(bool(inconsistencias))

            registros.append({
                "escenario": cantidad,
                "ronda": ronda,
                "ronda_backend": resultado["ronda"],
                "nodos_activos": resultado["nodosActivos"],
                "nodos_bizantinos": resultado["nodosBizantinos"],
                "quorum": resultado["quorumNecesario"],
                "cumple_bft": resultado["cumpleCondicionBFT"],
                "votos_si_coordinador": resultado["votosSICoordinador"],
                "votos_no_coordinador": resultado["votosNOCoordinador"],
                "inconsistencias": str(inconsistencias),
                "consenso_honesto": consenso,
                "decision": decision,
                "registros_votos": resultado["totalMensajes"]
            })

            print(
                f"Ronda {ronda:02d} | "
                f"{decision} | "
                f"Inconsistencias: {inconsistencias}"
            )

        resumen.append({
            "bizantinos": cantidad,
            "honestos": TOTAL_NODOS - cantidad,
            "rondas": RONDAS,
            "consenso": exitosas,
            "sin_consenso": RONDAS - exitosas,
            "aprobadas": aprobadas,
            "rondas_inconsistentes": inconsistentes,
            "porcentaje_consenso": exitosas / RONDAS * 100,
            "cumple_bft": TOTAL_NODOS >= 3 * cantidad + 1
        })

    return registros, resumen


def guardar_csv(nombre, datos):

    archivo = SALIDA / nombre

    with archivo.open(
        "w", newline="", encoding="utf-8"
    ) as f:

        escritor = csv.DictWriter(
            f,
            fieldnames=list(datos[0].keys())
        )

        escritor.writeheader()
        escritor.writerows(datos)


def generar_graficas(resumen):

    escenarios = [
        str(r["bizantinos"]) for r in resumen
    ]

    porcentajes = [
        r["porcentaje_consenso"] for r in resumen
    ]

    sin_consenso = [
        r["sin_consenso"] for r in resumen
    ]

    honestos = [
        r["honestos"] for r in resumen
    ]

    colores = [
        "#2563eb" if r["cumple_bft"]
        else "#dc2626"
        for r in resumen
    ]

    # Grafica 1: porcentaje de consenso

    fig, ax = plt.subplots(figsize=(8, 5))

    barras = ax.bar(
        escenarios,
        porcentajes,
        color=colores
    )

    ax.bar_label(barras, fmt="%.0f%%", padding=4)
    ax.set_title("Consenso entre nodos honestos")
    ax.set_xlabel("Cantidad de nodos bizantinos")
    ax.set_ylabel("Rondas con consenso (%)")
    ax.set_ylim(0, 115)
    ax.grid(axis="y", alpha=0.25)

    fig.tight_layout()
    fig.savefig(
        SALIDA / "01_porcentaje_consenso.png",
        dpi=300
    )
    plt.close(fig)

    # Grafica 2: rondas sin consenso

    fig, ax = plt.subplots(figsize=(8, 5))

    barras = ax.bar(
        escenarios,
        sin_consenso,
        color=colores
    )

    ax.bar_label(barras, padding=4)
    ax.set_title("Rondas sin consenso por escenario")
    ax.set_xlabel("Cantidad de nodos bizantinos")
    ax.set_ylabel("Rondas sin consenso")
    ax.set_ylim(0, RONDAS + 3)
    ax.grid(axis="y", alpha=0.25)

    fig.tight_layout()
    fig.savefig(
        SALIDA / "02_rondas_sin_consenso.png",
        dpi=300
    )
    plt.close(fig)

    # Grafica 3: nodos honestos frente al quorum

    fig, ax = plt.subplots(figsize=(8, 5))

    barras = ax.bar(
        escenarios,
        honestos,
        color=colores
    )

    ax.bar_label(barras, padding=4)

    ax.axhline(
        QUORUM,
        color="#d97706",
        linestyle="--",
        linewidth=2,
        label="Quorum necesario: 5"
    )

    ax.set_title("Nodos honestos y quorum necesario")
    ax.set_xlabel("Cantidad de nodos bizantinos")
    ax.set_ylabel("Cantidad de nodos honestos")
    ax.set_ylim(0, 9)
    ax.legend()
    ax.grid(axis="y", alpha=0.25)

    fig.tight_layout()
    fig.savefig(
        SALIDA / "03_nodos_honestos.png",
        dpi=300
    )
    plt.close(fig)


def mostrar_resumen(resumen):

    print("\n" + "=" * 76)
    print("RESULTADOS DE LA EVALUACION BFT")
    print("=" * 76)

    print(
        f"{'Bizantinos':<12}"
        f"{'Honestos':<11}"
        f"{'Rondas':<9}"
        f"{'Consenso':<10}"
        f"{'Sin consenso':<15}"
        f"{'Exito':<10}"
        f"{'BFT'}"
    )

    for r in resumen:

        print(
            f"{r['bizantinos']:<12}"
            f"{r['honestos']:<11}"
            f"{r['rondas']:<9}"
            f"{r['consenso']:<10}"
            f"{r['sin_consenso']:<15}"
            f"{r['porcentaje_consenso']:<9.0f}%"
            f"{'SI' if r['cumple_bft'] else 'NO'}"
        )

    print(f"\nTotal de rondas: {RONDAS * 4}")
    print(f"Archivos generados en: {SALIDA}")


def main():

    try:
        estado = peticion("/actuator/health")

        if estado.get("status") != "UP":
            print("El microservicio no esta disponible.")
            return

        print("Microservicio BFT conectado correctamente.")

        registros, resumen = ejecutar_experimentos()

        guardar_csv("rondas.csv", registros)
        guardar_csv("resumen.csv", resumen)

        generar_graficas(resumen)
        mostrar_resumen(resumen)

        peticion("/api/bully/reiniciar", "POST")

    except URLError as error:

        print("Error de conexion:", error)
        print("Verifica que ConsensoApplication este ejecutandose")
        print("y que el puerto 8087 este disponible.")


if __name__ == "__main__":
    main()
