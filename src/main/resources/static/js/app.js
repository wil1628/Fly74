// JavaScript centralizado para Fly74

// Alterna la visibilidad de la contraseña en los formularios de autenticación.
// Plantillas: templates/auth/login.html, templates/auth/registro.html y templates/auth/resetear-contrasena.html.
function togglePass(inputId = 'passInput', iconId = 'passEye') {
    const inp = document.getElementById(inputId);
    const ico = document.getElementById(iconId);
    if (!inp || !ico) return;

    if (inp.type === 'password') {
        inp.type = 'text';
        ico.className = 'bi bi-eye-slash';
    } else {
        inp.type = 'password';
        ico.className = 'bi bi-eye';
    }
}

// Calcula el nivel de seguridad de una contraseña.
// Plantilla: templates/auth/registro.html.
function getPasswordStrength(value) {
    let score = 0;

    if (value.length >= 8) score++;
    if (value.length >= 12) score++;
    if (/[a-z]/.test(value)) score++;
    if (/[A-Z]/.test(value)) score++;
    if (/\d/.test(value)) score++;
    if (/[^A-Za-z\d]/.test(value)) score++;

    if (value.length === 0) {
        return { width: '0%', color: '#6c757d', label: '' };
    }

    if (score <= 2) return { width: '20%', color: '#bc4749', label: 'Muy débil' };
    if (score <= 3) return { width: '40%', color: '#e67e22', label: 'Débil' };
    if (score <= 4) return { width: '60%', color: '#f1c40f', label: 'Regular' };
    if (score <= 5) return { width: '80%', color: '#a7c957', label: 'Fuerte' };
    return { width: '100%', color: '#386641', label: 'Muy fuerte ✓' };
}

// Actualiza la barra visual de seguridad de la contraseña.
// Plantillas: templates/auth/registro.html y templates/auth/resetear-contrasena.html.
function updatePasswordStrength(inputId = 'passInput', fillId = 'strengthFill', textId = 'strengthText') {
    const input = document.getElementById(inputId);
    const fill = document.getElementById(fillId);
    const text = document.getElementById(textId);

    if (!input) return;

    const value = input.value;
    const strength = getPasswordStrength(value);

    if (!fill || !text) return;

    fill.style.width = strength.width;
    fill.style.background = strength.color;

    if (value.length === 0) {
        text.textContent = '';
        text.style.color = '#6c757d';
        return;
    }

    text.textContent = 'Seguridad: ' + strength.label;
    text.style.color = strength.color;
}

// Inicializa la comprobación de seguridad de contraseña al escribir.
// Plantillas: templates/auth/registro.html y templates/auth/resetear-contrasena.html.
function setupPasswordStrength(inputId, fillId, textId) {
    const input = document.getElementById(inputId);
    if (!input) return;

    input.addEventListener('input', function () {
        updatePasswordStrength(inputId, fillId, textId);
    });

    updatePasswordStrength(inputId, fillId, textId);
}

// Muestra una vista previa de una imagen al cargar un archivo.
// Plantillas: templates/perfil/admin.html, templates/perfil/piloto.html, templates/admin/pilotos/formulario.html y templates/admin/aeropuertos/formulario.html.
function attachImagePreview(inputId, previewId, previewContainerId) {
    const input = document.getElementById(inputId);
    const preview = document.getElementById(previewId);
    const container = previewContainerId ? document.getElementById(previewContainerId) : null;
    if (!input || !preview) return;

    input.addEventListener('change', function (e) {
        const file = e.target.files[0];
        if (!file) return;

        const reader = new FileReader();
        reader.onload = function (event) {
            preview.src = event.target.result;
            if (container) {
                container.style.display = 'block';
            }
        };
        reader.readAsDataURL(file);
    });
}

// Activa todas las vistas previas de imagen disponibles en la aplicación.
// Plantillas: templates/perfil/admin.html, templates/perfil/piloto.html, templates/admin/pilotos/formulario.html y templates/admin/aeropuertos/formulario.html.
function setupImagePreviews() {
    attachImagePreview('adminFotoInput', 'adminPreviewImg', 'adminPreview');
    attachImagePreview('fotoInput', 'previewImg', 'preview');
    attachImagePreview('fotoPreviewInput', 'fotoPreviewImg', 'fotoPreview');
    attachImagePreview('previewInput', 'previewImg', 'preview');
}

// Simula la apariencia visual de una tarjeta al completar los campos de pago.
// Plantilla: templates/reservas/pago.html.
function setupCardPaymentPreview() {
    const cardNumber = document.getElementById('cardNumber');
    const cardDisplay = document.getElementById('cardDisplay');
    const cardName = document.getElementById('cardName');
    const nameDisplay = document.getElementById('nameDisplay');
    const cardExp = document.getElementById('cardExp');
    const expDisplay = document.getElementById('expDisplay');

    if (cardNumber && cardDisplay) {
        cardNumber.addEventListener('input', function (e) {
            let value = e.target.value.replace(/\D/g, '').substring(0, 16);
            e.target.value = value.replace(/(.{4})/g, '$1 ').trim();
            cardDisplay.textContent = (value + '................').substring(0, 16)
                .replace(/(.{4})/g, '$1 ').trim()
                .replace(/\./g, '•');
        });
    }

    if (cardName && nameDisplay) {
        cardName.addEventListener('input', function (e) {
            nameDisplay.textContent = e.target.value.toUpperCase() || 'NOMBRE APELLIDO';
        });
    }

    if (cardExp && expDisplay) {
        cardExp.addEventListener('input', function (e) {
            let value = e.target.value.replace(/\D/g, '').substring(0, 4);
            if (value.length >= 3) {
                value = value.substring(0, 2) + '/' + value.substring(2);
            }
            e.target.value = value;
            expDisplay.textContent = value || 'MM/AA';
        });
    }
}

