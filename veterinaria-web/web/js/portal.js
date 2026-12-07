class Sesion {
    static guardar({ token, usuario }) {
        localStorage.setItem('token', token);
        localStorage.setItem('usuario', JSON.stringify(usuario));
    }

    static get token() {
        return localStorage.getItem('token');
    }

    static get usuario() {
        const datos = localStorage.getItem('usuario');
        return datos ? JSON.parse(datos) : null;
    }

    static activa() {
        return Sesion.token !== null;
    }

    static cerrar() {
        localStorage.removeItem('token');
        localStorage.removeItem('usuario');
    }
}

class Api {
    async pedir(ruta, { metodo = 'GET', datos = null, formulario = null } = {}) {
        const opciones = { method: metodo, headers: {} };

        if (Sesion.activa()) {
            opciones.headers.Authorization = `Bearer ${Sesion.token}`;
        }
        if (datos) {
            opciones.headers['Content-Type'] = 'application/json';
            opciones.body = JSON.stringify(datos);
        }
        if (formulario) {
            opciones.body = formulario;
        }

        const respuesta = await fetch(`api/${ruta}`, opciones);

        if (respuesta.status === 401 && Sesion.activa()) {
            Sesion.cerrar();
            actualizarVista();
        }
        if (respuesta.status === 204) {
            return null;
        }

        const json = await respuesta.json().catch(() => ({}));
        if (!respuesta.ok) {
            throw new Error(json.error ?? 'Ocurrió un error, intenta de nuevo');
        }
        return json;
    }
}

const api = new Api();
let servicios = [];

const $ = (selector) => document.querySelector(selector);

const fechaHoy = () => {
    const hoy = new Date();
    const mes = String(hoy.getMonth() + 1).padStart(2, '0');
    const dia = String(hoy.getDate()).padStart(2, '0');
    return `${hoy.getFullYear()}-${mes}-${dia}`;
};

const mostrarEstado = (elemento, texto, tipo = '') => {
    elemento.textContent = texto;
    elemento.className = `estado ${tipo}`;
};

const crear = (etiqueta, texto = '', clase = '') => {
    const elemento = document.createElement(etiqueta);
    elemento.textContent = texto;
    if (clase) {
        elemento.className = clase;
    }
    return elemento;
};

const pintarServicios = (lista) => {
    const contenedor = $('#listaServicios');
    contenedor.innerHTML = '';

    if (lista.length === 0) {
        mostrarEstado($('#estadoServicios'), 'No encontramos servicios con ese nombre.');
        return;
    }
    mostrarEstado($('#estadoServicios'), '');

    lista.forEach(({ nombre, precio }) => {
        const tarjeta = crear('article', '', 'tarjeta');
        tarjeta.append(crear('h3', nombre), crear('p', `$${precio.toFixed(2)} MXN`, 'precio'));
        contenedor.append(tarjeta);
    });
};

const llenarSelect = (select, lista, texto) => {
    select.length = 1;
    lista.forEach((item) => {
        const opcion = crear('option', texto(item));
        opcion.value = item.id;
        select.append(opcion);
    });
};

const cargarServicios = async () => {
    try {
        servicios = await api.pedir('servicios');
        pintarServicios(servicios);
        llenarSelect($('#citaServicio'), servicios, ({ nombre, precio }) => `${nombre} - $${precio.toFixed(2)}`);
    } catch (error) {
        mostrarEstado($('#estadoServicios'), 'No se pudieron cargar los servicios.', 'error');
    }
};

const cargarMascotas = async () => {
    const lista = $('#listaMascotas');
    lista.innerHTML = '';
    lista.append(crear('li', 'Cargando...'));

    try {
        const mascotas = await api.pedir('mascotas');
        lista.innerHTML = '';

        if (mascotas.length === 0) {
            lista.append(crear('li', 'Aún no registras mascotas.'));
        }
        mascotas.forEach(({ nombre, especie, raza, foto }) => {
            const item = crear('li', '', 'mascota');
            if (foto) {
                const img = document.createElement('img');
                img.src = `imagenes/${foto}`;
                img.alt = `Foto de ${nombre}`;
                img.className = 'miniatura';
                item.append(img);
            }
            item.append(crear('span', raza ? `${nombre} (${especie}, ${raza})` : `${nombre} (${especie})`));
            lista.append(item);
        });
        llenarSelect($('#citaMascota'), mascotas, ({ nombre }) => nombre);
    } catch (error) {
        lista.innerHTML = '';
        lista.append(crear('li', error.message));
    }
};

const botonCita = (texto, clase, accion) => {
    const boton = crear('button', texto, clase);
    boton.type = 'button';
    boton.addEventListener('click', accion);
    return boton;
};

const cargarCitas = async () => {
    const tabla = $('#listaCitas');
    const estado = $('#estadoCitas');
    mostrarEstado(estado, 'Cargando citas...');

    try {
        const citas = await api.pedir('citas');
        tabla.innerHTML = '';
        mostrarEstado(estado, citas.length === 0 ? 'No tienes citas agendadas.' : '');

        citas.forEach((cita) => {
            const { id, fecha, hora, mascota, servicio, estado: estadoCita } = cita;
            const fila = document.createElement('tr');
            [fecha, hora.slice(0, 5), mascota, servicio].forEach((valor) => fila.append(crear('td', valor)));
            fila.append(crear('td', estadoCita, `etiqueta ${estadoCita}`));

            const acciones = crear('td', '', 'acciones');
            if (estadoCita === 'pendiente' || estadoCita === 'confirmada') {
                acciones.append(botonCita('Cancelar', 'btn-link', () => cancelarCita(id)));
            }
            if (estadoCita === 'cancelada') {
                acciones.append(botonCita('Borrar', 'btn-link', () => borrarCita(id)));
            }
            fila.append(acciones);
            tabla.append(fila);
        });
    } catch (error) {
        mostrarEstado(estado, error.message, 'error');
    }
};

