/* SGC - Trofeos Sánchez | Comportamiento de interfaz (basado en el prototipo) */
(function () {
  const tema = localStorage.getItem('sgc-tema');
  if (tema) document.documentElement.setAttribute('data-theme', tema);
})();

function iconos() { if (window.lucide) lucide.createIcons(); }

function toggleTheme() {
  const html = document.documentElement;
  const nuevo = html.getAttribute('data-theme') === 'dark' ? 'light' : 'dark';
  html.setAttribute('data-theme', nuevo);
  localStorage.setItem('sgc-tema', nuevo);
  const btn = document.getElementById('theme-toggle-btn');
  if (btn) btn.innerHTML = nuevo === 'dark' ? '<i data-lucide="sun"></i>' : '<i data-lucide="moon"></i>';
  iconos();
}

function closeAllDropdowns() {
  document.querySelectorAll('.dropdown').forEach(d => d.classList.add('hidden'));
}

function toggleDropdown(id, ev) {
  if (ev) ev.stopPropagation();
  const el = document.getElementById(id);
  const oculto = el.classList.contains('hidden');
  closeAllDropdowns();
  if (oculto) el.classList.remove('hidden');
}

function toggleSidebarCollapse() {
  document.getElementById('sidebar-nav').classList.toggle('collapsed');
}

function toggleMobileSidebar(force) {
  const sb = document.getElementById('sidebar-nav');
  const ov = document.getElementById('sidebar-overlay');
  if (!sb || !ov) return;
  const abrir = typeof force === 'boolean' ? force : !sb.classList.contains('mobile-open');
  sb.classList.toggle('mobile-open', abrir);
  ov.classList.toggle('show', abrir);
}

document.addEventListener('click', e => {
  if (!e.target.closest('.dropdown')) closeAllDropdowns();
});
document.addEventListener('keydown', e => { if (e.key === 'Escape') closeAllDropdowns(); });
document.addEventListener('DOMContentLoaded', () => {
  if (document.documentElement.getAttribute('data-theme') === 'dark') {
    const btn = document.getElementById('theme-toggle-btn');
    if (btn) btn.innerHTML = '<i data-lucide="sun"></i>';
  }
  iconos();
});