// Completa automáticamente los datos del usuario al seleccionar un piloto.
// Plantilla: templates/admin/pilotos/formulario.html.
function setupPilotUserFields() {
    const select = document.getElementById('usuarioSelect');
    if (!select) return;

    const fillUserData = function () {
        const option = select.options[select.selectedIndex];
        document.getElementById('inputNombre').value = option.dataset.nombre || '';
        document.getElementById('inputApellidos').value = option.dataset.apellidos || '';
        document.getElementById('inputEmail').value = option.dataset.email || '';
        document.getElementById('inputTelefono').value = option.dataset.telefono || '';
    };

    select.addEventListener('change', fillUserData);
    if (select.value && !document.getElementById('inputNombre').value) {
        fillUserData();
    }
}

// Convierte automáticamente la matrícula a mayúsculas al escribir.
// Plantilla: templates/admin/aeronaves/formulario.html.
function setupAeronaveInput() {
    const matricula = document.getElementById('matricula');
    if (!matricula) return;
    matricula.addEventListener('input', function () {
        this.value = this.value.toUpperCase();
    });
}

// Agrega efectos visuales al pasar el cursor sobre las tarjetas de vuelos.
// Plantilla: templates/public/vuelos.html.
function setupCardHoverEffects() {
    document.querySelectorAll('.card-vuelo').forEach(card => {
        card.addEventListener('mouseenter', function () {
            this.style.transform = 'translateY(-8px)';
            this.style.boxShadow = '0 18px 40px rgba(56,102,65,.18)';
        });
        card.addEventListener('mouseleave', function () {
            this.style.transform = 'translateY(0)';
            this.style.boxShadow = '';
        });
    });
}

// Activa la animación de aparición al hacer scroll en elementos con clase reveal.
// Plantillas: templates/public/home.html, templates/public/destinos.html y templates/public/destino-detalle.html.
function setupRevealObserver() {
    const revealElements = document.querySelectorAll('.reveal');
    if (!revealElements.length) return;

    const observer = new IntersectionObserver(entries => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                entry.target.classList.add('visible');
                observer.unobserve(entry.target);
            }
        });
    }, { threshold: 0.1 });

    revealElements.forEach(el => observer.observe(el));
}

// Controla la visibilidad y validación de la fecha de regreso en la cotización.
// Plantilla: templates/public/cotizacion.html.
function setupCotizacionForm() {
    const regresoGroup = document.getElementById('fechaRegresoGroup');
    const idaInput = document.getElementById('fechaIdaInput');
    const regresoInput = document.getElementById('fechaRegresoInput');
    const tipoRadios = document.querySelectorAll('input[name="tipoVuelo"]');

    if (!regresoGroup || !idaInput || !regresoInput || !tipoRadios.length) return;

    const ahora = new Date();
    const hoy = [
        ahora.getFullYear(),
        String(ahora.getMonth() + 1).padStart(2, '0'),
        String(ahora.getDate()).padStart(2, '0')
    ].join('-');

    idaInput.min = hoy;
    regresoInput.min = idaInput.value || hoy;

    function actualizarFechaRegreso() {
        const idaYRegreso = document.querySelector('input[name="tipoVuelo"]:checked')?.value === 'IDA_Y_REGRESO';
        regresoGroup.style.display = idaYRegreso ? '' : 'none';
        regresoInput.disabled = !idaYRegreso;
        regresoInput.min = idaInput.value || hoy;

        if (!idaYRegreso) {
            regresoInput.value = '';
        } else if (regresoInput.value && regresoInput.value < regresoInput.min) {
            regresoInput.value = '';
        }
    }

    idaInput.addEventListener('change', actualizarFechaRegreso);
    tipoRadios.forEach(radio => radio.addEventListener('change', actualizarFechaRegreso));
    actualizarFechaRegreso();
}

// Inicializa todas las funciones de interacción al cargar el DOM.
// Se ejecuta en todas las plantillas que usan estos componentes.
document.addEventListener('DOMContentLoaded', function () {
    setupPasswordStrength('passInput', 'strengthFill', 'strengthText');
    setupPasswordStrength('regPass', 'regStrengthFill', 'regStrengthText');
    setupImagePreviews();
    setupCardPaymentPreview();
    setupPilotUserFields();
    setupAeronaveInput();
    setupCardHoverEffects();
    setupRevealObserver();
    setupCotizacionForm();
});
