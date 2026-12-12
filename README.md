<p align="center">
  <img src="icone_hd.png" alt="Clear RAM Widget" width="140" />
</p>

<h1 align="center">Clear RAM Widget (Android)</h1>

<p align="center">
  Application Android personnelle (<strong>100 % sans publicité</strong>) pour fermer les applications en arrière-plan et libérer la RAM en <strong>un seul appui depuis un widget</strong> sur votre écran d'accueil.
</p>

<p align="center">
  <a href="https://github.com/Erozbliz/Clear-ram-widget-ads-android/releases/download/V1.0/ClearRamWidget.apk">
    <strong>⬇️ Télécharger ClearRamWidget.apk (v1.0)</strong>
  </a>
  &nbsp;·&nbsp;
  <a href="https://github.com/Erozbliz/Clear-ram-widget-ads-android/releases/tag/V1.0">
    Voir la Release V1.0
  </a>
</p>

---

## Téléchargement et installation

1. Téléchargez directement l'APK ici :
   👉 **[Télécharger ClearRamWidget.apk (Release V1.0)](https://github.com/Erozbliz/Clear-ram-widget-ads-android/releases/download/V1.0/ClearRamWidget.apk)**
2. Avant d'installer l'APK, suivez la procédure Google Play Protect ci-dessous *(nécessaire car l'application n'est pas publiée sur le Play Store et déclare un service d'accessibilité en fallback)*.
3. Ouvrez le fichier `ClearRamWidget.apk` sur votre téléphone et validez l'installation *(autorisez « Sources inconnues » si Android vous le demande)*.

> [!WARNING]
> **Important — Désactiver temporairement l'analyse Google Play Protect**
>
> Comme cette application est compilée pour un usage personnel hors Play Store et inclut un service d'accessibilité optionnel, **Google Play Protect** peut bloquer l'installation (*« Appli bloquée pour protéger votre appareil »*).
>
> **Procédure pour autoriser l'installation :**
> 1. Ouvrez l'application **Google Play Store** sur votre téléphone.
> 2. Appuyez sur votre **photo de profil** en haut à droite.
> 3. Appuyez sur **Play Protect**.
> 4. Appuyez sur l'icône **Paramètres (⚙️)** en haut à droite.
> 5. Désactivez **Analyser les applis avec Play Protect** *(et **Améliorer la détection des applis dangereuses** si affiché)*.
> 6. Lancez l'installation de **`ClearRamWidget.apk`**.
> 7. *(Optionnel)* Une fois l'application installée, vous pouvez réactiver Play Protect si vous le souhaitez.

---

## Fonctionnalités

- **Widget 1×1** : icône cliquable minimaliste sur l'écran d'accueil pour nettoyer la RAM instantanément.
- **Widget 2×1** : affiche la RAM utilisée/libre en temps réel (`%` + `Go`) avec barre de progression et bouton de nettoyage rapide.
- **Moteur hybride à 3 niveaux** :
  1. **Shizuku (recommandé)** : exécute un véritable `am force-stop` silencieux en 1 clic, sans root et sans ouvrir aucune fenêtre.
  2. **Service d'Accessibilité (fallback)** : si Shizuku n'est pas actif, clique automatiquement sur *« Forcer l'arrêt »* pour chaque application ciblée.
  3. **Mode Standard Android (fallback)** : utilise `ActivityManager.killBackgroundProcesses()`.
- **Liste blanche (Apps protégées)** : excluez vos applications essentielles (musique, messagerie, GPS, alarmes…) pour ne jamais les fermer.
- **Retour au clic configurable** : vibration haptique courte et Toast récapitulatif (`⚡ X Mo libérés · Y apps fermées`).
- **100 % sans publicité** et sans traqueur.

---

## Activer le nettoyage silencieux 1 clic (Shizuku — Recommandé)

Sur Android 10 à 15+, une application classique ne peut plus forcer l'arrêt des autres applications sans privilèges. **Shizuku** permet de le faire proprement **sans root** :

1. Installez l'application gratuite **Shizuku** (Play Store ou GitHub).
2. Activez les **Options pour les développeurs** puis le **Débogage sans fil** sur votre téléphone, et démarrez le service dans Shizuku.
3. Ouvrez **Clear RAM** et appuyez sur **Autoriser Shizuku**.

*(Si vous préférez utiliser le fallback **Accessibilité** sur Android 13+ et qu'Android affiche « Paramètre restreint », allez dans **Paramètres → Applications → Clear RAM → menu `⋮` en haut à droite → Autoriser les paramètres restreints**.)*

---

## Ajouter les widgets sur l'écran d'accueil

- Depuis l'écran d'accueil de l'app **Clear RAM**, cliquez sur **Widget 1×1** ou **Widget 2×1** pour les épingler directement.
- Ou faites un **appui long** sur votre écran d'accueil Android → **Widgets** → **Clear RAM**.

---

## Compiler soi-même le projet (Android Studio)

1. Installez [Android Studio](https://developer.android.com/studio) (inclut le JDK 17, le SDK Android API 35 et l'Émulateur).
2. Ouvrez ce dossier dans Android Studio et laissez **Gradle Sync** se terminer.
3. Cliquez sur **Build → Build App Bundle(s) / APK(s) → Build APK(s)** *(ou branchez votre téléphone en Débogage USB et cliquez sur **Run `▶`**)*.
4. Le projet inclut également une pipeline GitHub Actions ([build-apk.yml](.github/workflows/build-apk.yml)) qui exécute les tests unitaires, compile l'APK et l'attache automatiquement à chaque nouvelle Release publiée.
