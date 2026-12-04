document.addEventListener('DOMContentLoaded', function () {
    const confirmModal = document.getElementById('confirmModal');
    if (confirmModal) {
        confirmModal.addEventListener('show.bs.modal', function (event) {
            const button = event.relatedTarget;
            document.getElementById('modalId').value = button.getAttribute('data-bs-id');
            document.getElementById('modalDescripcion').textContent = button.getAttribute('data-bs-descripcion');
        });
    }

    setTimeout(() => {
        document.querySelectorAll('.toast').forEach(t => t.classList.remove('show'));
    }, 4500);
});

function ajustarCantidad(button, delta) {
    const input = button.closest('.input-group').querySelector('input[type="number"]');
    const min = parseInt(input.min || '1');
    const max = parseInt(input.max || '999');
    let valor = (parseInt(input.value) || min) + delta;
    if (valor < min) valor = min;
    if (valor > max) valor = max;
    input.value = valor;
}