const BASE_URL = 'http://localhost:8087';

async function peticion(ruta, metodo = 'GET') {

    const respuesta = await fetch(`${BASE_URL}${ruta}`, {
        method: metodo
    });

    if (!respuesta.ok) {
        throw new Error(`Error HTTP: ${respuesta.status}`);
    }

    return respuesta.json();
}

export const consensoApi = {

    estado: () =>
        peticion('/api/bully/estado'),

    reiniciar: () =>
        peticion('/api/bully/reiniciar', 'POST'),

    desactivar: (id) =>
        peticion(`/api/bully/desactivar/${id}`, 'POST'),

    activar: (id) =>
        peticion(`/api/bully/activar/${id}`, 'POST'),

    bizantino: (id) =>
        peticion(`/api/bully/bizantino/${id}`, 'POST'),

    honesto: (id) =>
        peticion(`/api/bully/honesto/${id}`, 'POST'),

    ejecutarRonda: () =>
        peticion('/api/consenso/ronda', 'POST')
};