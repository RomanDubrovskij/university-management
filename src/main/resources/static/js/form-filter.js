document.addEventListener('DOMContentLoaded', function () {
    const filterForm = document.querySelector('form.controls-section');

    function cleanEmptyFields(form) {
        const inputs = form.querySelectorAll('input:not([type="hidden"]):not([type="submit"])');
        inputs.forEach(input => {
            if (!input.value.trim()) {
                input.disabled = true;
            }
        });

        const selects = form.querySelectorAll('select');
        selects.forEach(select => {
            if ((select.value === "" || select.value === "all") && select.name !== 'size') {
                select.disabled = true;
            }
        });
    }

    if (filterForm) {
        filterForm.addEventListener('submit', function () {
            cleanEmptyFields(this);
        });

        window.submitFilterForm = function() {
            cleanEmptyFields(filterForm);
            filterForm.submit();
        };
    }
});

window.onpageshow = function (event) {
    document.querySelectorAll('form.controls-section input, form.controls-section select').forEach(el => {
        el.disabled = false;
    });
};