const hasShed = document.getElementById('has-shed');

// Everything that should only be visible/required when a shed is wanted
const shedOptions = [
    document.getElementById('shed-depth-option'),
    document.getElementById('shed-width-option')
];

function toggleShedOptions() {
    const checked = hasShed.checked;

    shedOptions.forEach(option => {
        option.hidden = !checked;

        option.querySelectorAll('input').forEach(input => {
            input.required = checked;

            // Clear values when unchecked so stale data isn't submitted
            if (!checked) {
                if (input.type === 'radio') {
                    input.checked = false;
                } else {
                    input.value = '';
                }
            }
        });
    });
}

hasShed.addEventListener('change', toggleShedOptions);

// Run once on load, in case the browser restores the checkbox state
toggleShedOptions();