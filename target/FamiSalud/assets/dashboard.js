// archivo: webapp/assets/js/dashboard.js
// Animación simple para contadores: leer data-target y contar animado hasta ese valor.
// No depende de librerías externas.

document.addEventListener("DOMContentLoaded", function () {
  // Anima todos los elementos que tengan data-target
  const elements = document.querySelectorAll("[data-target]");
  elements.forEach(el => {
    const target = parseInt(el.getAttribute("data-target")) || 0;
    animateCount(el, target, 800);
  });

  function animateCount(el, target, duration) {
    const start = 0;
    const range = target - start;
    if (range === 0) {
      el.textContent = target;
      return;
    }
    let startTime = null;
    function step(timestamp) {
      if (!startTime) startTime = timestamp;
      const progress = Math.min((timestamp - startTime) / duration, 1);
      const value = Math.floor(progress * range + start);
      el.textContent = value;
      if (progress < 1) {
        window.requestAnimationFrame(step);
      } else {
        el.textContent = target; // asegurar valor final exacto
      }
    }
    window.requestAnimationFrame(step);
  }
});
