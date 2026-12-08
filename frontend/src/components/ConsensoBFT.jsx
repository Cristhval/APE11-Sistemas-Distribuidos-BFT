import { useState, useEffect } from 'react';
import { consensoApi } from '../services/consensoApi';
import './ConsensoBFT.css';

export default function ConsensoBFT() {

    const [estado, setEstado] = useState(null);
    const [resultado, setResultado] = useState(null);
    const [historial, setHistorial] = useState([]);
    const [error, setError] = useState('');
    const [cargando, setCargando] = useState(false);

    useEffect(() => {
        consensoApi.estado()
            .then(setEstado)
            .catch(() => setError(
                'No se pudo conectar con el microservicio BFT.'
            ));
    }, []);

    async function ejecutarAccion(accion) {

        setCargando(true);
        setError('');

        try {
            const datos = await accion();
            setEstado(datos);
            setResultado(null);
        } catch (e) {
            setError(e.message);
        } finally {
            setCargando(false);
        }
    }

    async function ejecutarRonda() {

        setCargando(true);
        setError('');

        try {
            const datos = await consensoApi.ejecutarRonda();

            setResultado(datos);
            setHistorial(anterior => [...anterior, datos]);

        } catch (e) {
            setError(e.message);
        } finally {
            setCargando(false);
        }
    }

    async function reiniciar() {

        await ejecutarAccion(consensoApi.reiniciar);
    }

    const activos = estado?.nodos.filter(
        nodo => nodo.activo
    ).length || 0;

    const bizantinos = estado?.nodos.filter(
        nodo => nodo.activo && nodo.bizantino
    ).length || 0;

    return (
        <div className="bft-container">

            <header className="bft-header">
                <h1>Laboratorio de Consenso BFT</h1>

                <p>
                    APE 11 - Tolerancia a fallas bizantinas
                </p>

                <p>
                    Sistema distribuido de reserva de vuelos
                </p>
            </header>

            {error && (
                <div className="bft-error">
                    {error}
                </div>
            )}

            <div className="bft-metricas">

                <div className="bft-metrica">
                    <span>Coordinador</span>
                    <strong>
                        {estado?.coordinador || 'Sin conexión'}
                    </strong>
                </div>

                <div className="bft-metrica">
                    <span>Nodos activos</span>
                    <strong>{activos} / 7</strong>
                </div>

                <div className="bft-metrica">
                    <span>Nodos bizantinos</span>
                    <strong>{bizantinos}</strong>
                </div>

                <div className="bft-metrica">
                    <span>Quórum necesario</span>
                    <strong>5</strong>
                </div>

            </div>

            <section className="bft-seccion">

                <h2>Estado de los nodos</h2>

                <div className="bft-nodos">

                    {estado?.nodos.map(nodo => {

                        const esCoordinador =
                            estado.coordinador.startsWith(
                                `N${nodo.id} -`
                            );

                        const tipo = !nodo.activo
                            ? 'caido'
                            : nodo.bizantino
                                ? 'bizantino'
                                : 'honesto';

                        return (
                            <div
                                key={nodo.id}
                                className={`bft-nodo ${tipo}`}
                            >

                                <h3>
                                    N{nodo.id} - {nodo.nombre}
                                </h3>

                                <p>
                                    {!nodo.activo
                                        ? 'CAIDO'
                                        : nodo.bizantino
                                            ? 'BIZANTINO'
                                            : 'HONESTO'}
                                </p>

                                {esCoordinador && (
                                    <p className="bft-coordinador">
                                        COORDINADOR
                                    </p>
                                )}

                                <div className="bft-botones">

                                    <button
                                        disabled={cargando}
                                        onClick={() =>
                                            ejecutarAccion(() =>
                                                nodo.activo
                                                    ? consensoApi.desactivar(nodo.id)
                                                    : consensoApi.activar(nodo.id)
                                            )
                                        }
                                    >
                                        {nodo.activo
                                            ? 'Simular caída'
                                            : 'Recuperar nodo'}
                                    </button>

                                    <button
                                        disabled={
                                            cargando || !nodo.activo
                                        }
                                        onClick={() =>
                                            ejecutarAccion(() =>
                                                nodo.bizantino
                                                    ? consensoApi.honesto(nodo.id)
                                                    : consensoApi.bizantino(nodo.id)
                                            )
                                        }
                                    >
                                        {nodo.bizantino
                                            ? 'Restaurar honesto'
                                            : 'Activar bizantino'}
                                    </button>

                                </div>

                            </div>
                        );
                    })}

                </div>
            </section>

            <section className="bft-seccion">

                <h2>Simulación de consenso</h2>

                <p>
                    Transacción: Aprobar reserva de vuelo
                </p>

                <div className="bft-acciones">

                    <button
                        className="bft-primario"
                        disabled={cargando || !estado}
                        onClick={ejecutarRonda}
                    >
                        Ejecutar consenso
                    </button>

                    <button
                        disabled={cargando}
                        onClick={reiniciar}
                    >
                        Reiniciar nodos
                    </button>

                    <button
                        disabled={cargando}
                        onClick={() => setHistorial([])}
                    >
                        Limpiar historial
                    </button>

                </div>
            </section>

            {resultado && (
                <section className="bft-seccion">

                    <h2>Resultado de la ronda {resultado.ronda}</h2>

                    <div className={
                             resultado.consensoEntreHonestos
                                 ? 'bft-exito'
                                 : 'bft-error'
                         }>
                        {resultado.decisionFinal}
                    </div>

                    <div className="bft-detalles">

                        <p>
                            Coordinador: {resultado.coordinador}
                        </p>

                        <p>
                            Votos SÍ del coordinador:
                            {' '}{resultado.votosSICoordinador}
                        </p>

                        <p>
                            Votos NO del coordinador:
                            {' '}{resultado.votosNOCoordinador}
                        </p>

                        <p>
                            Condición N ≥ 3f + 1:
                            {' '}{resultado.cumpleCondicionBFT
                            ? 'Cumple'
                            : 'No cumple'}
                        </p>

                        <p>
                            Consenso entre honestos:
                            {' '}{resultado.consensoEntreHonestos
                            ? 'Sí'
                            : 'No'}
                        </p>

                        <p>
                            Nodos inconsistentes:
                            {' '}{resultado.nodosInconsistentes.length
                            ? resultado.nodosInconsistentes.join(', ')
                            : 'Ninguno'}
                        </p>

                        <p>
                            Registros de votos:
                            {' '}{resultado.totalMensajes}
                        </p>

                    </div>

                    <h3>Votos recibidos por cada nodo</h3>

                    <div className="bft-graficos">

                        {resultado.resultadosNodos.map(nodo => {

                            const total =
                                nodo.votosSI + nodo.votosNO;

                            return (
                                <div
                                    className="bft-fila-grafico"
                                    key={nodo.nodo}
                                >

                                    <span>
                                        N{nodo.nodo} - {nodo.nombre}
                                    </span>

                                    <div className="bft-barra">

                                        {nodo.votosSI > 0 && (
                                            <div
                                                className="bft-si"
                                                style={{
                                                    width: `${nodo.votosSI / total * 100}%`
                                                }}
                                            >
                                                {nodo.votosSI}
                                            </div>
                                        )}

                                        {nodo.votosNO > 0 && (
                                            <div
                                                className="bft-no"
                                                style={{
                                                    width: `${nodo.votosNO / total * 100}%`
                                                }}
                                            >
                                                {nodo.votosNO}
                                            </div>
                                        )}

                                    </div>

                                    <small>{nodo.decision}</small>

                                </div>
                            );
                        })}

                    </div>

                    <p>
                        <span className="bft-leyenda-si">
                            ■ Votos SÍ
                        </span>
                        {' | '}
                        <span className="bft-leyenda-no">
                            ■ Votos NO
                        </span>
                    </p>

                    <details>

                        <summary>
                            Ver mensajes intercambiados
                        </summary>

                        <div className="bft-registro">

                            {resultado.mensajes.map((mensaje, i) => (
                                <div key={i}>
                                    N{mensaje.emisor}
                                    {' → '}
                                    N{mensaje.receptor}
                                    {': '}
                                    {mensaje.voto}
                                    {mensaje.bizantino
                                        ? ' [BIZANTINO]'
                                        : ''}
                                </div>
                            ))}

                        </div>

                    </details>
                </section>
            )}

            <section className="bft-seccion">

                <h2>Historial de rondas</h2>

                <div className="bft-tabla-contenedor">

                    <table className="bft-tabla">

                        <thead>
                        <tr>
                            <th>Ronda</th>
                            <th>Activos</th>
                            <th>Bizantinos</th>
                            <th>Inconsistencias</th>
                            <th>Condición BFT</th>
                            <th>Consenso</th>
                            <th>Decisión</th>
                        </tr>
                        </thead>

                        <tbody>

                        {historial.map((ronda, i) => (
                            <tr key={i}>
                                <td>{ronda.ronda}</td>
                                <td>{ronda.nodosActivos}</td>
                                <td>{ronda.nodosBizantinos}</td>
                                <td>
                                    {ronda.nodosInconsistentes.length}
                                </td>
                                <td>
                                    {ronda.cumpleCondicionBFT
                                        ? 'Sí' : 'No'}
                                </td>
                                <td>
                                    {ronda.consensoEntreHonestos
                                        ? 'Sí' : 'No'}
                                </td>
                                <td>{ronda.decisionFinal}</td>
                            </tr>
                        ))}

                        </tbody>

                    </table>

                </div>
            </section>

            <section className="bft-seccion">

                <h2>Registro del algoritmo Bully</h2>

                <div className="bft-registro">

                    {estado?.mensajes.map((mensaje, i) => (
                        <div key={i}>{mensaje}</div>
                    ))}

                </div>
            </section>

            <small>
                Simulación académica. No modifica reservas reales.
            </small>

        </div>
    );
}