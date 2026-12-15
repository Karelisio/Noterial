# Noterial

Carnet Android pour écrire des textes de rap en français : blocs (couplet, refrain…), rimes hors ligne, syllabes, instru en boucle, mémos vocaux, prompteur. Tout reste sur le téléphone ; la sauvegarde part, si tu veux, vers **ton propre** dépôt GitHub privé et/ou un dossier du téléphone.

L'ancienne version web (React/Capacitor/Supabase) est archivée au tag `v0.1.3`.

## Guide pour un ami

1. **Installer** : ouvre la page [Releases](https://github.com/Karelisio/Noterial/releases/latest) sur ton téléphone, télécharge `noterial-X.Y.Z.apk`, ouvre-le et autorise l'installation depuis ton navigateur. Les mises à jour se proposent ensuite toutes seules dans l'appli.
2. **Créer ton dépôt** (facultatif, pour la sauvegarde) : il te faut un compte GitHub gratuit. Dans l'appli, *Réglages › Sauvegarde › Connecter GitHub* ouvre la page de création d'un dépôt : garde-le **privé**.
3. **Créer un jeton** : l'étape suivante ouvre la page des jetons « fine-grained ». Choisis *Only select repositories* → ton dépôt, puis *Permissions › Contents › Read and write*. Copie le jeton.
4. **Se connecter** : colle le jeton dans l'appli et choisis ton dépôt dans la liste. L'appli vérifie qu'il est privé et accessible en écriture.
5. **Importer ColorNote** : dans ColorNote, *Paramètres › Sauvegarde* crée un fichier `.backup` (ou `.doc`). Dans Noterial, *Réglages › Importer ColorNote* (ou *Partager › Noterial* depuis le gestionnaire de fichiers), puis entre ton mot de passe ColorNote si tu en as mis un. Relancer l'import ne crée pas de doublons.

Sur un nouveau téléphone, reconnecte-toi au même dépôt : tout revient.

## Étapes manuelles (mainteneur)

- Secrets du dépôt (déjà en place) : `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`. Toujours le même keystore, sinon les mises à jour échouent.
- Publier : changer `VERSION` et pousser sur `main`.
- La base Supabase de l'ancienne appli n'est pas touchée (partagée avec une autre appli).
- Build local : SDK Android (compileSdk 37.1), JDK 21, puis `./gradlew assembleRelease lint testDebugUnitTest`.

## Choix faits quand la demande laissait le choix

- Couleurs dynamiques toujours disponibles (minSdk 31) ; la palette de l'appli sert quand on coupe « Couleurs du fond d'écran ».
- Typographie : polices système (Roboto Flex), graisses resserrées pour l'effet « expressive », pas de police embarquée.

## Licences

Code : voir le dépôt. Skills `.claude/skills/ponytail*` : MIT © DietrichGebert.