/* ---------- Filtros que actualizan listado y panel sin recargar (RF-FAC, PAG, CAT, PROV, PROD) ---------- */
function moneda(valor) {
  return '$ ' + valor.toLocaleString('es-EC', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}

document.addEventListener('DOMContentLoaded', () => {
  document.querySelectorAll('form.filtro-vivo').forEach(form => {
    const destino = document.getElementById(form.dataset.destino);
    if (!destino) return;
    let pendiente;
    const actualizar = () => {
      const url = form.action + '?' + new URLSearchParams(new FormData(form)).toString();
      fetch(url, { credentials: 'same-origin' })
        .then(r => r.text())
        .then(html => {
          const doc = new DOMParser().parseFromString(html, 'text/html');
          const nuevo = doc.getElementById(form.dataset.destino);
          const error = doc.querySelector('.content > .alert-error');
          document.querySelectorAll('.content > .alert-error').forEach(a => a.remove());
          if (error) form.closest('.card').before(error);
          if (nuevo) { destino.innerHTML = nuevo.innerHTML; history.replaceState(null, '', url); iconos(); }
          else { window.location = url; }
        })
        .catch(() => form.submit());
    };
    form.addEventListener('change', () => { clearTimeout(pendiente); pendiente = setTimeout(actualizar, 250); });
    form.querySelectorAll('input[type=text], input:not([type])').forEach(i =>
      i.addEventListener('input', () => { clearTimeout(pendiente); pendiente = setTimeout(actualizar, 400); }));
    form.addEventListener('submit', e => { e.preventDefault(); actualizar(); });
  });
});

/* ---------- Confirmación de acciones de baja (RF-CAT-05/06, RF-PROV-05, RF-PROD-05) ---------- */
document.addEventListener('submit', e => {
  const mensaje = e.target.dataset.confirmar;
  if (!mensaje) return;
  if (!confirm(mensaje)) { e.preventDefault(); return; }
  if (e.target.elements.confirmado) e.target.elements.confirmado.value = '1';
});

/* ---------- Detalle de factura: agregar/quitar ítems y recalcular el total (RF-FAC-01) ---------- */
function iniciarDetalleFactura() {
  const cuerpo = document.querySelector('#detalle tbody');
  const plantilla = document.getElementById('fila-item');
  const totalEl = document.getElementById('total-factura');
  if (!cuerpo || !plantilla) return;

  const recalcular = () => {
    let total = 0;
    cuerpo.querySelectorAll('tr.item').forEach(fila => {
      const cant = parseFloat(fila.querySelector('[name=cantidad]').value) || 0;
      const prec = parseFloat(fila.querySelector('[name=precio]').value) || 0;
      const sub = Math.round(cant * prec * 100) / 100;
      fila.querySelector('.subtotal').textContent = moneda(sub);
      total += sub;
    });
    totalEl.textContent = moneda(total);
    const campo = document.getElementById('total-factura-campo');
    if (campo) campo.value = moneda(total);
  };

  const agregar = () => {
    cuerpo.appendChild(plantilla.content.cloneNode(true));
    iconos();
    recalcular();
  };

  cuerpo.addEventListener('input', recalcular);
  cuerpo.addEventListener('change', e => {
    if (e.target.name === 'producto') {
      const opcion = e.target.selectedOptions[0];
      const precio = e.target.closest('tr').querySelector('[name=precio]');
      if (opcion && opcion.dataset.precio && !precio.value) precio.value = parseFloat(opcion.dataset.precio).toFixed(2);
      const cant = e.target.closest('tr').querySelector('[name=cantidad]');
      if (!cant.value) cant.value = 1;
    }
    recalcular();
  });
  cuerpo.addEventListener('click', e => {
    const boton = e.target.closest('.quitar');
    if (!boton) return;
    if (cuerpo.querySelectorAll('tr.item').length > 1) boton.closest('tr').remove();
    else alert('La factura debe tener al menos un ítem de detalle.');
    recalcular();
  });
  document.getElementById('agregar-item').addEventListener('click', agregar);

  if (!cuerpo.querySelector('tr.item')) agregar();
  recalcular();
}

/* ---------- Formulario de pago: campos según la forma de pago (RF-PAG-01 CA-06) ---------- */
function iniciarFormularioPago() {
  const forma = document.getElementById('pago-forma');
  const factura = document.getElementById('pago-factura');
  const monto = document.getElementById('pago-monto');
  const ayuda = document.getElementById('pago-saldo');
  const campoSaldo = document.getElementById('pago-saldo-campo');
  if (!forma) return;

  const mostrarCampos = () => {
    document.querySelectorAll('.campo-forma').forEach(c => {
      const visible = c.dataset.forma === forma.value;
      c.style.display = visible ? '' : 'none';
      c.querySelectorAll('input').forEach(i => { i.disabled = !visible; });
    });
  };
  const mostrarSaldo = () => {
    const op = factura.selectedOptions[0];
    if (op && op.dataset.saldo) {
      const saldo = parseFloat(op.dataset.saldo);
      monto.max = saldo.toFixed(2);
      ayuda.innerHTML = 'Máximo <b>' + moneda(saldo) + '</b>';
      if (campoSaldo) campoSaldo.value = moneda(saldo);
    } else {
      monto.removeAttribute('max');
      ayuda.textContent = 'Menor o igual al saldo';
      if (campoSaldo) campoSaldo.value = '—';
    }
  };
  forma.addEventListener('change', mostrarCampos);
  factura.addEventListener('change', mostrarSaldo);
  forma.form.addEventListener('reset', () => setTimeout(() => {
    mostrarCampos(); mostrarSaldo();
    const nombre = forma.form.querySelector('.dz-archivo'); if (nombre) nombre.textContent = '';
  }));
  mostrarCampos();
  mostrarSaldo();
}

/* ---------- Ventanas modales de formulario ---------- */
function abrirModal(id) {
  const m = document.getElementById(id);
  if (!m) return;
  m.hidden = false;
  const campo = m.querySelector('input:not([type=hidden]):not([readonly]), select');
  if (campo) setTimeout(() => campo.focus(), 50);
}
function cerrarModal(id) {
  const m = document.getElementById(id);
  if (!m) return;
  if (m.dataset.volver) { window.location.href = m.dataset.volver; return; } // al editar, vuelve al listado
  m.hidden = true;
}
document.addEventListener('keydown', e => {
  if (e.key !== 'Escape') return;
  document.querySelectorAll('.modal-bg:not([hidden])[id]').forEach(m => cerrarModal(m.id));
});
document.addEventListener('mousedown', e => {
  if (e.target.classList && e.target.classList.contains('modal-bg') && e.target.id) cerrarModal(e.target.id);
});
document.addEventListener('DOMContentLoaded', () => {
  const abierto = document.querySelector('.modal-bg:not([hidden])[id]');
  if (abierto) abrirModal(abierto.id);
});

/* ---------- Pestañas (Listado / Registrar) ---------- */
function mostrarPestana(boton, inicial) {
  const grupo = boton.closest('.role-tabs');
  grupo.querySelectorAll('.role-tab').forEach(t => {
    const activa = t === boton;
    t.classList.toggle('active', activa);
    const panel = document.getElementById(t.dataset.panel);
    if (panel) panel.hidden = !activa;
  });
  if (!inicial && boton.dataset.hash) history.replaceState(null, '', '#' + boton.dataset.hash);
}
document.addEventListener('DOMContentLoaded', () => {
  document.querySelectorAll('.role-tabs').forEach(grupo => {
    const pestanas = [...grupo.querySelectorAll('.role-tab')];
    pestanas.forEach(t => t.addEventListener('click', () => mostrarPestana(t)));
    const porHash = pestanas.find(t => t.dataset.hash && '#' + t.dataset.hash === location.hash);
    const inicial = grupo.querySelector('.role-tab[data-forzar]') || porHash || grupo.querySelector('.role-tab.active') || pestanas[0];
    if (inicial) mostrarPestana(inicial, true);
  });
});

/* ---------- Zona para adjuntar archivos (dropzone) ---------- */
document.addEventListener('DOMContentLoaded', () => {
  document.querySelectorAll('label.dropzone').forEach(zona => {
    const input = zona.querySelector('input[type=file]');
    const nombre = zona.querySelector('.dz-archivo');
    if (!input) return;
    const mostrar = () => { if (nombre) nombre.textContent = input.files.length ? 'Archivo seleccionado: ' + input.files[0].name : ''; };
    input.addEventListener('change', mostrar);
    ['dragenter', 'dragover'].forEach(ev => zona.addEventListener(ev, e => { e.preventDefault(); zona.classList.add('sobre'); }));
    ['dragleave', 'drop'].forEach(ev => zona.addEventListener(ev, e => { e.preventDefault(); zona.classList.remove('sobre'); }));
    zona.addEventListener('drop', e => {
      if (e.dataTransfer.files.length) { input.files = e.dataTransfer.files; mostrar(); }
    });
  });
});
