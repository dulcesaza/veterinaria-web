document.querySelectorAll('.form-eliminar').forEach(form => {
    form.addEventListener('submit', e => {
        if (!confirm('¿Seguro que deseas eliminar?')) {
            e.preventDefault();
        }
    });
});
