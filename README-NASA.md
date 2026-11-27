# Mars Explorer

Application Jetpack Compose / MVVM avec Retrofit, Flow et StateFlow.
MainActivity ouvre nasa/ui/NasaApp. L’ancien code MovieRecap reste hors du parcours NASA.

## Source de données
Client : nasa/data/MarsClient.kt
Base : https://mars.nasa.gov/api/

Liste :
GET v1/raw_image_items/?condition_1=msl:mission&condition_2=1000:sol:in&page=0&per_page=25&order=id%20asc

Détail :
GET v1/raw_image_items/?condition_1=259238:id

Cette API publique ne demande pas de clé. La clé locale de l’ancien service
n’est plus transmise ni intégrée dans BuildConfig. Sa propriété locale n’est pas supprimée.

## Missions et filtres
- Curiosity : msl, sol martien de 0 à 5058 inclus.
- InSight : insight, sol martien de 0 à 1436 inclus.
- Recherche par sol : condition_2=<sol>:sol:in.
- Recherche par date terrestre UTC : condition_2=<date>:date_taken:gte,
  condition_3=<lendemain>:date_taken:lt.
- Pagination à partir de zéro côté API, 25 entrées par page ; boutons Précédent/Suivant et numéro de page côté interface. Suivant suit le champ more.
- Chaque changement remplace les photos affichées et revient en haut de la grille. Le filtre caméra concerne la page courante et se réinitialise au changement de page.
- Pendant le chargement, les boutons sont désactivés. En cas d’échec, la page affichée est conservée et Réessayer relance exactement la page demandée.
- La réponse contient items, more et total. Mapping de https_url/url, instrument,
  date_taken, date_received, title, description et image_credit.
- Un appel par identifiant actualise la fiche détail. En cas d’erreur, l’aperçu reste
  visible avec un message et une nouvelle tentative.

Tests réseau du 30 octobre 2026 : Curiosity sol 1000 = 870 entrées ;
photo 259238 = sol 1000, CHEMCAM_RMI, prise le 2015-05-30.
InSight contient 6668 entrées au total dans le jeu de données testé, mais aucune au sol 1000.

## Parcours
1. Curiosity ou InSight, sol ou date valide.
2. Galerie, filtre par caméra de la page, nombre de résultats et navigation Précédent/Suivant.
3. Image avec zoom, métadonnées, description, crédits et lien vers l’original.

Les photos et leurs informations sont chargées directement depuis le service NASA.

## Architecture et validation
- nasa/domain : modèles, validation et contrat du repository.
- nasa/data : client Retrofit, DTO Gson, mapping et repository Flow sur Dispatchers.IO.
- nasa/ui : ViewModel partagé, navigation et écrans.
- Les requêtes sont annulables et limitées à 20 secondes ; erreurs et résultats vides sont gérés.
- SavedStateHandle conserve la photo sélectionnée et permet de réactualiser sa fiche.

Vérification Windows :
    .\\gradlew.bat :app:testDebugUnitTest :app:assembleDebug

Tests : validation, mapping du JSON réel, missions, paramètres de date/sol,
pagination, détails et URL Retrofit sans api_key.
