document.querySelectorAll('.form-eliminar').forEach(form => {
    form.addEventListener('submit', e => {
        if (!confirm('¿Seguro que deseas eliminar?')) {
            e.preventDefault();
        }
    });
});

const limpiar = texto => String(texto ?? '').replace(/[&<>"]/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' })[c]);

const imprimirFicha = (datos) => {
    const { nombre, especie, raza, fecha, dueno } = Object.fromEntries(
        Object.entries(datos).map(([clave, valor]) => [clave, limpiar(valor)])
    );
    const ventana = window.open('', '_blank');
    ventana.document.write(`
        <html>
        <head>
            <title>Ficha de ${nombre}</title>
            <style>
                body { font-family: Arial; padding: 40px; text-align: center; }
                h1 { color: #2c3e50; }
                table { margin: 0 auto; width: 50%; border-collapse: collapse; }
                th, td { border: 1px solid #ddd; padding: 12px; text-align: left; }
                th { background-color: #f2f2f2; }
            </style>
        </head>
        <body>
            <h1>Veterinaria Huellitas</h1>
            <h2>Ficha Clínica de Mascota</h2>
            <table>
                <tr><th>Nombre:</th><td>${nombre}</td></tr>
                <tr><th>Especie:</th><td>${especie}</td></tr>
                <tr><th>Raza:</th><td>${raza || '-'}</td></tr>
                <tr><th>Fecha Nacimiento:</th><td>${fecha}</td></tr>
                <tr><th>Dueño:</th><td>${dueno}</td></tr>
            </table>
            <br><br>
            <button onclick="window.print()">Imprimir / Guardar PDF</button>
        </body>
        </html>
    `);
    ventana.document.close();
};

document.querySelectorAll('.btn-ficha').forEach(boton => {
    boton.addEventListener('click', () => imprimirFicha(boton.dataset));
});