const cancelarCita = async (id) => {
    if (!window.confirm('¿Seguro que quieres cancelar esta cita?')) {
        return;
    }
    try {
        await api.pedir(`citas/${id}`, { metodo: 'PUT', datos: { estado: 'cancelada' } });
        cargarCitas();
    } catch (error) {
        mostrarEstado($('#estadoCitas'), error.message, 'error');
    }
};

const borrarCita = async (id) => {
    try {
        await api.pedir(`citas/${id}`, { metodo: 'DELETE' });
        cargarCitas();
    } catch (error) {
        mostrarEstado($('#estadoCitas'), error.message, 'error');
    }
};

const actualizarVista = () => {
    const activa = Sesion.activa();
    $('#cuenta').classList.toggle('oculto', activa);
    $('#panel').classList.toggle('oculto', !activa);
    $('#enlaceCuenta').classList.toggle('oculto', activa);
    $('#enlacePanel').classList.toggle('oculto', !activa);

    if (activa) {
        $('#saludo').textContent = `Hola, ${Sesion.usuario.nombre}`;
        cargarMascotas();
        cargarCitas();
    }
};

const validar = (formulario) => {
    const estado = formulario.querySelector('.estado');
    if (!formulario.checkValidity()) {
        const invalido = formulario.querySelector('input:invalid, select:invalid, textarea:invalid');
        mostrarEstado(estado, invalido.validationMessage, 'error');
        invalido.focus();
        return false;
    }
    mostrarEstado(estado, '');
    return true;
};

const enviarFormulario = (selector, accion) => {
    const formulario = $(selector);
    const estado = formulario.querySelector('.estado');
    const boton = formulario.querySelector('button[type="submit"]');

    formulario.addEventListener('input', (event) => {
        event.target.setCustomValidity('');
        if (estado.classList.contains('error')) {
            mostrarEstado(estado, '');
        }
    });

    formulario.addEventListener('submit', async (event) => {
        event.preventDefault();
        if (!validar(formulario)) {
            return;
        }
        boton.disabled = true;
        mostrarEstado(estado, 'Enviando...');
        try {
            await accion(formulario, estado);
        } catch (error) {
            mostrarEstado(estado, error.message, 'error');
        } finally {
            boton.disabled = false;
        }
    });
};

const entrar = (respuesta) => {
    Sesion.guardar(respuesta);
    actualizarVista();
    location.hash = 'panel';
};

enviarFormulario('#formLogin', async (formulario) => {
    const { correo, contrasena } = Object.fromEntries(new FormData(formulario));
    entrar(await api.pedir('login', { metodo: 'POST', datos: { correo, contrasena } }));
    formulario.reset();
});

enviarFormulario('#formRegistro', async (formulario) => {
    const { nombre, correo, contrasena } = Object.fromEntries(new FormData(formulario));
    entrar(await api.pedir('registro', { metodo: 'POST', datos: { nombre, correo, contrasena } }));
    formulario.reset();
});

enviarFormulario('#formMascota', async (formulario, estado) => {
    const foto = $('#mascotaFoto').files[0];
    if (foto && foto.size > 2 * 1024 * 1024) {
        throw new Error('La foto pesa más de 2 MB');
    }
    await api.pedir('mascotas', { metodo: 'POST', formulario: new FormData(formulario) });
    formulario.reset();
    mostrarEstado(estado, 'Mascota registrada', 'exito');
    cargarMascotas();
});

enviarFormulario('#formCita', async (formulario, estado) => {
    const { mascotaId, servicioId, fecha, hora, urgente, notas } = Object.fromEntries(new FormData(formulario));
    const datos = {
        mascotaId: Number(mascotaId),
        servicioId: Number(servicioId),
        fecha,
        hora,
        notas: urgente === 'si' ? `URGENTE. ${notas}` : notas
    };
    await api.pedir('citas', { metodo: 'POST', datos });
    formulario.reset();
    mostrarEstado(estado, 'Cita agendada', 'exito');
    cargarCitas();
});

$('#buscarServicio').addEventListener('input', (event) => {
    const texto = event.target.value.trim().toLowerCase();
    pintarServicios(servicios.filter(({ nombre }) => nombre.toLowerCase().includes(texto)));
});

$('#mascotaFecha').max = fechaHoy();
$('#citaFecha').min = fechaHoy();

$('#citaFecha').addEventListener('change', (event) => {
    const dia = new Date(`${event.target.value}T12:00`).getDay();
    event.target.setCustomValidity(dia === 0 ? 'Los domingos no abrimos' : '');
});

$('#btnSalir').addEventListener('click', () => {
    Sesion.cerrar();
    actualizarVista();
    window.scrollTo({ top: 0, behavior: 'smooth' });
});

cargarServicios();
actualizarVista();
