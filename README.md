# Noterial

Carnet Android pour écrire des textes de rap en français : blocs (couplet, refrain…), rimes hors ligne, syllabes, instru en boucle, mémos vocaux, prompteur. Tout reste sur le téléphone ; la sauvegarde part, si tu veux, vers **ton propre** dépôt GitHub privé et/ou un dossier du téléphone.

L'ancienne version web (React/Capacitor/Supabase) est archivée au tag `v0.1.3`.

## Guide pour un ami

1. **Installer** : ouvre la page [Releases](https://github.com/Karelisio/Noterial/releases/latest) sur ton téléphone, télécharge `noterial-X.Y.Z.apk`, ouvre-le et autorise l'installation depuis ton navigateur. Les mises à jour se proposent ensuite toutes seules dans l'appli.
2. **Créer ton dépôt** (facultatif, pour la sauvegarde) : il te faut un compte GitHub gratuit. Dans l'appli, *Réglages › Sauvegarde › Connecter GitHub* ouvre la page de création d'un dépôt : garde-le **privé**.
3. **Créer un jeton** : l'étape suivante ouvre la page des jetons « fine-grained ». Choisis *Only select repositories* → ton dépôt, puis *Permissions › Contents › Read and write*. Copie le jeton.
4. **Se connecter** : colle le jeton dans l'appli et choisis ton dépôt dans la liste. L'appli vérifie qu'il est privé et accessible en écriture.
5. **Importer ColorNote** : dans ColorNote, *Paramètres › Sauvegarde* crée un fichier `.backup` (ou `.doc`). Dans Noterial, *Réglages › Importer depuis ColorNote* (ou *Partager › Noterial* depuis le gestionnaire de fichiers), puis entre ton mot de passe ColorNote si tu en as mis un. Relancer l'import ne crée pas de doublons.

6. **Widget** : appui long sur l'écran d'accueil › *Widgets* › Noterial : « Idée » ouvre une saisie rapide rangée dans *Vrac*.
7. **Honor, Huawei, Xiaomi** : au premier lancement, accepte « Ignorer l'optimisation de la batterie », sinon le téléphone peut bloquer la sauvegarde en arrière-plan (*Réglages › Autorisations* pour y revenir).

Sur un nouveau téléphone, reconnecte-toi au même dépôt : tout revient. Avec deux téléphones sur le même dépôt, les textes se synchronisent dans les deux sens (à l'ouverture de l'appli et 30 s après une modification) ; mets Noterial à jour sur les deux.

## Étapes manuelles (mainteneur)

- Secrets du dépôt (déjà en place) : `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`. Toujours le même keystore, sinon les mises à jour échouent.
- Publier : changer `VERSION` et pousser sur `main`.
- La base Supabase de l'ancienne appli n'est pas touchée (partagée avec une autre appli).
- Build local : SDK Android (compileSdk 37.1), JDK 21, puis `./gradlew assembleRelease lint testDebugUnitTest`.

## Choix faits quand la demande laissait le choix

- Couleurs dynamiques toujours disponibles (minSdk 31) ; la palette de l'appli sert quand on coupe « Couleurs du fond d'écran ».
- Typographie : polices système (Roboto Flex), graisses resserrées pour l'effet « expressive », pas de police embarquée.
- Markdown : `title` et `folder` toujours entre guillemets (échappement `\\`, `\"`, `\n`) ; une ligne de contenu qui commence par `##` ou `\` est préfixée par `\`. Un titre de bloc sans commentaire `<!-- id -->` est accepté (nouvel id).
- Seuls le titre et les paroles changent `updatedAt` : épingler, colorer, déplacer ou replier un bloc ne fait pas remonter le texte (mais part quand même en synchro).
- Un nouveau texte n'est écrit en base qu'à la première frappe ; un texte quitté vide qui n'a jamais rien contenu est supprimé ; s'il a été vidé, il va à la corbeille avec son contenu le plus complet.
- Écriture refusée (téléphone plein) : « Non enregistré » s'affiche, nouvel essai toutes les 3 s.
- Un texte s'ouvre toujours seul ; un bouton affiche tous les outils, rangés à la prochaine ouverture. Instru en lecture outils rangés : le bouton la met en pause. Point rouge : sauvegarde en panne.
- « Découper aux lignes vides » (menu du bloc) sépare un long bloc, par exemple importé de ColorNote ; les mémos restent sur le premier morceau.
- Dossiers : un dossier existe tant qu'il contient un texte ; « créer un dossier » = y déplacer le texte.
- Recherche : chaque mot devient un préfixe (`mot*`), tous les mots requis, accents ignorés ; résultats dans la recherche plein écran M3. Le corps indexé sert aussi d'extrait pour les cartes.
- Couleurs de carte : 8 teintes fixes tournées d'au plus 15° vers la couleur principale (comme `harmonize`), ton clair en thème clair, sombre en thème sombre.
- Bloc ajouté : Refrain après un Couplet, sinon Couplet. Annuler/rétablir place le curseur là où le texte a changé.
- Outils de l'éditeur masqués pendant la frappe, de retour après 1,5 s de pause ou au défilement.
- Partage : vrai fichier `.txt` (FileProvider, cache `partage/`) envoyé par `ACTION_SEND`.
- Syllabes : compte « parlé » d'après Lexique (e muet final non compté ; ni élision entre mots, ni liaison, ni diérèse), somme des mots du vers ; mots absents de Lexique : règles graphème → phonème. La marge est toujours affichée (seul le surlignage a un interrupteur, activé par défaut).
- Qualité d'une rime = phonèmes finaux communs, même son final requis : ≥ 3 riche, 2 suffisante, sinon (ou même voyelle seule) assonance. « béton / peloton » (t + on) est donc suffisante.
- Propositions : le mot, ses homophones (formes fléchies : « bétons », « pareille ») et ses composés (« tiers-monde ») sont exclus ; les assonances viennent des mots finissant par la même voyelle, seule ou suivie d'une consonne.
- Surlignage : une sonorité est colorée dès que deux mots différents la portent, dans tout le texte (tous blocs) ; les mots outils (≤ 2 lettres ou liste courte) ne comptent qu'en fin de vers ; toutes les occurrences d'un mot coloré le sont.
- Toucher un mot ouvre le bandeau de rimes (fermé dès qu'on tape) ; seul un appui court qui place le curseur sans changer le texte l'ouvre, jamais la frappe, le clavier, les flèches ou les poignées ; la rime choisie s'insère après le mot touché, jamais au milieu, espaces ajoutées au besoin.
- Sauvegarde : un changement est « en attente » dès qu'une écriture touche les textes (observateur Room), envoyé 30 s après la dernière ou au passage en arrière-plan ; le sha git du Markdown, calculé sur le téléphone, dit si un fichier a changé.
- Chemins : le dossier garde son nom lisible (seuls `\ / : * ? " < > |` deviennent `_`), le titre devient un slug sans accents (60 caractères, « sans-titre » si vide).
- Synchro : pour chaque texte, on compare le téléphone, GitHub et le dernier échange. Changé d'un seul côté : cette version gagne (l'ancienne va dans l'historique). Supprimé d'un côté et intact de l'autre : corbeille. Supprimé d'un côté et modifié de l'autre : la modification gagne. Dépôt vidé d'un coup : rien n'est supprimé, tout est renvoyé.
- Dépôt devenu public : l'envoi s'arrête et une notification prévient. Dépôt renommé : suivi tout seul.
- Fichier modifié à la main : les lignes hors bloc vont dans un bloc Vrac ; un fichier illisible est gardé tel quel dans un nouveau texte. Un `.md` sans `id:` n'est pas importé.
- Conflit (titre ou paroles changés des deux côtés) : la version GitHub devient un nouveau texte « Titre (version GitHub du <date de sa dernière modification>) » ; ses mémos restent rattachés au texte d'origine.
- Texte supprimé définitivement : sa ligne `sync` (sans clé étrangère) survit jusqu'au retrait de ses fichiers sur GitHub et dans la copie locale. Un mémo effacé d'un côté l'est de l'autre (il reste dans l'historique git) ; les mémos partent par lots d'environ 20 Mo.
- « Récupérer depuis un dossier » relit une copie locale sans rien écraser : texte absent ajouté, texte différent gardé en double.
- Changement de dépôt : la première synchro part tout de suite et continue écran fermé ; remplacer le jeton sur le même dépôt garde l'état d'envoi.
- Historique : une version = l'état d'avant une écriture, au plus toutes les 5 min, plus une à chaque envoi ; 200 par texte. La restauration reprend titre et blocs (pas dossier, couleur, épingle) et s'annule dans l'éditeur ; la comparaison porte sur le texte brut (titre + blocs).
- Droit d'écriture du jeton vérifié à la connexion par la création d'un petit blob git (référencé par aucun commit, donc invisible) ; dépôt vide : le premier commit (README) sert de test.
- Import ColorNote : chaque note devient un texte à un seul bloc Vrac (retours ligne normalisés en `\n`), titre, dates de création et de modification gardés. Couleurs : rouge, orange, jaune, vert → mêmes teintes, bleu → Bleu, violet → Violet ; noir, gris et blanc → aucune couleur.
- Checklists ColorNote : les lignes sont gardées telles quelles, `[ ] ` devient `☐ ` et `[V] `/`[v] ` devient `☑ `.
- Non importées : notes à la corbeille de ColorNote, notes supprimées, réglages et enregistrements internes. Les notes verrouillées sont importées en clair (leur clé est fixe dans ColorNote) ; une note verrouillée illisible est ignorée et comptée à part.
- Anti-doublon : une note est « déjà présente » si un texte (hors corbeille) porte son uuid ColorNote ; l'uuid est écrit dans le front matter Markdown (`colornote:`) pour survivre à une restauration depuis GitHub.
- Mot de passe : « 0000 » (celui de ColorNote sans mot de passe) est essayé sans rien demander ; le dialogue n'apparaît que s'il échoue. Une erreur de déchiffrement d'une sauvegarde non compressée se lit « mot de passe incorrect » (impossible de la distinguer d'un fichier abîmé).
- Partage : Noterial apparaît dans le menu Partager pour tout fichier (`*/*`, l'extension `.backup` est inconnue d'Android) et dans « Ouvrir avec » pour les fichiers `.backup`/`.doc` ; un fichier qui n'est pas une sauvegarde ColorNote est refusé dès ses 8 premiers octets.
- Instru : lecture en boucle activée par défaut ; boucle A-B par un seul bouton (Poser A → Poser B, qui repart de A → Effacer) ; vitesse, boucle et A-B ne sont pas mémorisés d'une ouverture à l'autre. L'instru en fichier continue en arrière-plan (casque, écran verrouillé) ; YouTube, mémo et enregistrement s'arrêtent, la prise est gardée. Pendant une prise, l'écran reste allumé, une rotation ne la coupe pas, et si un appel prend le micro elle est rangée.
- « Le beat » : cercle au chargement, cookie à l'arrêt, éclat en lecture ; la pulsation suit le volume rapporté au pic récent (une instru calme bat aussi), recalé sur le moment où le son est entendu.
- Mémos : enregistrés depuis le menu du bloc, rangés du plus ancien au plus récent sous le bloc ; un bloc supprimé garde ses mémos sur le disque (annuler le rétablit avec eux), un bloc dupliqué ne les copie pas. Un texte vide qui a des mémos n'est pas jeté en quittant l'éditeur.
- Prompteur : fond noir, texte blanc 40 sp quel que soit le thème ; vitesse en dp/s (10–150, 40 par défaut, mémorisée) ; il lance l'instru à l'ouverture et la coupe en sortant. Partager, Historique et l'instru passent dans le menu « plus » de la barre d'outils.
- Accueil : montré une fois, y compris à qui met à jour depuis une version sans accueil ; « Continuer sans » / « Passer » sur chaque page, « Commencer » sur la dernière (ou « Terminé » de l'import ColorNote) le clôt.
- Autorisation refusée deux fois : Android n'affiche plus le dialogue, le bouton ouvre alors la fiche de l'appli dans les réglages.
- Mise à jour : vérifiée au lancement au plus toutes les 6 h après une réponse de GitHub (sans réseau, on réessaie au lancement suivant), comparaison X.Y.Z numérique (« v » et suffixe « -beta » ignorés) ; une release sans asset `.apk` est ignorée. L'APK est téléchargé avant de vérifier l'autorisation d'installer ; « Plus tard » masque la proposition jusqu'à la prochaine vérification.
- Installation demandée « sans confirmation » (`USER_ACTION_NOT_REQUIRED`) : Android confirme quand même tant que Noterial n'a pas installé elle-même la version en place.
- Widget : trois tailles (icône seule, bouton « Idée », bouton et les 4 derniers textes modifiés) ; couleurs du fond d'écran par le `GlanceTheme` par défaut (pas de glance-material3 : minSdk 31). Rafraîchi 1,5 s après le dernier changement de ces 4 textes. Toucher un texte relance l'appli sur son éditeur, au-dessus de la bibliothèque.
- Idée rapide : un texte du dossier « Vrac » à un bloc Vrac, titré « Idée du 15 déc. à 14:32 » ; toucher à côté, revenir en arrière ou quitter la garde ; seul « Annuler » la jette.
- « La rime s'allume » : comparaison avec l'état d'après la dernière pause d'écriture d'au moins 600 ms (pas d'onde sur un mot à moitié tapé) ; seule une sonorité qui passe à deux mots s'allume, pas un groupe qui grossit ; l'onde ne joue que surlignage actif et ne relie que les mots à l'écran.
- « La rature » : trait couleur erreur, sur la mise à la corbeille (bibliothèque), la suppression d'un bloc, la suppression définitive et « Vider » (toutes les cartes affichées raturées ensemble).
- États vides : même illustration (forme qui morphe, formes qui flottent, bulle-onde) autour de l'icône de chaque cas ; un dossier filtré vide propose « Voir tous les textes », une recherche sans résultat « Effacer la recherche ».
- Vibrations de l'interface (Réglages, activées par défaut, en plus du réglage système) : cran pour les filtres, dossiers, tri, pages de l'accueil et curseurs (vitesse de l'instru à chaque pas, prompteur tous les 10 dp/s) ; clic pour les bascules, la prise d'un bloc et l'insertion d'une rime ; confirmation pour les validations ; double sec pour les erreurs affichées (pas pour une erreur déjà là à l'ouverture d'un écran). Jamais pendant la frappe.
- Rature : la suppression part dans `AppGraph.scope` dès le choix, après la durée de l'animation ; la quitter avant ne l'annule plus. L'annulation de la corbeille reste dans le snackbar, montré à la fin de la rature.
- Cascade : les cartes de la bibliothèque n'entrent en cascade qu'au premier affichage (pas au retour de l'éditeur, ni au défilement) ; les rimes à chaque nouveau mot touché.
- Animations réduites (échelle d'animation système à 0) : formes figées (pastilles, états vides, beat), ondes des indicateurs aplaties, pas de cascade ni de rature animée ; le splash (vecteur animé) suit déjà ce réglage système.

## Licences

Code : voir le dépôt. Skills `.claude/skills/ponytail*` : MIT © DietrichGebert.

Rimes et syllabes : **Lexique 3.83** — Boris New & Christophe Pallier, [www.lexique.org](http://www.lexique.org) — licence [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/deed.fr). La base dérivée embarquée (`app/src/main/assets/lexique.db`, produite par `tools/build_lexique.py`) est diffusée sous la même licence. Référence : New, B., Pallier, C., Brysbaert, M., & Ferrand, L. (2004). Lexique 2 : A New French Lexical Database. *Behavior Research Methods*, 36(3), 516-524.

Import ColorNote : implémenté d'après la description du format de [obsidian_colornote_importer](https://github.com/ladosha/obsidian_colornote_importer) (`docs/FORMAT.md`) — licence MIT © 2026 Vladislav Dashtu. Aucun code repris tel quel.
