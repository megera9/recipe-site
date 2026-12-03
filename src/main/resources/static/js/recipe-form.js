// Динамические строки состава и шагов в форме рецепта.
// Spring связывает поля по именам вида ingredients[0].amount, поэтому
// после добавления/удаления строк индексы пересчитываются по порядку.
(function () {
    function reindex(container, listName) {
        var rows = container.querySelectorAll('.dyn-row');
        rows.forEach(function (row, index) {
            row.querySelectorAll('[name]').forEach(function (el) {
                el.name = el.name.replace(new RegExp(listName + '\\[\\d+\\]'), listName + '[' + index + ']');
            });
            row.querySelectorAll('[id]').forEach(function (el) {
                el.id = el.id.replace(new RegExp(listName + '\\d+'), listName + index);
            });
            var num = row.querySelector('.step-num');
            if (num) {
                num.textContent = index + 1;
            }
        });
    }

    function clearRow(row) {
        row.querySelectorAll('input, textarea').forEach(function (el) { el.value = ''; });
        row.querySelectorAll('select').forEach(function (el) { el.selectedIndex = 0; });
        row.querySelectorAll('.field-error').forEach(function (el) { el.remove(); });
        row.querySelectorAll('.invalid').forEach(function (el) { el.classList.remove('invalid'); });
    }

    function setup(containerId, addButtonId, listName) {
        var container = document.getElementById(containerId);
        var addButton = document.getElementById(addButtonId);
        if (!container || !addButton) {
            return;
        }

        addButton.addEventListener('click', function () {
            var rows = container.querySelectorAll('.dyn-row');
            var copy = rows[rows.length - 1].cloneNode(true);
            clearRow(copy);
            container.appendChild(copy);
            reindex(container, listName);
            var first = copy.querySelector('select, input, textarea');
            if (first) {
                first.focus();
            }
        });

        container.addEventListener('click', function (event) {
            var button = event.target.closest('.remove-row');
            if (!button) {
                return;
            }
            var row = button.closest('.dyn-row');
            if (container.querySelectorAll('.dyn-row').length > 1) {
                row.remove();
            } else {
                clearRow(row); // последнюю строку не удаляем, а очищаем
            }
            reindex(container, listName);
        });
    }

    setup('ingredient-rows', 'add-ingredient', 'ingredients');
    setup('step-rows', 'add-step', 'steps');
})();
