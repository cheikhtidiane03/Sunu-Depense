
document.addEventListener('DOMContentLoaded', function () {

    const alertes = document.querySelectorAll('.alert-success');
    alertes.forEach(function (alerte) {
        setTimeout(function () {
            alerte.style.transition = 'opacity 0.5s';
            alerte.style.opacity = '0';
            setTimeout(function () { alerte.remove(); }, 500);
        }, 4000);
    });

    const formDepense = document.querySelector('form.main-form');
    if (formDepense) {
        formDepense.addEventListener('submit', function (e) {
            const montant = document.getElementById('montant');
            if (montant && parseFloat(montant.value) <= 0) {
                e.preventDefault();
                alert('Le montant doit être strictement supérieur à 0.');
                montant.focus();
            }
        });
    }

    const formInscription = document.querySelector('form.auth-form');
    if (formInscription) {
        const motDePasse = document.getElementById('motDePasse');
        const confirmation = document.getElementById('confirmation');
        if (motDePasse && confirmation) {
            formInscription.addEventListener('submit', function (e) {
                if (motDePasse.value !== confirmation.value) {
                    e.preventDefault();
                    alert('Les mots de passe ne correspondent pas.');
                    confirmation.focus();
                }
            });
        }
    }

});