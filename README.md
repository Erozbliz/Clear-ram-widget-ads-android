# Clear RAM Widget (Android)

Application Android personnelle (**100 % sans publicité**, en Kotlin / Jetpack Compose) permettant de fermer les applications en arrière-plan et de libérer la RAM en **un seul appui depuis un widget** sur l'écran d'accueil.

## Fonctionnalités

- **Widget 1×1** : icône cliquable minimaliste pour nettoyer immédiatement la RAM.
- **Widget 2×1** : jauge RAM en temps réel (`%`, `Go utilisés / total`) + bouton de nettoyage rapide.
- **Moteur hybride à 3 niveaux** :
  1. **Shizuku (recommandé)** : vrai `am force-stop` silencieux en 1 clic sans root.
  2. **Service d'Accessibilité (fallback)** : clique automatiquement sur *« Forcer l'arrêt »* si Shizuku n'est pas actif.
  3. **Standard Android (fallback)** : `ActivityManager.killBackgroundProcesses()`.
- **Liste blanche** : protégez vos applications importantes (musique, messagerie, GPS) pour ne jamais les fermer.

## Visualiser et compiler sur Windows

1. Installez **Android Studio** ([developer.android.com/studio](https://developer.android.com/studio)) — il inclut le JDK, le SDK Android, la prévisualisation en direct (`@Preview` Compose et layouts XML des widgets) ainsi que l'Émulateur Android.
2. Ouvrez ce dossier dans Android Studio et laissez Gradle synchroniser les dépendances.
3. Pour visualiser sans téléphone :
   - Ouvrez `DashboardScreen.kt`, `WhitelistScreen.kt` ou `SettingsScreen.kt` en mode **Split / Design**.
   - Ouvrez `widget_quick_clean.xml` ou `widget_ram_stats.xml` pour voir le rendu des widgets.
4. Pour installer sur votre téléphone : branchez-le avec le **Débogage USB** activé et cliquez sur **Run (`▶`)**, ou récupérez l'APK compilé automatiquement via l'onglet **Actions** de GitHub.

## Activer le nettoyage silencieux 1 clic (Shizuku)

1. Installez l'application gratuite **Shizuku** sur votre téléphone (Play Store ou GitHub).
2. Démarrez Shizuku via le **Débogage sans fil** (Options développeur Android).
3. Ouvrez **Clear RAM** et appuyez sur **Autoriser Shizuku**.
