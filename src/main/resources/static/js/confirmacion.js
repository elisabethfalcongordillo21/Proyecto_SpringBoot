// Confirmación para acciones críticas.
// Cualquier <form data-confirmar="mensaje"> abre el modal del layout base
// y solo se envía si el usuario pulsa "Confirmar".
document.addEventListener('DOMContentLoaded', () => {
    const modalEl = document.getElementById('modalConfirmacion');
    if (!modalEl) return;

    const modal = new bootstrap.Modal(modalEl);
    const mensajeEl = document.getElementById('modalConfirmacionMensaje');
    const aceptarBtn = document.getElementById('modalConfirmacionAceptar');
    let formPendiente = null;

    document.addEventListener('submit', (e) => {
        const form = e.target;
        if (!form.matches('form[data-confirmar]')) return;
        e.preventDefault();
        formPendiente = form;
        mensajeEl.textContent = form.dataset.confirmar;
        modal.show();
    });

    aceptarBtn.addEventListener('click', () => {
        if (formPendiente) {
            // form.submit() no vuelve a lanzar el evento submit, así que no entra en bucle
            formPendiente.submit();
            formPendiente = null;
        }
        modal.hide();
    });
});
