// webapp/assets/js/alerts.js
// Muestra toasts (Bootstrap 5) para las alertas definidas en window.alertsData
// Requiere que Bootstrap JS ya esté cargado (tu footer.jsp lo incluye).

document.addEventListener('DOMContentLoaded', function () {
  const container = document.getElementById('toastsContainer');
  if (!container) return;

  const data = window.alertsData || {};
  // Combina todas las alertas en un único array con prioridad
  const all = []
    .concat(data.upcoming || [])
    .concat(data.noshow || [])
    .concat(data.overdue || [])
    .concat(data.overbooked || [])
    .concat(data.newpatients || []);

  if (all.length === 0) return; // nada que mostrar

  // Mostrar máximo N toasts para no saturar la UI
  const MAX_TOASTS = 6;
  const toShow = all.slice(0, MAX_TOASTS);

  toShow.forEach((msg, idx) => {
    const toastId = 'toastAlert' + idx + '_' + Date.now();
    const toastHtml = `
      <div id="${toastId}" class="toast align-items-center text-bg-light border shadow-sm mb-2" role="alert" aria-live="assertive" aria-atomic="true">
        <div class="d-flex">
          <div class="toast-body">
            ${escapeHtml(msg)}
          </div>
          <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast" aria-label="Close"></button>
        </div>
      </div>
    `;
    // Insertar
    container.insertAdjacentHTML('beforeend', toastHtml);
    const el = document.getElementById(toastId);
    if (el) {
      // Bootstrap toast options: autohide true, delay 8000 ms
      const bsToast = new bootstrap.Toast(el, { autohide: true, delay: 8000 });
      bsToast.show();
    }
  });

  // helper para escapar texto
  function escapeHtml(unsafe) {
    if (!unsafe) return '';
    return String(unsafe)
      .replaceAll('&', '&amp;')
      .replaceAll('<', '&lt;')
      .replaceAll('>', '&gt;')
      .replaceAll('"', '&quot;')
      .replaceAll("'", '&#039;');
  }
});
