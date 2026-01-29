// /static/js/controlDeHechos/evaluacionModificacion.js
document.addEventListener('DOMContentLoaded', () => {
    // columnas: primera = actual, segunda = modificado
    const cards = document.querySelectorAll('.comparacion-wrapper .info-card');
    if (cards.length < 2) return;
    const actual = cards[0];
    const modif  = cards[1];

    // helper: normaliza texto para comparar
    const norm = s => (s ?? '')
        .toString()
        .trim()
        .replace(/\s+/g, ' ')
        .toLowerCase();

    // recorre todos los elementos con data-key del lado modificado
    modif.querySelectorAll('[data-key]').forEach(m => {
        const key = m.getAttribute('data-key');
        const a = actual.querySelector(`[data-key="${key}"]`);
        if (!a) return;

        // comparación básica
        const va = norm(a.textContent);
        const vm = norm(m.textContent);

        if (va !== vm) {
            m.classList.add('highlight');
        }
    });

    // Obtener datos del contexto
    const ctx = document.getElementById('ctx');
    const solicitudId = ctx.dataset.id;

    // Validar que existan los datos necesarios
    if (!solicitudId) {
        console.error('Error: Faltan datos del contexto', { solicitudId });
        alert('Error: No se encontraron los datos necesarios para procesar la solicitud');
    }



    // Obtener botones
    const btnAceptar = document.getElementById('btn-aceptar');
    const btnRechazar = document.getElementById('btn-rechazar');

    // Función para obtener sugerencias del formulario
    function obtenerSugerencias() {

        const form = document.querySelector('.sugerencias-form');
        console.log('Form encontrado:', form);

        if (!form) {
            console.log('No se encontró el formulario');
            return null;
        }

        // Buscar todos los inputs de texto y textareas
        const inputs = form.querySelectorAll('input[type="text"], input:not([type]), textarea');


        const sugerencias = {};
        let haySugerencias = false;

        inputs.forEach((input, index) => {
            const valor = input.value.trim();
            const nombre = input.name || input.id || `sugerencia_${index}`;



            if (valor) {
                sugerencias[nombre] = valor;
                haySugerencias = true;
            }
        });


        return haySugerencias ? sugerencias : null;
    }


    async function manejarSolicitud(estado) {
        try {
            /*if (!solicitudId ) {
                alert('Error: Faltan datos necesarios (ID de solicitud)');
                return;
            }

             */

            const sugerencias = obtenerSugerencias();

            // VALIDACIÓN: No permitir sugerencias si se rechaza
            if (estado === 'RECHAZADO' && sugerencias !== null && Object.keys(sugerencias).length > 0) {
                alert('Las sugerencias solo pueden darse en caso de aceptación');
                return; // Detener el proceso
            }

            const requestData = {
                id: parseInt(solicitudId),
                estado: estado,
                idAdmin: null,
                sugerencias: sugerencias
            };


            const response = await fetch('/manejarSolicitud', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify(requestData)
            });

            if (response.ok) {
                // Mensaje personalizado según el caso
                let mensaje;

                // Caso 1: Aceptado CON sugerencias
                if (estado === 'ACEPTADO' && sugerencias !== null && Object.keys(sugerencias).length > 0) {
                    mensaje = 'Sugerencias enviadas correctamente';
                }
                // Caso 2: Aceptado SIN sugerencias
                else if (estado === 'ACEPTADO') {
                    mensaje = 'Solicitud aceptada correctamente';
                }
                // Caso 3: Rechazado (sin sugerencias por validación previa)
                else if (estado === 'RECHAZADO') {
                    mensaje = 'Solicitud rechazada correctamente';
                }
                // Caso default
                else {
                    mensaje = 'Solicitud procesada correctamente';
                }

                alert(mensaje);
                window.location.href = '/modificacionesPendientes';
            } else {
                console.error('Error en la respuesta:', response.status);
                alert('Error al procesar la solicitud');
            }

        } catch (error) {
            console.error('Error al enviar la solicitud:', error);
            alert('Error de conexión con el servidor');
        }
    }

    // Event listeners
    btnAceptar.addEventListener('click', () => {
        if (confirm('¿Está seguro que desea aceptar los cambios?')) {
            manejarSolicitud('ACEPTADO');
        }
    });

    btnRechazar.addEventListener('click', () => {
        if (confirm('¿Está seguro que desea rechazar los cambios?')) {
            manejarSolicitud('RECHAZADO');
        }
    });

});