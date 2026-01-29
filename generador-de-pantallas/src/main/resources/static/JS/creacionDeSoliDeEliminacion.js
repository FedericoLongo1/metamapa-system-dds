document.addEventListener('DOMContentLoaded', () => {
    const ctx = document.getElementById('ctx');
    const idHecho = Number(ctx?.dataset.idHecho);
    const form = document.getElementById('frm-motivo');
    const motivoEl = document.getElementById('motivo');

    form.addEventListener('submit', async (e) => {
        e.preventDefault();

        const contenido = (motivoEl.value || '').trim();
        if (!idHecho || !Number.isFinite(idHecho)) { alert('Falta id del hecho'); return; }
        if (!contenido) { alert('El motivo es obligatorio'); return; }

        const dto = { id_hecho: idHecho, contenido: contenido };

        try {
            const r = await fetch('/solicitarEliminacion', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(dto)
            });

            if (!r.ok) { alert('Error al enviar la solicitud'); return; }
            alert('Solicitud de eliminación creada');
            window.location.href = `/hechos/${idHecho}`;

        } catch (err) {
            console.error(err);
            alert('Error de conexión');
        }
    });
});