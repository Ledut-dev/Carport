const hasShed = document.getElementById('has-shed');
const shedWidthOption = document.getElementById('shed-width-option');
const shedWidthInput = document.getElementById('shedWidth');

function toggleShedWidth() {
const checked = hasShed.checked;
shedWidthOption.hidden = !checked;
shedWidthInput.required = checked;

// Clear the value when unchecked so a stale number isn't submitted
    if (!checked) {
        shedWidthInput.value = '';
    }
}

hasShed.addEventListener('change', toggleShedWidth);

// Run once on load, in case the browser restores the checkbox state (e.g. back button)
toggleShedWidth();