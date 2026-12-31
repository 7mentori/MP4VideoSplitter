<p align="center"><img src="images/mark.svg" alt="MP4 Video Splitter" width="76"></p>

<h1 align="center">MP4 Video Splitter</h1>

<p align="center"><a href="../README.md">English</a>  ·  <a href="README.zh-TW.md">繁體中文</a>  ·  <a href="README.zh-CN.md">简体中文</a>  ·  <a href="README.ja.md">日本語</a>  ·  <a href="README.ko.md">한국어</a>  ·  <strong>Français</strong>  ·  <a href="README.es.md">Español</a></p>

<p align="center"><strong>Découpez un MP4 en plusieurs clips sur Android en copiant les flux vidéo et audio d’origine sans réencodage.</strong></p>

<p align="center"><a href="https://github.com/7mentori/MP4VideoSplitter/releases/download/v1.1.0/MP4VideoSplitter-v1.1.0.apk"><strong>↓ Télécharger l’APK · v1.1.0</strong></a> &nbsp; · &nbsp; <a href="https://github.com/7mentori/MP4VideoSplitter/releases/tag/v1.1.0">Notes de version</a> &nbsp; · &nbsp; Android 10+</p>

| Choisir une vidéo | Prévisualiser et découper | Réglages |
| :---: | :---: | :---: |
| ![Sélection d’un MP4 depuis l’accueil](images/en/home.png) | ![Aperçu de Sunset.mp4 et choix du nombre de clips](images/en/preview.png) | ![Réglages de langue et d’apparence en mode sombre](images/en/settings.png) |

_Captures réalisées sur un émulateur Android 15 avec une vidéo de démonstration de 12 secondes, `Sunset.mp4`. L’interface n’est pas disponible en français. Les captures et les noms des boutons sont en anglais._

## Installation et mise à jour

Sur un appareil sous Android 10 ou version ultérieure, téléchargez l’APK signé ci-dessus et ouvrez-le. Autorisez l’installation depuis cette source si Android le demande.

> La version stable reprend exactement l’APK de la bêta 4. Android affiche `1.1.0-beta.4`. Si vous avez déjà la bêta 4, inutile de la réinstaller. La mise à jour depuis la bêta 3 est directe. Pour la v1.0.1, sauvegardez vos vidéos importantes et désinstallez l’ancienne application, car la signature a changé. Les bêtas 1 et 2 peuvent rester installées séparément.

## Première découpe

1. Appuyez sur **Choose video** et ouvrez un MP4 dans le sélecteur de fichiers. Lancez la lecture ou mettez-la en pause. Touchez le nom du fichier pour consulter la résolution, la fréquence d’images et les pistes.
2. Choisissez **Equal parts** pour obtenir 2 à 10 clips de même longueur ou **Duration** pour fixer une durée en secondes. Déplacez le curseur et vérifiez les points de coupe sur la frise.
3. Appuyez sur **Start splitting**. Gardez l’application au premier plan et l’écran allumé. Ouvrez `Movies/VideoSplitter/` dans le gestionnaire de fichiers pour lire les clips.

### Exemple avec une vidéo de 12 secondes

| Mode | Réglage | Durées approximatives |
| --- | --- | --- |
| Equal parts | 3 clips | 4 s + 4 s + 4 s |
| Duration | 5 secondes | 5 s + 5 s + 2 s |

<details>
<summary>Voir les deux modes et le résultat</summary>

| Parts égales | Durée fixe | Clips enregistrés |
| :---: | :---: | :---: |
| ![Frise divisée en trois parties égales](images/en/plan.png) | ![Clips de cinq secondes avec un dernier clip plus court](images/en/duration.png) | ![Confirmation et dossier de sortie après la découpe](images/en/done.png) |

</details>

La fin de la vidéo est conservée dans un dernier clip. Une découpe en trois donne les fichiers ci-dessous. Si un nom existe déjà, un suffixe comme `_2` évite de remplacer le fichier.

```text
Movies/VideoSplitter/
├── Sunset_001.mp4
├── Sunset_002.mp4
└── Sunset_003.mp4
```

## Langue et apparence

Touchez la roue dentée en haut à droite. Choisissez **Light** (clair), **Dark** (sombre) ou **Follow system** (système). La langue peut suivre Android indépendamment ou être réglée sur l’anglais, le chinois traditionnel, le chinois simplifié ou le japonais. Les choix sont enregistrés automatiquement. À partir d’Android 13, la langue se synchronise avec les réglages par application.

## Formats et limites

- **Entrée** — MP4 avec une seule piste vidéo H.264/AVC ou H.265/HEVC, avec ou sans audio AAC. Les échantillons chiffrés, les autres formats audio et les pistes vidéo multiples ne sont pas pris en charge.
- **Précision** — Les coupes suivent les images clés. Les durées et les limites des trames AAC peuvent varier légèrement. Si les images clés sont trop espacées, réduisez le nombre de clips ou augmentez leur durée. Des horodatages qui reculent, parfois à cause des images B, peuvent empêcher l’export.
- **Sortie** — L’annulation, le changement d’application ou le verrouillage de l’écran peuvent interrompre le traitement. Les clips terminés sont conservés et le clip incomplet est supprimé. L’application vérifie les pistes, l’image clé initiale et la durée. Certaines métadonnées de la caméra et informations HDR peuvent être perdues. Vérifiez la lecture et la synchronisation avant de supprimer l’original.

## Compilation et tests

Installez le JDK 17 ou ultérieur, le SDK Android 37 et Gradle 9.7.0. Exécutez les commandes à la racine du projet. Le dépôt ne contient pas de Gradle Wrapper.

```bash
gradle :app:testDebugUnitTest :app:assembleDebug
gradle :app:assembleRelease
```

APK de débogage → `app/build/outputs/apk/debug/app-debug.apk`

La signature utilise les propriétés Gradle locales. Ne publiez pas les identifiants dans le dépôt.

```text
~/.gradle/gradle.properties
  MP4SPLITTER_STORE_FILE
  MP4SPLITTER_STORE_PASSWORD
  MP4SPLITTER_KEY_ALIAS
  MP4SPLITTER_KEY_PASSWORD
```

[Android · 技術說明（繁體中文）](android.zh-TW.md)
