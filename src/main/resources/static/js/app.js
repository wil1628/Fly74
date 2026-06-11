// JavaScript centralizado para Fly74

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

function setupPasswordStrength(inputId, fillId, textId) {
    const input = document.getElementById(inputId);
    if (!input) return;

    input.addEventListener('input', function () {
        updatePasswordStrength(inputId, fillId, textId);
    });

    updatePasswordStrength(inputId, fillId, textId);
}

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

function setupImagePreviews() {
    attachImagePreview('adminFotoInput', 'adminPreviewImg', 'adminPreview');
    attachImagePreview('fotoInput', 'previewImg', 'preview');
    attachImagePreview('fotoPreviewInput', 'fotoPreviewImg', 'fotoPreview');
    attachImagePreview('previewInput', 'previewImg', 'preview');
}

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

function setupAeronaveInput() {
    const matricula = document.getElementById('matricula');
    if (!matricula) return;
    matricula.addEventListener('input', function () {
        this.value = this.value.toUpperCase();
    });
}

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

document.addEventListener('DOMContentLoaded', function () {
    setupPasswordStrength('passInput', 'strengthFill', 'strengthText');
    setupPasswordStrength('regPass', 'regStrengthFill', 'regStrengthText');
    setupImagePreviews();
    setupCardPaymentPreview();
    setupPilotUserFields();
    setupAeronaveInput();
    setupCardHoverEffects();
    setupRevealObserver();
});
