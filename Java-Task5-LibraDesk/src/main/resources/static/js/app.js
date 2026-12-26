document.addEventListener('DOMContentLoaded', () => {
    // Gracefully fall back to monogram cover if an external cover URL fails to load
    document.querySelectorAll('img[data-cover-img]').forEach((img) => {
        const showFallback = () => {
            img.classList.add('hidden');
            const fallback = img.parentElement && img.parentElement.querySelector('.cover-fallback');
            if (fallback) {
                fallback.classList.remove('hidden');
            }
        };
        img.addEventListener('error', showFallback);
        if (img.complete && img.naturalWidth === 0) {
            showFallback();
        }
    });

    // Confirmation prompts for destructive actions
    document.querySelectorAll('form[data-confirm]').forEach((form) => {
        form.addEventListener('submit', (event) => {
            const message = form.getAttribute('data-confirm');
            if (message && !window.confirm(message)) {
                event.preventDefault();
            }
        });
    });

    // Prevent accidental double submissions on POST forms
    document.querySelectorAll('form[method="post"]').forEach((form) => {
        form.addEventListener('submit', (event) => {
            if (event.defaultPrevented) {
                return;
            }
            const submitButton = form.querySelector('button[type="submit"], button:not([type])');
            if (submitButton && !submitButton.disabled) {
                window.setTimeout(() => {
                    submitButton.disabled = true;
                }, 0);
            }
        });
    });
});
