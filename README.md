# Mars Explorer

Application Android permettant d’explorer les photographies brutes de Mars publiées par la NASA. Choisissez une mission et un jour, parcourez les résultats, puis ouvrez une photo pour consulter ses informations.


<img width="366" height="752" alt="Capture d&#39;écran 2026-11-26 161934" src="https://github.com/user-attachments/assets/0031b3c0-ca41-4a04-b84d-811f83e8874e" />
<img width="342" height="737" alt="Capture d&#39;écran 2026-11-27 102336" src="https://github.com/user-attachments/assets/c0a279ab-866f-4b6e-ad3b-5a81a7458296" />
<img width="347" height="738" alt="Capture d&#39;écran 2026-11-27 102361" src="https://github.com/user-attachments/assets/b172ca7b-2603-4ecc-9b41-95a098b59ab3" />


## Fonctionnalités

- Recherche par mission : **Curiosity** ou **InSight**.
- Recherche par sol martien ou par date terrestre au format `AAAA-MM-JJ`.
- Validation du sol : de **0 à 5058** pour Curiosity et de **0 à 1436** pour InSight, bornes incluses.
- Galerie paginée de 25 photos, avec boutons **Précédent** et **Suivant**.
- Filtre par caméra sur la page affichée.
- Fiche détaillée avec photo, zoom, informations de prise de vue, description, crédit et lien vers l’image originale.
- Gestion du chargement, des résultats vides et des erreurs, avec nouvelle tentative.

InSight est un atterrisseur martien. Les limites de sol ci-dessus sont les valeurs configurées dans l’application.

## Technologies

- Kotlin et Jetpack Compose avec Material 3
- Architecture MVVM, ViewModel, Coroutines, Flow et StateFlow
- Navigation Compose
- Retrofit et Gson pour les appels et le décodage JSON
- Coil pour le chargement des images
- JUnit pour les tests unitaires

## Installation et lancement

### Prérequis

- Android Studio avec le SDK Android **API 37**
- JDK **17**
- Un appareil ou émulateur Android **API 29 ou supérieur**
- Une connexion Internet pour charger les photos

### Démarrage

1. Clonez le dépôt :

   ```bash
   git clone https://github.com/johannvig/NASA-Mars-Rover-Explorer.git
   ```

2. Ouvrez le dossier du projet dans Android Studio et laissez Gradle se synchroniser.
3. Sélectionnez un appareil ou démarrez un émulateur.
4. Lancez la configuration **app**.

L’application utilise l’API publique des images brutes de la NASA : **aucune clé API n’est nécessaire**.

## Utilisation

1. Sélectionnez Curiosity ou InSight.
2. Choisissez un sol martien ou une date terrestre, puis lancez la recherche.
3. Parcourez la galerie avec les boutons de pagination. Le filtre caméra s’applique uniquement à la page courante et se réinitialise au changement de page.
4. Touchez une photo pour voir sa fiche, zoomer ou ouvrir l’image originale.

## API NASA

Base : [https://mars.nasa.gov/api/](https://mars.nasa.gov/api/)

Exemple de liste pour Curiosity au sol 1000 :

```text
GET https://mars.nasa.gov/api/v1/raw_image_items/?condition_1=msl:mission&condition_2=1000:sol:in&page=0&per_page=25&order=id%20asc
```

Exemple de détail :

```text
GET https://mars.nasa.gov/api/v1/raw_image_items/?condition_1=259238:id
```

Les missions utilisent les codes `msl` pour Curiosity et `insight` pour InSight. Pour une date terrestre, la recherche utilise les champs `date_taken:gte` et `date_taken:lt` avec une borne de fin exclusive au lendemain, en UTC. La pagination de l’API commence à zéro et le champ `more` indique si une page suivante est disponible.

## Architecture

Le code de Mars Explorer se trouve dans `app/src/main/java/com/example/movierecap/nasa/` :

```text
nasa/
├── data/      Client Retrofit, réponses JSON et implémentation du repository
├── domain/    Modèles, validation des recherches et contrat du repository
└── ui/        ViewModel, navigation et écrans Compose
```

Le ViewModel expose l’état des écrans avec StateFlow. Le repository exécute les appels réseau avec Flow sur `Dispatchers.IO`. La photo sélectionnée est conservée avec `SavedStateHandle` pour restaurer sa fiche.

Le projet a été construit à partir de MovieRecap : son ancien code est encore présent dans les packages historiques, en dehors du parcours Mars Explorer.

## Tests et compilation

Depuis la racine du projet, sous Windows :

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug
```

Sur macOS ou Linux :

```bash
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

Les tests couvrent notamment la validation des sols et des dates, le décodage des réponses NASA et les paramètres des requêtes.

## En cas de problème réseau

Si le chargement échoue, vérifiez la connexion Internet de l’appareil. Sur un émulateur, un problème DNS peut empêcher la résolution de `mars.nasa.gov` même si le site fonctionne sur le PC. Consultez la [configuration DNS de l’émulateur Android](https://developer.android.com/studio/run/emulator-networking-dns).

Les images et leurs métadonnées proviennent de la **NASA / JPL-Caltech** ; le crédit propre à chaque photo est affiché sur sa fiche lorsqu’il est fourni.
