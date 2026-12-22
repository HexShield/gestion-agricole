// Recherche instantanee dans les tableaux : <input data-search="#idTableau">
document.querySelectorAll('[data-search]').forEach(function (input) {
  input.addEventListener('input', function () {
    var q = input.value.trim().toLowerCase();
    var table = document.querySelector(input.dataset.search);
    if (!table) return;
    table.querySelectorAll('tbody tr:not(.no-filter)').forEach(function (tr) {
      tr.style.display = tr.textContent.toLowerCase().indexOf(q) >= 0 ? '' : 'none';
    });
  });
});

// Confirmation via une fenetre modale : <form data-confirm="Message">
(function () {
  var modalEl = document.getElementById('confirmModal');
  if (!modalEl) return;
  var modal = new bootstrap.Modal(modalEl);
  var pending = null;
  document.querySelectorAll('form[data-confirm]').forEach(function (form) {
    form.addEventListener('submit', function (e) {
      if (form.dataset.confirmed) return;
      e.preventDefault();
      pending = form;
      modalEl.querySelector('.confirm-text').textContent = form.dataset.confirm;
      modal.show();
    });
  });
  modalEl.querySelector('.confirm-ok').addEventListener('click', function () {
    if (!pending) return;
    pending.dataset.confirmed = '1';
    modal.hide();
    pending.submit();
  });
})();

// Les messages de succes disparaissent seuls
setTimeout(function () {
  document.querySelectorAll('.alert-success.auto-hide').forEach(function (a) {
    bootstrap.Alert.getOrCreateInstance(a).close();
  });
}, 4000);
