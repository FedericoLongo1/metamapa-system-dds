// /JS/navegacion.js
(() => {
    function goToResultados(q) {
        const url = new URL('/coleccionesSugeridas', window.location.origin);
        if (q && q.trim().length) url.searchParams.set('q', q.trim());
        window.location.href = url.toString();
    }

    function initNavbarSearch() {
        const cont = document.querySelector('.search-container');
        if (!cont || cont.__searchBound) return;
        cont.__searchBound = true;

        const input = cont.querySelector('input');
        const icon  = cont.querySelector('.search-icon');
        if (!input) return;

        input.setAttribute('aria-label', 'Buscar colecciones por título');

        // Completar con ?q= de la URL si existe (útil en /coleccionesSugeridas)
        const params = new URLSearchParams(window.location.search);
        const q = params.get('q');
        if (q && !input.value) input.value = q;

        let t;
        input.addEventListener('keydown', (e) => {
            if (e.key !== 'Enter') return;
            goToResultados(input.value);
        });

        icon?.addEventListener('click', () => goToResultados(input.value));
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', initNavbarSearch);
    } else {
        initNavbarSearch();
    }
})();
