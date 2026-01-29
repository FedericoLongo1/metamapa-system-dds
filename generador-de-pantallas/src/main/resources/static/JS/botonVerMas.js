const BATCH = 3;

function loadMoreFacts() {
    const btn = document.getElementById('loadMoreBtn');
    const hidden = document.querySelectorAll('#pendingFacts .fact-card.is-hidden');
    if (hidden.length === 0) {
        btn?.closest('.load-more-container')?.remove();
        return;
    }
    const take = Math.min(BATCH, hidden.length);
    for (let i = 0; i < take; i++) hidden[i].classList.remove('is-hidden');

    if (document.querySelectorAll('#pendingFacts .fact-card.is-hidden').length === 0) {
        btn?.closest('.load-more-container')?.remove();
    }
}

