/* PayNest shared JavaScript. Owner: Member A (Sai). Keep it tiny. */
document.addEventListener('DOMContentLoaded', function () {
  // Any button with data-pn-print prints the page (receipts, statements, reports).
  document.querySelectorAll('[data-pn-print]').forEach(function (btn) {
    btn.addEventListener('click', function () { window.print(); });
  });

  // Success messages fade out after 6 seconds; error messages stay until closed.
  document.querySelectorAll('.alert-success[data-pn-autoclose]').forEach(function (el) {
    setTimeout(function () { bootstrap.Alert.getOrCreateInstance(el).close(); }, 6000);
  });
});
