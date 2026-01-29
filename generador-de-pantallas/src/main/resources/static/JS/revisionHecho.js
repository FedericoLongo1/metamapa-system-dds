// Obtener datos del contexto
const ctx = document.getElementById('ctx');
const idHecho = ctx.dataset.idHecho;

// Validar que existan los datos necesarios
if (!idHecho) {
    console.error('Error: Faltan datos del contexto', { idHecho });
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
        const sugerencias = obtenerSugerencias();

        // VALIDACIÓN: No permitir sugerencias si se rechaza
        if (estado === 'RECHAZADO' && sugerencias !== null && Object.keys(sugerencias).length > 0) {
            alert('Las sugerencias solo pueden darse en caso de aceptación');
            return; // Detener el proceso
        }

        const requestData = {
            id: parseInt(idHecho),
            estado: estado,
            idAdmin: null,
            sugerencias: sugerencias
        };

        console.log('Enviando:', requestData);

        const response = await fetch('/manejarRevision', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(requestData)
        });

        if (response.ok) {
            let mensaje;

            // Caso 1: Aceptado CON sugerencias
            if (estado === 'ACEPTADO' && sugerencias !== null && Object.keys(sugerencias).length > 0) {
                mensaje = 'Sugerencias enviadas correctamente';
            }
            // Caso 2: Aceptado SIN sugerencias
            else if (estado === 'ACEPTADO') {
                mensaje = 'Hecho aceptado correctamente';
            }
            // Caso 3: Rechazado (sin sugerencias por validación previa)
            else if (estado === 'RECHAZADO') {
                mensaje = 'Hecho rechazado correctamente';
            }
            // Caso default
            else {
                mensaje = 'Revisión procesada correctamente';
            }

            alert(mensaje);
            window.location.href = '/manejo/hechos-pendientes';
        } else {
            console.error('Error en la respuesta:', response.status);
            alert('Error al procesar la revisión del hecho');
            window.location.href = '/control';
        }

    } catch (error) {
        console.error('Error al enviar la solicitud:', error);
        alert('Error de conexión con el servidor');
        window.location.href = '/control';
    }
}

// Event listeners
btnAceptar.addEventListener('click', () => {
    if (confirm('¿Está seguro que desea aceptar el hecho?')) {
        manejarSolicitud('ACEPTADO');
    }
});

btnRechazar.addEventListener('click', () => {
    if (confirm('¿Está seguro que desea rechazar el hecho?')) {
        manejarSolicitud('RECHAZADO');
    }
});