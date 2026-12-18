/* tab-box gives til diven i order-details.html, som indeholder tab-buttons
(som indeholder nav-option elementerne) og tab-content */
const box = document.querySelector('.tab-box');
/* nav-option gives til knapperne, som repræsenterer de forskellige tabs */
const buttons = box.querySelectorAll('.nav-option');
/* tab-content er det indhold, vi kun vil se, hvis dets associerede tab er valgt */
const contents = box.querySelectorAll('.tab-content');

/* buttons er en NodeList, som har metoden forEach(), som kalder dens callback funktion
1 gang for hver af listens elementer. Vi giver callback funktionen parameteret btn med,
som repræsenterer det element i listen vi er nået til */
buttons.forEach((btn) => {
    /* Vi giver btn en event listener, som kalder callback funktionen hver gang
    knappen registrerer et klik */
    btn.addEventListener('click', () => {
        /* Vi definerer en streng, targetId, som sættes til en værdi fra btn's dataset.
        Den sættes i html med data-tab="" */
        const targetId = btn.dataset.tab;
        /* Vi gennemgår alle knapper og contents for at fjerne active fra deres
        klasselister og sætte dens aria-selected-attribut til false. Sådan gør vi klar
        til at sætte den rigtige tab til active og selected */
        buttons.forEach((b) => {
            b.classList.remove('active');
            b.setAttribute('aria-selected', 'false');
        });
        contents.forEach((c) => c.classList.remove('active'));
        /* Nu kan vi give den klikkede knap active-klassen og gøre den selected */
        btn.classList.add('active');
        btn.setAttribute('aria-selected', 'true');
        /* Her finder vi det content med id lig med targetId-variablen, så vi også
        kan give den active-klassen */
        box.querySelector(`#${targetId}`).classList.add('active');
    });
});
