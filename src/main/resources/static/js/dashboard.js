// Real-time clock update
function updateClock() {
    const el = document.getElementById('serverTime');
    if (!el) return;
    const now = new Date();
    const formatted = now.toLocaleDateString('en-GB', {
        day: '2-digit', month: 'short', year: 'numeric'
    }) + ', ' + now.toLocaleTimeString('en-GB');
    el.textContent = formatted;
}
setInterval(updateClock, 1000);