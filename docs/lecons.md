# Leçons apprises

Ce qu'il faut retenir de chaque phase d'amélioration de Francle, pour pouvoir le refaire seul.
Chaque leçon répond à trois questions : **pourquoi** c'est important, **comment le faire** concrètement,
et **comment le penser** (la question à se poser la prochaine fois).

Le détail de ce qui a été fait dans le jeu se trouve dans la [feuille de route](feuille-de-route.md).

**Sommaire**

- [Méthode générale](#méthode-générale)
- [Phase 0.5 : un dépôt Git propre](#phase-05--un-dépôt-git-propre)
- [Phase 0 : l'environnement de développement](#phase-0--lenvironnement-de-développement)
- [Phase 1 : corriger des bugs](#phase-1--corriger-des-bugs)
- [Phase 2 : centraliser les données (refactoring)](#phase-2--centraliser-les-données-refactoring)
- [Petits correctifs](#petits-correctifs)
- [Phase 3.1 : séparer les règles de l'affichage](#phase-31--séparer-les-règles-de-laffichage)
- [Phase 3.2 : Maven, JUnit et intégration continue](#phase-32--maven-junit-et-intégration-continue)
- [Phase 3.3 : un fichier par classe, des packages](#phase-33--un-fichier-par-classe-des-packages)
- [Aide-mémoire](#aide-mémoire)

---

## Méthode générale

Les réflexes qui reviennent dans toutes les phases.

### 1. Reproduire, corriger, revérifier avec le même test

Avant de corriger un bug, **prouve-le** avec un test qui échoue. Corrige. Relance **exactement le même test** :
il doit passer. Relance aussi les tests des corrections précédentes (**non-régression**) : une correction
ne doit pas en casser une autre.

> *La question à se poser :* « Comment saurai-je que c'est réglé, et que je n'ai rien cassé à côté ? »

### 2. Vérifier, ne pas supposer

Quand un outil annonce un résultat inattendu (« 8 lignes modifiées » au lieu de 10, une branche « non fusionnée »,
27 cas sur 35 au lieu de 35), **on regarde pourquoi** avant de continuer. C'est souvent là que se cachent les bugs.

### 3. Une modification par commit

Un commit = une idée. Ne mélange pas « réorganiser » et « changer le comportement » : si un problème apparaît,
on doit pouvoir dire quel commit l'a introduit. Messages en français, à l'impératif :
« Corrige le calcul de distance », pas « Update main.java ».

### 4. Écouter les outils

Le compilateur et l'IDE voient ce que l'œil rate, à condition de le leur demander et de lire leurs messages :
`javac -Xlint:all`, les soulignements jaunes et le code grisé d'IntelliJ.

### 5. Si c'est difficile à tester, c'est mal rangé

La difficulté à tester un morceau de code est un **diagnostic** : elle mesure à quel point ses responsabilités
sont mélangées. En Phase 3.1, vérifier l'ancien `jeu()` a demandé de fausses fenêtres et 300 sessions rejouées ;
une fois les règles rangées dans `Partie`, quelques lignes suffisent, sans écran ni clavier.

> *La question à se poser :* « Puis-je vérifier cette règle sans cliquer ? » Si non, sépare d'abord ce qui
> **décide** (les règles) de ce qui **montre** (l'affichage), puis teste ce qui décide.

---

## Phase 0.5 : un dépôt Git propre

### Une branche n'est qu'une étiquette

Une branche Git n'est **pas une copie du code** : c'est un petit fichier qui contient l'identifiant d'un commit.
Supprimer une branche fusionnée retire l'étiquette, pas le travail, qui vit dans `main`.

- **Pourquoi supprimer les branches fusionnées :** une branche ouverte signifie « travail en cours ».
  Si les branches mortes s'accumulent (16 branches `patch-*` au départ), ce signal disparaît, on risque
  de travailler sur une vieille base, et le moindre `git branch` devient du bruit.
- **Comment, sans risque :**
  - merge classique : `git branch --merged main` liste les branches déjà fusionnées, `git branch -d` (minuscule)
    refuse de supprimer une branche non fusionnée ;
  - **squash merge** (le cas de ce projet) : GitHub crée un *nouveau* commit, donc Git croit la branche non
    fusionnée. On compare l'**état des fichiers** :
    `git rev-parse main^{tree} ma-branche^{tree}` ; si les deux empreintes sont identiques, `git branch -D` ;
  - sur GitHub : `git push origin --delete ma-branche`, puis `git fetch --prune` en local.
- **Filets de sécurité :** le bouton *Restore branch* sur la page de la PR, et `git reflog` en local (environ 90 jours).

### Étiquette (tag) contre branche

Une **branche** est un marque-page qui avance avec le travail. Une **étiquette** est une épingle fixe sur un instant précis.
Pose-en une à la fin d'une étape importante, ou avant une modification risquée.

```bash
git tag -a phase-1 f4a6172 -m "Phase 1 : correction de quatre bugs"   # étiquette annotée (avec message)
git push origin phase-1
git tag -n5                       # liste avec les messages
git show phase-1                  # message, commit et modifications
git diff phase-0 phase-1 --stat   # ce qui a changé entre deux étapes
git switch --detach phase-0.5     # revenir temporairement à cette version (puis git switch main)
```

### Ne versionner que ce qui reconstruit le projet

Le `.gitignore` exclut ce qui est **généré** (`.class`, `out/`, `target/`) ou **propre à une machine**
(`.idea/`, `.DS_Store`, `Thumbs.db`).

> *La question à se poser :* « Quelqu'un qui clone le dépôt a-t-il besoin de ce fichier pour construire le projet ? »

### Les fins de ligne

Windows termine les lignes par `\r\n` (CRLF), Linux et macOS par `\n` (LF). Un dépôt qui mélange les deux produit
des diffs illisibles. Le fichier `.gitattributes` (`* text=auto`) stocke tout en LF dans Git et convertit selon
le système de chacun. Après l'avoir ajouté : `git add --renormalize .`, puis vérifier avec
`git diff --cached --ignore-cr-at-eol` que seul le format a changé, pas le contenu.

### Renommer avec Git

`git mv ancien nouveau` plutôt qu'un déplacement à la main : Git comprend que c'est un **renommage** et garde
l'historique du fichier (`git log --follow`).

### Les noms de fichiers

En minuscules, sans espaces ni accents (`bourgogne-franche-comte.png`, pas `Bourgogne Franche-Comté.png`).
Les accents et les espaces posent problème dans les scripts, les URL et les archives.
L'extension doit dire la vérité : du pseudo-code n'est pas un fichier `.java`, sinon les outils essaient de le compiler.

### Les conventions de GitHub

`LICENSE` (et pas `LICENCE.MD`) pour que GitHub reconnaisse la licence. Un bon README contient : ce qu'est le
projet, une image, les règles, **comment le lancer**, la structure, la feuille de route, les crédits et la licence.
Ce n'est pas un bloc-notes : les tâches vont dans la feuille de route ou dans des *issues*.

### Ne pas réécrire l'historique partagé

`rebase` et `push --force` sur `main` cassent les liens vers les anciennes PR et le travail des autres.
On garde le passé tel quel et on fait propre à partir de maintenant.

---

## Phase 0 : l'environnement de développement

### JRE, JDK et versions de Java

- **JRE** (*Runtime Environment*) : exécute les `.class`. **JDK** (*Development Kit*) : le JRE plus les outils de
  développement (`javac`, `jar`, le débogueur…). Pour développer, il faut un JDK.
- **LTS** (*Long Term Support*) : Java sort une version tous les 6 mois, mais seules certaines sont maintenues
  plusieurs années (17, 21, 25…). Préférer une LTS : les versions 18 et 19 n'ont été maintenues que 6 mois.

### Les variables d'environnement

- **`PATH`** : la liste des dossiers où Windows cherche une commande. Il prend le **premier** `java.exe` trouvé :
  l'ordre compte (`where.exe java` pour voir lequel).
- **`JAVA_HOME`** : indique aux outils de build (Maven, Gradle) où se trouve le JDK.
- Un terminal déjà ouvert garde l'**ancien** `PATH` : il faut en ouvrir un nouveau après une installation.

### Compiler et lancer à la main

```bash
javac -encoding UTF-8 -d out main.java   # compile le source en bytecode (.class) dans out/
java -cp out main                        # lance la classe main, en cherchant les .class dans out/ (classpath)
```

`-encoding UTF-8` évite que les accents du code soient mal lus. Les chemins relatifs (comme `regions/`) partent
du **dossier depuis lequel on lance** le programme.

### Ce qu'un IDE doit savoir d'un projet

IntelliJ ne devine rien : il lit sa configuration dans `.idea/`.

- le **source root** : où est le code à compiler ;
- les dossiers **exclus** : ici `archive/`, qui contient une seconde classe `main` (« classe en double ») ;
- le **SDK** : le JDK utilisé ;
- la **run configuration** : quelle classe lancer, et depuis quel **répertoire de travail**.

Avec Maven ou Gradle (Phase 3), tout ça est décrit dans un fichier versionné, et n'importe quel IDE sait ouvrir le projet.

### Installer des logiciels proprement

- Un installeur lancé en mode `/quiet` ne peut pas afficher la fenêtre d'autorisation (UAC) : il **échoue
  sans rien dire** (code 1603). Utiliser `/passive`, ou lancer explicitement en administrateur.
- `curl -C -` **reprend** un téléchargement interrompu au lieu de tout recommencer.
- Toujours **vérifier l'empreinte SHA-256** d'un installeur téléchargé contre celle publiée par l'éditeur.

---

## Phase 1 : corriger des bugs

### Tester avec une valeur connue d'avance

**Bug :** la formule de distance inversait latitude et longitude (Rennes → Strasbourg : 1050 km au lieu de 700).

- **Comment le repérer :** comparer le résultat avec une valeur trouvée ailleurs (une distance réelle).
  Un écart **régulier** signe une erreur de formule : ici +50 % uniquement en est-ouest, car le code comptait
  un degré de longitude pour 111 km au lieu de 111 × cos(48°) ≈ 74 km (1 / cos 48° ≈ 1,5).
- **Comment corriger :** écrire la formule de référence à côté du code et comparer **terme à terme**.
  Découper les longues expressions en **variables nommées** (`lat1`, `lat2`, `deltaLon`) rend les inversions visibles.

> *La question à se poser :* « Quel cas puis-je calculer de tête ou trouver ailleurs pour vérifier mon code ? »

### Les pièges des nombres à virgule (`double`)

- Les arrondis peuvent donner `1.0000000000000002` là où on attend `1` : `Math.acos` renvoie alors `NaN`.
  Protection : `Math.min(1.0, valeur)`. Sur un million de latitudes au hasard, 3,8 % des cas tombaient dans le piège.
- **Ne jamais comparer des `double` avec `==`** : une distance « nulle » peut valoir 0,000095 km.

### La portée d'une variable

**Bug :** une nouvelle partie affichait les essais de la précédente, car la variable `essai` était déclarée
pour tout le programme, et non pour une partie.

- **Comment le repérer :** l'**exécution à la main**, en suivant la variable dans un tableau, tour après tour.
- **Comment corriger :** à la racine (la portée), pas avec un pansement. `essai = 0;` aurait marché, mais le piège
  serait resté. Un compteur de boucle `for (int i = 0; …)` n'existe que dans la boucle : le bug devient impossible.
- **Astuce :** supprimer une variable puis compiler, c'est trouver tous ses usages (`cannot find symbol`).

> *La question à se poser :* « Cette variable vit-elle aussi longtemps que ce qu'elle représente ? »

### Une recherche doit être déterministe

**Bug :** en mode « toutes les régions », un dé était relancé pendant la recherche : l'Alsace n'était reconnue
qu'une fois sur deux.

- **Comment le repérer :** appeler la méthode **1000 fois** avec la même entrée. Un résultat qui varie trahit du hasard caché.
- **Le principe :** une méthode qui *cherche* doit toujours donner la même réponse à la même question.
  Le code venait sans doute d'un copier-coller depuis la méthode de *tirage*, où le dé avait du sens.

### Le *fall-through* du `switch`

**Bug :** un `break` manquant après le didacticiel affichait « Retour au menu » en trop.

- **Le mécanisme :** les `case` sont des **étiquettes**, pas des blocs. Java saute à la bonne étiquette et exécute
  tout ce qui suit, jusqu'au premier `break`.
- **Comment le repérer :** `javac -Xlint:fallthrough` signale la ligne exacte.
- Un fall-through volontaire se signale par un commentaire.

---

## Phase 2 : centraliser les données (refactoring)

### Qu'est-ce qu'un refactoring ?

**Changer la structure du code sans changer son comportement.** Les changements de comportement voulus
(nouvelle formule, corrections de texte) se font dans des commits séparés.

### Le filet de sécurité : le test de caractérisation

Un test de caractérisation ne vérifie pas que le code est *juste* : il **photographie ce qu'il fait aujourd'hui**
(ici : 1397 lignes de recherches, distances, tirages et images), pour prouver ensuite que le nouveau code fait
exactement la même chose.

- Enregistrer la sortie dans un fichier de référence, puis après chaque étape : `diff reference.txt sortie.txt`.
- **Isoler les points de contact** du test avec le code testé (ici, 3 petites méthodes) : on peut alors changer
  toute l'API du programme sans toucher à la « photo ».
- **Quand le test trouve des écarts, les analyser avant de corriger.** À l'étape 3, les 40 écarts révélaient un bug
  de l'*ancien* code : une région de même capitale que la cible (Alsace pour le Grand Est) était refusée comme
  « saisie non reconnue ».

### Construire à côté, migrer, supprimer

1. Créer la nouvelle structure **à côté** de l'ancienne, sans l'utiliser.
2. Brancher les utilisateurs **un par un** (la recherche, puis le tirage, puis le pourcentage…), en testant après chaque étape.
3. Supprimer l'ancien code quand plus personne ne l'appelle (*Safe Delete*).

Le programme fonctionne à chaque commit, et on peut revenir à n'importe quelle étape.

### Les données ne sont pas du code

Un `switch` qui choisit une **valeur** (des coordonnées, un nom de fichier) est un tableau de données déguisé.
Un `switch` qui choisit un **comportement** est légitime.

> *La question à se poser :* « Est-ce que je pourrais écrire ça dans un tableur ? » Si oui, c'est une donnée :
> sa place est un `enum`, une liste ou un fichier.

### DRY : une connaissance à un seul endroit

*Don't Repeat Yourself.* Les coordonnées étaient copiées à 3 endroits, et la liste des régions à 5. Ajouter une
région demandait 6 modifications, et la Bourgogne-Franche-Comté avait été oubliée dans l'une d'elles.

- **Comment repérer une duplication :** chercher une valeur précise (`Ctrl+Shift+F`). Si elle apparaît plusieurs fois,
  se demander : « si l'une change, l'autre doit-elle changer aussi ? »
- **DRY concerne la connaissance, pas le texte.** Lille apparaît deux fois (Hauts-de-France et Nord-Pas-de-Calais) :
  ce n'est pas une duplication, ce sont deux régions qui partagent une capitale.
- **Le test de l'ajout :** « combien d'endroits dois-je modifier pour ajouter un élément ? » Plus d'un, c'est un signal d'alarme.

### Rendre explicite ce qui était implicite

L'« époque » d'une région existait déjà, mais seulement dans la *position* du code (premier ou second `switch`).
En lui donnant un nom (`Epoque.ANCIENNE`, `NOUVELLE`, `LES_DEUX`), les règles se lisent au lieu de se deviner.
Même chose pour le mode de jeu : `verifchoix != 1` est devenu `ModeRegions.reconnait(region)`.

### Les nombres magiques

`26 + 1`, `tab[26]`, `new double[100]` : des nombres que le programmeur doit garder en tête.
**Une taille se déduit des données** (`liste.size()`, `values().length`), elle ne s'écrit pas à la main.

### Les valeurs spéciales (sentinelles)

« Latitude = 0 » et « distance = 0 » voulaient dire « région introuvable ». Mais l'équateur existe, et deux régions
de même capitale sont à 0 km l'une de l'autre.

> *La règle :* dès que « absent » mérite d'être distingué, donne-lui sa propre représentation (`Optional`, `enum`),
> au lieu de l'encoder dans une valeur ordinaire (0, -1, `""`).

### Trouver un maximum sans trier

L'ancien code triait 27 distances pour n'en garder que la plus grande. **Un seul parcours suffit** :

```java
double max = 0;
for (RegionFr autre : RegionFr.values()) {
    max = Math.max(max, distance(cible, autre));
}
```

Avec des `double`, garder le **même ordre d'opérations** que l'ancien code quand on veut un résultat identique :
`(max - d) * 100 / max` et `(max - d) / max * 100` peuvent différer au dernier chiffre.

### Connaître la bibliothèque standard

Avant d'écrire un utilitaire, vérifier qu'il n'existe pas déjà : `Math.toRadians`, `Math.max`, `Math.round`,
`String.join`, `Collator`, `HashMap`… Chaque méthode maison remplacée, c'est du code en moins à maintenir et à tester.

### Trier du texte en français

Le tri par défaut de Java compare les **codes** des caractères : `Î` (206) passe après `Z` (90),
et « Île-de-France » finit en dernier. Un `Collator.getInstance(Locale.FRENCH)` trie comme un dictionnaire.

### Tester une spécification à ses limites, avant de la coder

« Pourcentage par rapport à la métropole » semblait clair, jusqu'à la question : « et si la cible est la Martinique ? ».
Passer chaque règle au crible des cas extrêmes : vide, zéro, maximum, l'élément « différent des autres ».

### Vérifier un changement de comportement volontaire

Même voulu, un changement se vérifie :

1. **seule la partie visée a bougé** (ici : en masquant les pourcentages, 0 différence ailleurs) ;
2. **les invariants tiennent** : un pourcentage est toujours entre 0 et 100, une région face à elle-même vaut 100 % ;
3. ensuite seulement, on remplace la référence du test de caractérisation.

C'est en écrivant ces invariants qu'est apparu un bug ancien : une distance de quelques centimètres donnait 99 %.

### Tronquer n'est pas arrondir

`(int) 99.9999` donne `99` : la conversion **coupe** les décimales. Pour une valeur affichée, utiliser `Math.round`.

### Les caractères d'échappement traversent plusieurs couches

Une commande qui modifie du code Java passe par le shell, puis par l'outil (`sed`), puis par Java.
Un `\n` écrit dans le code peut être compris comme un vrai saut de ligne, et une apostrophe peut fermer une chaîne
du shell. Pour modifier un texte littéral, préférer l'éditeur ou l'outil de remplacement de l'IDE.

### Les notions Java rencontrées

- **`enum` avec champs, constructeurs et méthodes.** En Java, un `enum` est une vraie classe dont les constantes
  sont les seules instances. Un constructeur peut en appeler un autre avec `this(...)`.
- **Le bloc `static { … }`** : exécuté une seule fois au chargement de la classe (ici, pour construire un index).
- **`HashMap`** : retrouver un élément par sa clé directement, au lieu de tester 35 `case`.
- **`Optional`** : « une valeur, ou rien ». `ofNullable`, `filter`, `map` (si la fonction renvoie `null`,
  le résultat devient vide), `orElse`, `isEmpty`, `orElseThrow`.
- **Les références de méthode** : `mode::reconnait`, `Region::depuis`, `RegionFr::getImage`.
- **Les méthodes `static`** : une méthode qui ne dépend d'aucun champ de l'objet n'a pas besoin d'instance
  (`Region.convertisseur`).
- **La méthode de fabrique** : `Region.depuis(regionFr)`, une alternative nommée au constructeur.
- **Les imports** : un import nommé l'emporte sur `*` (`java.util.List` contre `java.awt.List`),
  et `java.lang` (`String`, `Math`…) est importé automatiquement.
- **Un champ plutôt qu'une liste à part** : ajouter la `Zone` dans chaque ligne de l'`enum` oblige chaque future
  région à la préciser, et le compilateur refuse celle qui l'oublie.

> *Note (Phase 3.1) :* la classe `Region` citée ici n'existe plus. `Region.convertisseur` est devenue
> `RegionFr.simplifier`, et `Region.depuis` a disparu avec la classe : le jeu manipule directement les `RegionFr`.
> Les notions, elles, restent valables.

---

## Petits correctifs

### Dire directement ce qu'on veut

Le didacticiel remplaçait une saisie invalide par le texte `"1"`, pour la **reconvertir** ensuite en nombre.
L'intention était « rester dans le didacticiel » : on l'écrit directement, `boucle = 1;` dans le `catch`.

> *La question à se poser :* « Est-ce que je fabrique une donnée intermédiaire juste pour la retransformer ? »
> Si oui, il y a sans doute un chemin plus direct. Et un même problème (une saisie invalide) devrait se traiter
> de la même façon partout dans le programme.

### Tous les espaces ne se valent pas

Un nombre comme « 27 208 » contient un espace **insécable** : il ne doit pas être coupé en fin de ligne.
Unicode en propose plusieurs : U+00A0 (insécable classique) et U+202F (fine insécable, utilisée par le format
français de Java depuis la version 13). Certaines polices affichent U+202F comme un carré vide : on choisit donc
explicitement le séparateur avec `DecimalFormatSymbols`. Et comme la superficie est affichée à deux endroits,
le formatage est écrit **une seule fois**, dans `Message.avecmilliers` (DRY, même pour un petit détail).

### Séparer deux modifications en deux commits

Quand un fichier contient deux corrections indépendantes, on peut les commiter séparément :

- dans IntelliJ, la fenêtre *Commit* permet de cocher les morceaux (*hunks*) à inclure ;
- en ligne de commande : `git add -p` propose chaque morceau, un par un ;
- sans ces outils : mettre de côté le fichier final, repartir de la version commitée (`git checkout fichier`),
  réappliquer la première correction et commiter, puis remettre le fichier final et commiter le reste.
  Vérifier à la fin que le diff total est identique à celui de départ.

Attention : après un `git checkout`, Git réécrit le fichier selon le `.gitattributes`, avec des fins de ligne
CRLF sous Windows. Un script qui cherche des `\n` seuls ne trouvera plus rien.

---

## Phase 3.1 : séparer les règles de l'affichage

### Une classe, une raison de changer

`Region.jeu()` faisait tout à la fois : demander la saisie, chercher la région, calculer la distance, choisir l'indice,
compter les essais **et** afficher les popups. On ne pouvait donc pas vérifier une règle (« 5 échecs = défaite »)
sans cliquer. Désormais :

- **`Partie`** contient les règles et ne connaît pas `JOptionPane` : elle reçoit une saisie (`proposer`) et répond
  (un `Essai`, ou rien si la saisie est inconnue) ;
- **`Message`** demande, transmet et affiche : il ne décide de rien.

Les règles changent avec le *game design* (6 essais ? un indice de plus ?), l'affichage avec l'interface (Swing en
Phase 4, une page web un jour). Deux raisons de changer, deux classes. C'est le **principe de responsabilité unique**.

> *La question à se poser :* « Puis-je tester cette règle sans écran ni clavier ? » Si non, elle est mal rangée.
> Le signe qui ne trompe pas : un `if` de règle du jeu juste à côté d'un `showMessageDialog`.

### Un objet qui protège ses règles (encapsulation)

L'ancien code signalait la fin de partie en forçant `compteur = 5`, que la victoire, la défaite et l'abandon
utilisaient tous les trois. Résultat : impossible de les distinguer ensuite, d'où le bug du message d'abandon.
`Partie` remplace ce nombre magique par un `enum Etat { EN_COURS, GAGNEE, PERDUE, ABANDONNEE }` et protège
ses **invariants** (ce qui doit toujours être vrai) :

- les champs sont `private` : personne ne peut modifier l'état de l'extérieur ;
- `getEssais()` renvoie `Collections.unmodifiableList(essais)` : une vue en lecture seule, l'interface peut lire
  les essais mais pas en ajouter ;
- jouer dans une partie terminée lève une `IllegalStateException` : c'est une **erreur de programmation**, pas une
  saisie du joueur, donc on échoue tout de suite et bruyamment au lieu de continuer dans un état absurde.

> *La question à se poser :* « Qu'est-ce qui doit toujours être vrai pour cet objet, et qui pourrait le casser ? »

### Ranger chaque calcul chez celui qui possède les données

- La **distance** entre deux régions ne dépend que de leurs coordonnées : elle va dans `RegionFr` (`a.distance(b)`).
- Le **pourcentage** est une règle du jeu (la formule B) : il va dans `Partie`.
- La **phrase** « La capitale régionale de la région recherchée est… » est de l'affichage : elle reste dans `Message`.
  `Indice` ne porte que l'**ordre** des indices, qui est une règle.

Le détour de la Phase 2 disparaît : `pourcentage` n'a plus besoin de retrouver la `RegionFr` à partir d'une clé,
puisque le jeu manipule directement les `RegionFr`. `Region` (copie modifiable) et `superinterface` (distance
stockée en `String`, tableau de 100 cases dont 5 servaient) sont supprimées.

### Tester ce qui n'était pas testable : les doublures

Pour photographier l'ancien `jeu()`, plein de popups, on a remplacé `JOptionPane` et `JFrame` par des **doublures**
(*test doubles*) : de fausses classes, de même nom et de mêmes méthodes, qui lisent des saisies écrites à l'avance
et écrivent chaque message dans un fichier. Elles sont glissées à la place des vraies au lancement, sans toucher
au code du jeu :

```
javac --patch-module java.desktop=doublures -d doublures-out doublures/javax/swing/*.java
java  --patch-module java.desktop=doublures-out -Djava.awt.headless=true -Dscript=s1.txt -cp out Lanceur 1
```

Le tirage au hasard est rendu reproductible en fixant la graine du `Random`. 300 sessions générées au hasard
(101 victoires, 225 défaites, abandons, liste, 3 modes) ont été jouées sur l'ancienne et la nouvelle version :
**77 752 lignes identiques**. C'est un moyen de dernier recours : une fois les règles dans `Partie`, un simple
test les vérifie en quelques millisecondes, sans aucune doublure. La difficulté du filet *mesure* le mélange
des responsabilités.

### Le filet révèle des bugs d'origine

En lisant l'ancien code pour le reproduire exactement, deux bugs présents depuis le début sont apparus. Ils ont
été corrigés **après** le refactoring, chacun dans son commit, avec un `diff` qui montre exactement ce qui change :

- le message « Vous avez abandonné » n'a jamais été affiché (le `compteur = 5` sautait la condition) :
  199 fins de partie concernées dans les scénarios ;
- « 1 pour avoir la liste » ne marchait qu'en mode « nouvelles régions » : 18 cas où « Saisie non reconnue »
  devient la liste.

### Le piège de l'ordre d'initialisation `static`

Premier lancement après le déplacement de `simplifier` dans `RegionFr` : `ExceptionInInitializerError`. Les champs
et blocs `static` s'initialisent **dans l'ordre du fichier**. Le bloc `static` qui remplit l'index `PAR_CLE` appelle
`getCle()`, donc `simplifier()`, qui utilise le `Pattern ACCENTS`… déclaré plus bas, et encore `null` à ce moment-là.
Correction : déclarer `ACCENTS` avant le bloc. (Une constante comme `RAYON_TERRE = 6371` n'a pas ce problème :
le compilateur recopie directement sa valeur partout où elle sert.)

> *La question à se poser :* quand un bloc `static` appelle une méthode, « de quels champs `static` dépend-elle,
> et sont-ils déclarés avant ? »

### Les notions Java rencontrées

- **`record`** (Java 16) : `record Essai(RegionFr proposition, double distance, int pourcentage) {}` écrit en une
  ligne le constructeur, les accesseurs (`essai.distance()`), `equals`, `hashCode` et `toString`. Ses champs sont
  `final` : un essai joué ne change plus. C'est la bonne forme pour une donnée qui n'a pas de comportement.
- **`enum` imbriqué** : `Partie.Etat` n'a de sens qu'à l'intérieur d'une partie.
- **`Collections.unmodifiableList`** : une vue en lecture seule (toute modification lève `UnsupportedOperationException`).
- **Les exceptions de programmation** : `IllegalStateException` (l'objet n'est pas dans le bon état),
  `IllegalArgumentException` (un paramètre est invalide).
- **`StringBuilder`** : construire un texte en plusieurs morceaux dans une boucle.
- **`==` entre constantes d'`enum`** : chaque constante existe en un seul exemplaire, `proposition == cible`
  est donc correct (contrairement à deux `String`, à comparer avec `equals`).

---

## Phase 3.2 : Maven, JUnit et intégration continue

### Pourquoi un outil de build

Jusqu'ici, compiler demandait de connaître la bonne commande (`javac -encoding UTF-8 -d out main.java`), et
IntelliJ avait été réglé à la main (dossier de code, dossier exclu, dossier de travail). Rien de tout ça n'était
écrit dans le dépôt. Le **`pom.xml`** décrit le projet une fois pour toutes : version de Java, encodage,
dépendances (JUnit), versions des plugins, classe à lancer. N'importe quel IDE et n'importe quelle machine
(y compris les serveurs de GitHub) en tirent la même construction.

> *La question à se poser :* « Quelqu'un qui clone le dépôt peut-il compiler et tester avec **une seule**
> commande, sans me demander comment ? »

### Les conventions de Maven

Maven préfère les **conventions** à la configuration : si on range les fichiers à l'endroit attendu,
il n'y a rien à déclarer.

| Dossier | Contenu |
|---|---|
| `src/main/java` | le code du jeu |
| `src/main/resources` | les fichiers non Java (images), copiés à côté des classes et dans le `.jar` |
| `src/test/java` | les tests, compilés et lancés à part, jamais embarqués dans le jeu |
| `target/` | tout ce que Maven produit (classes, rapports, `.jar`) ; ignoré par Git, on peut le supprimer |

Le **cycle de vie** enchaîne des phases dans un ordre fixe, et demander une phase lance toutes les précédentes :
`compile` → `test` → `package` (le `.jar`) → `verify`. `.\mvnw.cmd package` compile donc **et teste** avant
d'assembler : un jeu dont les tests échouent n'est pas empaqueté.

**Les dépendances** sont téléchargées depuis Maven Central et gardées dans `~/.m2`. Le *scope* `test` indique
que JUnit ne sert qu'aux tests. Le **BOM** (`junit-bom`) fixe en un seul endroit la version de tous les modules
de JUnit (DRY, appliqué aux dépendances).

**Les versions sont fixées** (plugins, et Maven lui-même via le wrapper) : sans cela, le même `pom.xml` pourrait
construire différemment dans six mois. Ce sont les dernières versions **stables**, pas les bêta.

### Le Maven Wrapper

`mvnw` / `mvnw.cmd` sont de petits scripts versionnés qui téléchargent la version de Maven inscrite dans
`.mvn/wrapper/maven-wrapper.properties`, puis la lancent. Personne n'a besoin d'installer Maven, et tout le monde
utilise la même version. Comme en Phase 0, l'**empreinte SHA-256** du téléchargement est inscrite
(`distributionSha256Sum`) : le wrapper refuse un fichier altéré. Elle a été calculée après avoir vérifié le
fichier avec l'empreinte SHA-512 publiée par Apache.

Piège des fins de ligne : un script shell en CRLF échoue sous Linux (`/bin/sh^M: not found`), un `.cmd` en LF peut
échouer sous Windows. Le `.gitattributes` les impose (`mvnw text eol=lf`, `*.cmd text eol=crlf`), et le bit
exécutable de `mvnw` est enregistré dans Git (`git update-index --chmod=+x mvnw`), car Windows ne le connaît pas.

### Les ressources au lieu des chemins relatifs

`new File("regions/bretagne.png")` part du **dossier courant** : lancé depuis un autre dossier, ou depuis un `.jar`,
le jeu ne trouvait plus ses images. `representation.class.getResource("/regions/bretagne.png")` les cherche dans
le **classpath** : à côté des classes compilées, ou à l'intérieur du `.jar`. Le `/` initial part de la racine du
classpath. `getResource` renvoie `null` si la ressource n'existe pas : un test vérifie que l'image de chaque
région est bien là.

### JUnit

```java
@Test
@DisplayName("Cinq essais ratés font perdre la partie")
void defaite() {
    Partie partie = jouer(RegionFr.BRETAGNE, ModeRegions.NOUVELLES,
            "Corse", "Normandie", "Occitanie", "Grand Est", "Guyane");   // préparer et agir

    assertEquals(Partie.Etat.PERDUE, partie.getEtat());                  // vérifier
}
```

- Un test = une méthode annotée `@Test`, qui vérifie **un** comportement, avec un nom qui dit lequel.
- Structure **Préparer / Agir / Vérifier** (*Arrange / Act / Assert*).
- `assertEquals(attendu, obtenu)` : l'ordre compte pour le message d'erreur. `assertEquals(a, b, tolérance)` pour
  des `double`, `assertThrows` pour une exception attendue. Un dernier paramètre texte précise le cas en échec.
- **Tests paramétrés** : `@ParameterizedTest` avec `@CsvSource` (un tableau de cas) ou `@EnumSource` (une
  exécution par constante d'`enum`) ; un seul test vérifie ainsi les 35 images.
- Les tests sont dans le même package que le code (ici, le package par défaut) : ils voient tout ce qui n'est pas
  `private`.
- Dans IntelliJ : flèche verte dans la marge pour lancer un test, `Ctrl+Shift+F10` pour lancer celui sous le curseur.

**Un test qui ne peut pas échouer ne prouve rien.** Pour le vérifier, on réintroduit volontairement un bug et on
regarde les tests rougir (c'est le principe du *mutation testing*) : l'inversion latitude/longitude de la Phase 1
fait échouer 4 tests, « 6 essais au lieu de 5 » en fait échouer 2. Puis on annule (`git checkout -- fichier`).

### Ce que les tests ont appris en chemin

- **La distance d'une région à elle-même valait 9 cm.** Près de 1, `acos` amplifie énormément les erreurs
  d'arrondi : 10⁻¹⁶ sur le cosinus devient 10⁻⁸ radian, soit des centimètres sur Terre. Sans effet sur le jeu
  (la victoire compare des régions, pas des distances), mais un test sur des `double` doit toujours avoir
  une **tolérance** adaptée au calcul.
- **Les distances dépendaient de la langue du système.** `String.format("%.2f", d)` écrit `698,45` sur un Windows
  français et `698.45` sur un serveur en anglais. On impose `Locale.FRENCH`, et un test simule un système anglais
  avec `Locale.setDefault(Locale.US)`, en restaurant la valeur d'origine dans un `finally` pour ne pas perturber
  les autres tests.

> *La question à se poser :* « Mon code dépend-il de quelque chose qui change d'une machine à l'autre ? »
> (dossier courant, langue, fuseau horaire, fins de ligne, encodage). L'intégration continue, qui tourne sur une
> autre machine, est faite pour le révéler.

### Les anciens réglages de l'IDE entrent en conflit avec Maven

Premier lancement dans IntelliJ après le passage à Maven : `Maven resources compiler: Failed to copy
'…\out\production\francle\docs\feuille-de-route.md'`. La cause : en Phase 0, sans outil de build, la racine du
projet avait été marquée à la main comme dossier de code (dans `.idea/francle.iml`). En ouvrant le `pom.xml`,
IntelliJ a **ajouté** la configuration de Maven mais **gardé** ce réglage manuel. Il traitait donc toute la racine
comme du code et copiait dans `target/classes` tout ce qui n'était pas du Java (`docs/`, et même l'ancien dossier
de compilation `out/`, qui a disparu pendant la copie).

- **Comment le repérer :** un chemin absurde dans l'erreur (`target/classes/out/production/…`, un dossier de
  compilation copié dans un autre) ; puis *File > Project Structure* (`Ctrl+Alt+Shift+S`) → *Modules* → *Sources* :
  la racine apparaît en bleu.
- **Comment corriger :** décocher *Sources* sur la racine, puis *Reload All Maven Projects* dans l'onglet Maven ;
  ou, plus radical, fermer IntelliJ, supprimer `.idea` et rouvrir le `pom.xml` : IntelliJ reconstruit tout depuis
  le `pom.xml`.
- Le dépôt, le build en ligne de commande et la CI n'étaient pas touchés : `.idea/` et `out/` ne sont pas versionnés.

> *Comment le penser :* une connaissance (« où est le code ») ne doit vivre qu'à **un seul endroit, versionné**.
> En adoptant un outil de build, on **supprime** les réglages manuels qu'il remplace au lieu de les empiler.
> C'est DRY, appliqué à la configuration.

### L'intégration continue

`.github/workflows/ci.yml` décrit ce que GitHub exécute à chaque PR et à chaque push sur `main`, sur une machine
Linux neuve : récupérer le code (`actions/checkout`), installer le JDK 21 (`actions/setup-java`, avec cache des
dépendances Maven), puis `./mvnw -B verify`. Le résultat (✅ ou ❌) s'affiche sur la PR, avant la fusion.
La « machine neuve » est le vrai intérêt : ce qui ne marche que chez moi (un fichier oublié dans le commit,
un réglage local) y échoue tout de suite.

---

## Phase 3.3 : un fichier par classe, des packages

### Le code mort se supprime, il ne se range pas

Avant de répartir les classes, on retire ce qui ne sert à rien : la classe vide `commentjouer` (créée dans `main`
mais jamais utilisée) et les brouillons en commentaire (`interfacerapide`, `Statistiques`, `internet ?`).
Ranger du code mort dans des packages, c'est lui donner l'air d'être vivant. Les **idées** qu'il contenait ne sont
pas perdues : elles passent dans la feuille de route, où on les retrouvera (et l'ancien code reste dans `archive/`
et dans l'historique Git).

> *La question à se poser :* « Ce commentaire est-il une explication du code, ou une idée pour plus tard ? »
> Une explication reste dans le code ; une idée va dans la liste des choses à faire.

### Un fichier par classe

Java n'autorise qu'**une classe `public` par fichier**, qui porte le nom du fichier. Les autres classes d'un même
fichier (« classes auxiliaires ») sont tolérées, mais `javac -Xlint:all` les signale, et elles sont introuvables :
qui chercherait `Partie` dans `main.java` ? Un fichier par classe, c'est :

- **trouver** une classe par son nom (`Ctrl+N` dans IntelliJ) ;
- des **diffs lisibles** : un commit qui change les règles ne touche que `Partie.java` ;
- des **imports précis** par fichier : on voit d'un coup d'œil de quoi dépend chaque classe
  (`Partie` n'importe rien de `javax.swing` : la preuve qu'elle n'affiche rien).

Les jokers comme `import javax.swing.*` disparaissent au passage : un import nommé dit exactement ce qu'on utilise.

### Les conventions de nommage

| Élément | Convention | Exemples |
|---|---|---|
| Classe, `enum`, `record` | `UpperCamelCase` | `Partie`, `RegionFr`, `Francle` |
| Méthode, variable | `lowerCamelCase` | `proposer`, `getCible`, `distanceMax` |
| Constante (`static final`) | `MAJUSCULES_SOULIGNEES` | `ESSAIS_MAX`, `RAYON_TERRE` |
| Package | minuscules, à l'envers du nom de domaine | `fr.francle.jeu` |

Ce n'est pas qu'une question de goût : `main` (une classe) se confondait avec `main` (la méthode). Le renommage
est fait dans un **commit séparé** du découpage, pour que chacun reste lisible (`Shift+F6` dans IntelliJ renomme
partout d'un coup, fichier compris). Les méthodes aux noms d'origine (`onmetlimage`, `messagedefin`…) seront
renommées en Phase 4, quand l'interface sera réécrite.

Piège Windows : son système de fichiers ignore la casse (`representation.java` et `Representation.java` sont
le même fichier pour lui, pas pour Linux ni pour Git). Toujours renommer avec `git mv` (ou l'IDE), puis vérifier
avec `git ls-files` que Git a bien enregistré la nouvelle casse.

### Les packages : ranger par responsabilité

Un package est un **dossier** et un **espace de noms** : la classe `Partie` du package `fr.francle.jeu` s'appelle
en entier `fr.francle.jeu.Partie`, et vit dans `src/main/java/fr/francle/jeu/Partie.java`. Chaque fichier commence
par `package fr.francle.jeu;`, et une classe d'un autre package s'utilise avec un `import`.

On a rangé **par responsabilité**, en reprenant la séparation de la 3.1 :

```
fr.francle.ui        Francle, Message, Parametres, Representation
      │ utilise
      ▼
fr.francle.jeu       Partie, Essai, Indice
      │ utilise
      ▼
fr.francle.donnees   RegionFr, ModeRegions, Epoque, Zone
```

Les flèches ne vont **que vers le bas** : les données ignorent qu'il existe un jeu, le jeu ignore qu'il existe des
popups. C'est ce qui permettra en Phase 4 de remplacer tout `ui` par une fenêtre Swing **sans toucher** à `jeu` ni à
`donnees`. Une flèche vers le haut (`RegionFr` qui appellerait `Message`) serait une **dépendance circulaire** :
impossible alors de changer une couche sans toucher l'autre.

> *La question à se poser :* pour chaque `import fr.francle.…` : « Est-ce que ça va dans le bon sens ? »
> Les imports en tête de fichier rendent ces dépendances visibles ; c'est un des intérêts du découpage.

### La visibilité : ouvrir le moins possible

| Mot-clé | Visible depuis |
|---|---|
| `private` | la classe seule |
| *(rien)* : visibilité du package | les classes du même package |
| `protected` | le package, plus les sous-classes (héritage, pas encore utilisé ici) |
| `public` | partout |

Tant que tout était dans le package par défaut, la visibilité du package voulait dire « tout le monde ». Avec
trois packages, il faut choisir. La règle : **commencer fermé, et n'ouvrir que ce qu'un autre package utilise
vraiment**. Concrètement, on a déplacé les fichiers, puis **compilé** : c'est le compilateur qui dit ce qui doit
devenir `public` (ici, l'analyse faite avant était juste : tout a compilé du premier coup).

- `public` : `RegionFr`, `ModeRegions`, `Partie`, `Essai`, `Indice`, `Partie.Etat`… car `ui` et `jeu` s'en servent.
- visibles du **seul package** : `ModeRegions.peutTirer` et `reconnait` (seul `RegionFr` s'en sert),
  `RegionFr.simplifier`, `Partie.pourcentage`, le brouillon `Partie.fleche`, et les classes `Message`,
  `Parametres`, `Representation` (seul `Francle` s'en sert).

Pourquoi fermer ? Tout ce qui est `public` est une **promesse** : d'autres parties du code peuvent s'en servir, donc
on ne peut plus le changer librement. Ce qui reste fermé peut être modifié sans risque hors de son package.

Les **tests** sont rangés dans le **même package** que la classe testée (`src/test/java/fr/francle/jeu/PartieTest.java`) :
ils voient donc ce qui est visible du package, comme `Partie.pourcentage`, sans qu'on ait à l'ouvrir pour eux. Le
test des images a dû déménager de `RegionFrTest` (package `donnees`) vers `RepresentationTest` (package `ui`) :
un test de `donnees` ne doit pas dépendre de l'interface, pour la même raison que le code.

### Ce que le compilateur ne vérifie pas

Après le passage aux packages : compilation OK, 71 tests au vert, `BUILD SUCCESS`… et un `.jar` qui ne se lançait
plus (`impossible de trouver ou de charger la classe principale Francle`). Le `pom.xml` déclarait encore la classe
à lancer sous son ancien nom ; or un nom écrit dans un fichier de configuration (XML, texte) n'est **pas vérifié
par le compilateur**, et aucun test ne lançait le `.jar`.

Méthode habituelle : **reproduire** (lancer le `.jar`), **corriger** (`fr.francle.ui.Francle`), puis écrire un
test qui l'aurait attrapé (`LancementTest` lit le `pom.xml` et vérifie que la classe existe et a une méthode `main`),
et vérifier qu'il **échoue** avec l'ancienne valeur avant de passer avec la nouvelle.

> *La question à se poser :* après un renommage ou un déplacement, « Où ce nom est-il écrit **en dehors du code
> Java** ? » (configuration, scripts, documentation, chaînes de caractères). `Ctrl+Shift+F` (chercher dans tout le
> projet) les trouve ; le refactoring d'IntelliJ propose aussi de les mettre à jour (*Search in comments and strings*).

### Les notions Java rencontrées

- **`package` et `import`** : le nom complet d'une classe, l'arborescence de dossiers qui doit lui correspondre.
- **Les quatre niveaux de visibilité**, et le fait qu'un `enum` ou une classe imbriquée (`Partie.Etat`) a sa propre
  visibilité, à ouvrir elle aussi si un autre package s'en sert.
- **La réflexion** (`Class.forName`, `getMethod`, `Modifier.isStatic`) : manipuler une classe à partir de son nom
  sous forme de texte, utilisée dans `LancementTest`.

---

## Phase 4.1 : la flèche de direction et les réglages

### Un brouillon peut cacher plusieurs bugs

Le brouillon `fleche()` avait un bug annoncé (les degrés passés à `Math.sin` sans conversion, le piège de la
Phase 1) et un bug caché : il calculait le cap **de la cible vers la proposition**. La flèche aurait été juste en
apparence, mais aurait pointé à l'envers. On l'a vu en comparant la formule ligne à ligne avec sa définition :
`atan2(sin Δλ · cos φ2, …)` donne le cap **du point 1 vers le point 2**, donc le point 1 doit être la proposition
(là où est le joueur) et le point 2 la cible (là où il doit aller).

> *La question à se poser :* pour toute fonction à deux arguments du même type (`distance(a, b)`, `azimut(a, b)`,
> `copier(source, destination)`), « Est-ce que l'ordre compte ? » La distance est symétrique, l'azimut ne l'est pas.
> Le nom des paramètres doit le dire (`depuis`, `vers`), et un test doit vérifier les deux sens (Rennes → Strasbourg
> donne l'est, Strasbourg → Rennes l'ouest).

### Découper un problème : calcul d'un côté, classement de l'autre

`Direction` sépare deux étapes, testées chacune à part :

1. `azimut(depuis, vers)` : de la trigonométrie, qui renvoie un nombre (82,32°) ;
2. `depuisAzimut(angle)` : un classement, qui range ce nombre dans l'un des 8 secteurs de 45°.

La deuxième se teste sans aucune région, avec des angles choisis **aux limites** : 22,4° doit donner le nord et
22,6° le nord-est. C'est là que vivent les bugs (un `<` au lieu d'un `<=`, un secteur décalé de 22,5°). Le tour de
passe-passe : `Math.round(angle / 45)` donne le numéro du secteur dont le centre est le plus proche, et `% 8`
ramène le secteur 8 (de 337,5° à 360°) sur le nord.

### Vérifier un calcul par un autre chemin

Pour l'azimut de référence, le test contenait d'abord « ≈ 80° », une estimation de tête ; il a échoué (82,32°). Changer
le test pour qu'il passe aurait été une erreur : on ne sait pas encore qui a tort. On a recalculé la valeur par une
**méthode indépendante** (les deux villes en vecteurs 3D, projetés sur le plan tangent à Rennes) : 82,32° aussi.
Deux méthodes différentes qui tombent d'accord, c'est une vraie preuve ; une estimation de tête n'en est pas une.

> *La question à se poser :* quand un test échoue, « Qui a tort, le code ou la valeur attendue ? » Ne jamais
> recopier dans le test la valeur que donne le code : le test ne vérifierait plus rien.

### Les cas où la réponse n'existe pas

À 0 km, il n'y a pas de direction : `atan2(0, 0)` renvoie 0, soit « nord », ce qui serait faux. Ce cas arrive
vraiment : en mode « toutes les régions », Hauts-de-France et Nord-Pas-de-Calais ont toutes deux Lille pour
capitale. Plutôt qu'un `null` (qui ferait planter l'affichage), on ajoute une valeur explicite `SUR_PLACE` (●).
On compare la distance à 1 km plutôt qu'à 0 : les arrondis des `double` peuvent donner quelques micromètres au
lieu de 0 pile (le piège de la Phase 1).

### Séparer l'état de son affichage

`Parametres` mélangeait deux choses : **ce qui est réglé** (trois `int` valant 0, 1 ou 2) et **comment on le
demande** (des popups). La Phase 4.3 remplacera les popups par des menus ; si l'état restait dedans, il faudrait
tout réécrire. `Reglages` ne garde que l'état, avec les bons types : un `ModeRegions` au lieu de `0/1/2`, des
`boolean` au lieu de « 0 = avec, 1 = sans ». `reglages.isAvecImages()` se lit tout seul,
`getChoiximage() == 0` demandait de connaître la convention. C'est le même raisonnement que `Partie` en
Phase 3.1, appliqué aux réglages : le modèle d'un côté, la vue de l'autre.

### Les notions Java rencontrées

- **Un `enum` avec des champs** (`symbole`) et un **tableau constant** (`ROSE`) qui fixe un ordre.
- **`Math.atan2(y, x)`** : l'angle d'un point, dans le bon quadrant (contrairement à `atan(y / x)`), entre −180° et
  180° ; **`Math.toRadians` / `Math.toDegrees`** ; le modulo pour ramener un angle entre 0° et 360°.
- **Les tests paramétrés avec `@CsvSource`** : JUnit convertit tout seul le texte `"NORD_EST"` en `Direction.NORD_EST`.

---

## Phase 4.2 : la fenêtre principale

### La programmation événementielle

Avec les popups, le programme menait la danse : `showInputDialog` **bloquait** jusqu'à la réponse, puis la ligne
suivante s'exécutait, dans une boucle `while`. Avec une fenêtre, c'est le joueur qui mène : il peut cliquer
« Valider », « Abandonner » ou « Nouvelle partie » dans n'importe quel ordre. Le programme ne déroule plus une
histoire, il **réagit** :

```java
valider.addActionListener(e -> jouer());   // « quand on cliquera sur Valider, appelle jouer() »
```

Cette ligne n'appelle **pas** `jouer()` : elle **inscrit** un écouteur, que Swing appellera plus tard, à chaque
clic. `e -> jouer()` est une *lambda* : une petite fonction sans nom, passée comme une valeur. Conséquence :
plus de boucle de jeu. L'état de la partie ne vit plus dans des variables locales de `main`, mais dans les
**champs** de `Fenetre` (`partie`, les composants), qui survivent entre deux clics.

> *La question à se poser :* « Qu'est-ce qui déclenche ce code, et dans quel état est le programme à ce
> moment-là ? » Par exemple : que se passe-t-il si on clique « Valider » après la fin de la partie ?
> (Réponse : rien, car le bouton est désactivé. Sans ça, `Partie` lèverait son `IllegalStateException`.)

### L'Event Dispatch Thread (EDT)

Un *thread* (fil d'exécution) est une suite d'instructions exécutée par la machine ; un programme peut en avoir
plusieurs **en même temps**. Swing n'est pas prévu pour ça : si deux fils modifient le même composant à la
fois, l'affichage peut se corrompre, sans erreur et de façon imprévisible. D'où la règle : **tout ce qui touche à
l'interface se fait sur un seul fil, l'EDT**. Les écouteurs sont déjà appelés sur l'EDT ; seul `main`, qui tourne
sur le fil principal, doit y confier la création de la fenêtre :

```java
SwingUtilities.invokeLater(() -> new Fenetre().afficher());
```

Corollaire : un écouteur doit être **rapide**. Pendant qu'il s'exécute, l'EDT ne fait rien d'autre et la fenêtre
est figée. Un calcul long (un téléchargement, par exemple) se fait sur un autre fil (`SwingWorker`), qui
renvoie le résultat à l'EDT.

### Les layouts : décrire des règles, pas des positions

On ne place pas les composants au pixel près : on choisit un **gestionnaire de disposition** (*layout manager*) qui
les place selon des règles, et qui suit quand la fenêtre change de taille ou que la police grossit (écran à 150 %).

- `BorderLayout` : cinq zones (`NORTH`, `SOUTH`, `EAST`, `WEST`, `CENTER`) ; le centre prend la place qui reste.
- `FlowLayout` : les composants à la suite, comme des mots dans une ligne (la barre de boutons).

Une interface réelle **imbrique** des panneaux (`JPanel`), chacun avec son layout : la fenêtre est un `BorderLayout`
dont la zone sud est elle-même un `BorderLayout`, qui contient une ligne en `FlowLayout`. `frame.pack()` donne
ensuite à la fenêtre la taille juste nécessaire.

### Modèle et vue : `JTable` et `AbstractTableModel`

Une `JTable` ne stocke **aucune donnée**. Elle demande chaque case à son **modèle** (`getValueAt(ligne, colonne)`),
qui va la lire dans la `Partie`. On a donc trois rôles distincts :

| Rôle | Classe | Sait… |
|---|---|---|
| Les données et les règles | `Partie` | ce qui s'est joué, sans rien afficher |
| Le modèle du tableau | `TableauEssais` | traduire la partie en lignes et colonnes de texte |
| La vue | `JTable` | dessiner des cases, sans savoir ce qu'elles veulent dire |

Le modèle doit **prévenir** la vue quand ses données changent : `fireTableDataChanged()` (tout a pu changer) ou
`fireTableRowsUpdated(1, 1)` (seule la ligne 1). Oublier cet appel est le bug classique : les données sont justes
mais l'écran ne bouge pas. `TableauEssaisTest` le vérifie en branchant son propre écouteur sur le modèle, comme
le ferait la `JTable`. C'est le même mécanisme d'événements que les boutons, dans l'autre sens.

### Le renderer est un tampon, pas une case

Pour dessiner 25 cases, la `JTable` n'utilise pas 25 composants. Elle prend **un seul** `JLabel` (le *renderer*),
le règle pour la case 1, le dessine, le règle pour la case 2, etc., comme un tampon encreur. Conséquence : le
`DefaultTableCellRenderer` remet la police du tableau **à chaque case**. Un `setFont` fait une seule fois serait
écrasé. Pour agrandir les flèches, il faut redéfinir `getTableCellRendererComponent` et changer la police **après**
l'appel à `super`.

### Les composants restent bêtes, la logique se teste à part

`Fenetre` crée des composants, les dispose et branche les écouteurs : rien d'autre. Tout ce qui demande une
réflexion a été sorti dans des classes sans fenêtre, donc testables : les phrases (`Textes`), le tableau
(`TableauEssais`), le choix et la taille des images (`Representation.silhouette`, `carte`, `ajuster`), et la règle
des indices révélés (`Partie.indicesReveles`). La raison est très concrète : sur la machine d'intégration continue,
il n'y a pas d'écran, et `new JFrame()` y lève une `HeadlessException`.

### Vérifier à l'écran, pas seulement avec des tests

Les 144 tests passaient, et pourtant la fenêtre dépassait de l'écran et les flèches étaient minuscules. Des tests
ne voient pas ce qu'un humain voit. La fenêtre a donc été lancée, jouée par programme (les vrais boutons, cliqués
par `doClick()`), puis photographiée (`Robot.createScreenCapture`). Au passage, une notion utile : avec une mise à
l'échelle de 150 %, un écran 1080p n'offre que 672 **points** de haut utilisables. Swing compte en points, pas en
pixels.

### Une dépendance, et un `.jar` qui l'embarque

FlatLaf est la première dépendance du jeu lui-même (JUnit ne sert qu'aux tests, d'où son *scope* `test`). Maven
la télécharge et la met dans le classpath pour compiler et tester. Mais le `.jar` produit par `maven-jar-plugin`
ne contient **que nos classes** : `java -jar target/francle.jar` aurait planté avec `NoClassDefFoundError`.
`maven-shade-plugin` fabrique un `.jar` « tout compris » (*uber-jar*), qui embarque aussi les classes de FlatLaf
(6,9 Mo au lieu de quelques centaines de Ko).

> *La question à se poser :* après avoir ajouté une dépendance, « Le programme livré la trouvera-t-il ? » Les
> tests passent dans Maven, qui fournit le classpath ; l'utilisateur, lui, n'a que le `.jar`.

### Le code mort se supprime (encore)

La fenêtre remplace la boucle de popups : `Message` (tour, messages, historique en texte) n'avait plus d'appelant.
Ce qui servait encore (séparateur de milliers, liste triée) est passé dans `Textes`, avec ses tests. Le reste est
supprimé, pas commenté : Git le garde dans l'historique (`git show 8098abf:src/main/java/fr/francle/ui/Message.java`, 8098abf étant le commit de la 4.1).

### Les notions Java rencontrées

- **Les lambdas** (`e -> jouer()`) et les **références de méthode** (`this::montrer`, `recus::add`).
- **Une classe anonyme** (`new DefaultTableCellRenderer() { @Override … }`) : une sous-classe sans nom, définie
  là où on s'en sert, pour redéfinir une seule méthode.
- **Les blocs de texte** (`"""…"""`, Java 15) pour un texte de plusieurs lignes, comme les règles du jeu.
- **Un constructeur `private`** (`Textes`, `Representation`) : une classe qui n'a que des méthodes `static` ne doit
  pas être instanciée.

---

## Phase 4.3 : les menus

### Une `Action` : une commande, plusieurs déclencheurs

« Abandonner » existe à deux endroits : le bouton à côté de « Valider » et l'article du menu Jeu. Avec deux
écouteurs séparés, il faudrait penser à griser **les deux** en fin de partie, et l'oubli de l'un est un bug qui
attend son heure. Une `Action` réunit en **un seul objet** le nom, le raccourci, l'état actif ou non, et le code
à exécuter. Le bouton et l'article de menu sont construits à partir d'elle (`new JButton(abandonner)`,
`menu.add(abandonner)`) et **l'écoutent** : `abandonner.setEnabled(false)` grise les deux d'un coup.

> *La question à se poser :* « Cette commande peut-elle être déclenchée de plusieurs façons (bouton, menu,
> raccourci) ? » Si oui, une `Action` : l'état est stocké à un seul endroit. C'est encore DRY, appliqué à
> l'interface.

### Les menus Swing

| Classe | Rôle |
|---|---|
| `JMenuBar` | la barre, posée sur la fenêtre par `frame.setJMenuBar(...)` (hors du contenu : elle ne compte pas dans le layout) |
| `JMenu` | un menu déroulant (« Jeu ») |
| `JMenuItem` | un article ordinaire, souvent créé à partir d'une `Action` |
| `JRadioButtonMenuItem` + `ButtonGroup` | des choix **exclusifs** : le groupe décoche les autres quand on en coche un |
| `JCheckBoxMenuItem` | une case à cocher **indépendante** |

Le choix du composant **dit** la règle à l'utilisateur : des ronds pour « un seul mode à la fois », des coches
pour « avec ou sans silhouette ». Les anciens popups demandaient de taper 0, 1 ou 2, ce qui permettait de taper 7
(et il fallait le gérer). Avec des boutons radio, une saisie invalide n'est **plus possible**. C'est la meilleure
validation : celle qu'on n'a pas besoin d'écrire. C'est pourquoi `Parametres` et `ModeRegions.depuisCode` ont pu
disparaître.

### Raccourcis (accélérateurs) et mnémoniques

- Un **accélérateur** (`Ctrl+N`) déclenche la commande directement, menu fermé. Il est affiché à droite de
  l'article : l'utilisateur le découvre en ouvrant le menu.
- Un **mnémonique** (`Alt+J`) ouvre le menu au clavier ; la lettre est soulignée quand on appuie sur Alt.
- `Toolkit.getMenuShortcutKeyMaskEx()` donne la bonne touche selon le système : Ctrl sous Windows et Linux,
  Cmd sur Mac. Écrire `CTRL_DOWN_MASK` en dur aurait été faux sur Mac.
- `F1` pour l'aide et `Ctrl+Q` pour quitter sont des **conventions** : les respecter, c'est ce qui rend une
  application « évidente ».

### Un seul chemin pour quitter

« Quitter » ne fait pas `System.exit(0)` : il envoie à la fenêtre l'événement `WINDOW_CLOSING`, exactement comme un
clic sur la croix. Si un jour on veut demander « Voulez-vous vraiment quitter ? » ou sauvegarder des statistiques
(Phase 5), il n'y aura qu'un seul endroit à modifier.

### Le piège du `FlowLayout`

En fin de partie, « Nouvelle partie » remplace « Abandonner ». Le nouveau bouton est plus large, la ligne
déborde, et `FlowLayout` fait ce qu'il fait toujours : il **passe à la ligne**, comme un mot trop long. Mais la
hauteur du panneau a été fixée au `pack()` : la seconde ligne est coupée, et le bouton est invisible. Il n'y a
aucune erreur, juste un bouton qui manque. `BorderLayout` règle le problème : le champ de saisie au centre prend la
largeur qui **reste**, et les boutons à l'est gardent leur taille.

> *La question à se poser :* « Que devient cette disposition si un composant change de taille (texte plus long,
> police plus grande, bouton qui en remplace un autre) ? » `FlowLayout` convient à ce qui a la place de s'étaler,
> pas à une ligne qui doit rester une ligne.

### Vérifier sans déranger l'utilisateur

Pour tester les raccourcis, le harnais a d'abord envoyé de **vraies touches** (`Robot.keyPress`). Les touches sont
bien arrivées, mais elles vont à la fenêtre active de l'ordinateur, que l'utilisateur était en train d'utiliser :
`Ctrl+N` aurait pu ouvrir une fenêtre dans son navigateur. Une vérification ne doit pas avoir d'effets de bord
sur le reste du système. La seconde version ne touche plus à l'écran :

- les commandes sont déclenchées **par programme** (`article.doClick()`), et les raccourcis lus sur les articles
  (`getAccelerator()`) ;
- la fenêtre n'est jamais affichée : elle est **dessinée dans une image** en mémoire (`racine.paint(g)`). Il faut
  alors appeler `frame.validate()` à la main. Swing ne recalcule la disposition tout seul que pour une fenêtre
  visible, et sans cet appel le bouton « Nouvelle partie » semblait encore absent.

Au passage, un piège de l'EDT : `SwingUtilities.invokeAndWait` **depuis** l'EDT est interdit. L'EDT attendrait
une tâche qu'il est le seul à pouvoir exécuter. Swing préfère lever une `Error` plutôt que de bloquer pour
toujours.

### Les notions Java rencontrées

- **`AbstractAction`**, classe abstraite à compléter : on ne redéfinit que `actionPerformed`.
- **`Runnable`** comme paramètre (`action(nom, raccourci, this::commencer)`) : passer « du code à exécuter plus
  tard » à une méthode.
- **Une lambda qui capture une variable de boucle** (`for (ModeRegions mode : MODES)` puis `e -> reglages.setMode(mode)`) :
  autorisé, car `mode` est une nouvelle variable à chaque tour et n'est jamais modifiée (*effectivement finale*).

---

## Phase 4.4 : l'autocomplétion

### La règle d'un côté, le composant de l'autre

L'autocomplétion a deux moitiés, rangées à deux endroits :

- **quelles régions proposer** : une règle sur les données, donc `RegionFr.suggestions(saisie, mode)` dans
  `donnees`, à côté de `chercher` et de `simplifier`. Elle se teste comme n'importe quelle méthode ;
- **comment les proposer** (une liste sous le champ, les flèches, Entrée) : un comportement d'interface, donc la
  classe `Autocompletion` dans `ui`. Elle reçoit une **fonction** (`Function<String, List<String>>`) qui calcule
  les suggestions, et ne sait rien des régions. On pourrait la brancher demain sur un champ « capitale » sans
  la modifier.

Placer `suggestions` dans `RegionFr` a aussi une raison pratique : `simplifier` n'est visible que du package
`donnees`, et c'est voulu. On n'a pas ouvert `simplifier` pour l'interface : on a ajouté le service dont
l'interface avait besoin.

> *La question à se poser :* « Cette classe pourrait-elle servir ailleurs si on lui passait ses données au lieu
> qu'elle aille les chercher ? » Passer une fonction en paramètre, c'est la forme la plus légère de cette idée
> (*injection de dépendance*).

### Écouter un texte qui change : `DocumentListener`

Un `JTextField` ne stocke pas son texte lui-même : il l'affiche à partir d'un **`Document`**, son modèle, comme
la `JTable` affiche son `TableModel`. Pour réagir à chaque lettre, on écoute le document (`insertUpdate`,
`removeUpdate`) plutôt que le clavier. Ça attrape **toutes** les modifications : frappe, collage, Retour arrière,
et aussi `setText` appelé par le code. Écouter les touches en aurait manqué (un collage à la souris, par exemple).
En contrepartie, `setText(x)` déclenche deux événements (effacer, puis insérer), et le code doit le supporter.

### Les liaisons de touches : `InputMap` et `ActionMap`

Pour que ↓, ↑, Entrée et Échap pilotent la liste **pendant que le champ garde le clavier**, on les relie au champ :

```java
champ.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke("DOWN"), "DOWN");   // touche -> nom
champ.getActionMap().put("DOWN", action);                                                  // nom -> action
```

Deux tables plutôt qu'une, pour séparer « quelle touche » de « quoi faire » : plusieurs touches peuvent viser la
même action, et le thème peut changer les touches sans toucher aux actions. Une liaison `WHEN_FOCUSED` passe avant
toutes les autres. C'est ainsi qu'Entrée remplace le comportement normal du champ.

### Pourquoi pas un `JPopupMenu`

Le réflexe serait un menu surgissant. Mais un `JPopupMenu` est fait pour les **menus** : à l'ouverture, il prend en
charge les flèches, Entrée, Échap et les clics pour sa propre navigation, ce qui entre en conflit avec la frappe dans
le champ. La liste est donc une simple `JList` posée dans le **calque des popups** de la fenêtre :

- un `JLayeredPane` empile des calques, et `POPUP_LAYER` est dessiné par-dessus le contenu ;
- la liste est **non focusable** : un clic dessus ne vole pas le clavier au champ ;
- comme ce n'est pas une fenêtre à part, elle se dessine avec le reste. Sa vérification en mémoire marche donc
  comme pour la fenêtre.

### Tester un composant sans écran

`AutocompletionTest` tourne aussi sur la machine d'intégration continue, qui n'a pas d'écran. Ce qui est interdit
sans écran, ce sont les **fenêtres** (`JFrame` lève `HeadlessException`). Les composants légers (`JTextField`,
`JList`, et même `JRootPane`) se créent sans problème. Le test place le champ dans un `JRootPane` et déclenche les
touches **par leurs liaisons** (`InputMap` → `ActionMap`), exactement le chemin d'une vraie touche après sa
réception. Il ne dépend donc ni du focus ni du système.

### Le test qui avait tort, encore

Le test attendait `[Nord-Pas-de-Calais, Normandie]` pour « nor » en mode « toutes ». Le code répondait aussi
Basse-Normandie et Haute-Normandie, car leur mot « Normandie » commence par « nor ». C'est exactement la règle
voulue, et la plus utile au joueur. On a donc corrigé l'attendu, en sachant pourquoi : c'est l'**inverse** de
recopier la sortie du code sans réfléchir.

### Les notions Java rencontrées

- **`Function<T, R>`** : une fonction passée en paramètre (`this::suggestions`), appelée par `source.apply(texte)`.
- **Les adaptateurs** (`MouseAdapter`, `FocusAdapter`, `ComponentAdapter`) : des écouteurs aux méthodes vides, dont on
  ne redéfinit que celles qui servent.
- **`Comparator.comparing(RegionFr::getNom, collator)`** : trier des objets selon une de leurs propriétés, avec un
  ordre de comparaison choisi (ici l'ordre alphabétique français).
- **Les streams** (`stream().map(RegionFr::getNom).toList()`, `anyMatch`) : transformer ou interroger une liste en
  une ligne.

---

## Phase 4.4.1 : un retour d'utilisateur

### « Égal » a plusieurs sens

La liste se fermait quand l'unique suggestion était « déjà écrite ». Le code disait
`suggestion.equalsIgnoreCase(texte.strip())` : égal *sans tenir compte des majuscules ni des espaces autour*. Avec
« bretagne », la liste disparaissait donc alors que le joueur n'avait pas écrit le nom correctement. Il y a en réalité
trois égalités différentes dans ce jeu :

| Égalité | Méthode | Sert à |
|---|---|---|
| même région | `simplifier(a).equals(simplifier(b))` (via `chercher`) | accepter « ile de france » comme proposition |
| même texte, à la casse près | `equalsIgnoreCase` | ne correspond ici à aucun besoin réel |
| même texte, caractère par caractère | `equals` | savoir si le nom est **écrit** correctement |

La bonne question n'était pas « le joueur a-t-il désigné cette région ? » (`chercher` y répond déjà), mais « le
champ contient-il déjà l'orthographe exacte ? ». C'est `equals`.

> *La question à se poser :* devant une comparaison, « égal **au sens de quoi** ? ». `equalsIgnoreCase`, `strip`,
> les arrondis des `double`, la simplification des saisies : chacun définit une égalité différente, à choisir
> d'après ce qu'on veut savoir.

### Reproduire avec un test avant de corriger

Avant de toucher au code, le test a été écrit **à partir du retour** (« bretagne », « BRETAGNE », « Bretagne »
avec une espace, plus deux cas d'accents et de tirets), puis lancé : 3 échecs, exactement les cas signalés. Les
cas d'accents passaient déjà, car `equalsIgnoreCase` ne confond pas « ile » et « Île ». Ensuite seulement, le
correctif d'une ligne, et les 5 cas au vert. C'est la méthode de la Phase 1 (reproduire, corriger, revérifier avec
le même test), appliquée à un retour d'utilisateur plutôt qu'à un bug trouvé en lisant le code.

Détail JUnit : `@CsvSource` retire les espaces autour des valeurs, sauf entre guillemets. Comme son guillemet par
défaut est l'apostrophe (présente dans « d'Azur »), on a choisi `quoteCharacter = '"'` pour pouvoir écrire `"Bretagne "`.

---

## Bilan de la Phase 4

- **Ce qui a vraiment changé, c'est le sens du programme.** Il ne pose plus de questions dans l'ordre : il attend et
  réagit (`ActionListener`, `Action`, `DocumentListener`), sur un seul fil, l'EDT.
- **La Phase 3 a payé.** Les règles (`Partie`) n'ont reçu que des ajouts. Toute l'interface a pu être réécrite
  sans toucher à une seule règle du jeu, et les tests de `jeu` et `donnees` écrits en Phase 3 sont restés au vert du
  début à la fin, sans modification.
- **Garder la logique hors des fenêtres.** Tout ce qui demande une réflexion (textes, tableau, images,
  suggestions, flèche) vit dans des classes testables sans écran ; les fenêtres ne font qu'assembler et brancher.
- **Regarder le résultat.** Plusieurs défauts n'étaient visibles que sur une image : fenêtre trop haute, flèches
  minuscules, bouton disparu, sélection grise. Les tests vérifient ce qu'on a prévu ; regarder montre ce qu'on
  n'avait pas prévu.

---

## Phase 5.1 : la région du jour

### Le même résultat partout, sans se parler

Comme dans Wordle, tout le monde doit avoir la même région le même jour, sans serveur : chaque machine fait le
calcul de son côté. Il faut donc qu'il ne dépende **que** de choses identiques partout : la date, et les noms des
régions. Trois pièges, chacun évité exprès :

1. **L'ordre de la liste.** `Collections.shuffle(liste, new Random(graine))` donne le même mélange pour la même
   graine *et la même liste de départ*. Mélanger `RegionFr.values()`, c'est faire dépendre la réponse de l'ordre des
   lignes de l'enum : réordonner une ligne changerait la région du jour chez tout le monde. On trie donc d'abord par
   nom simplifié.
2. **L'algorithme du hasard.** `Random` et `Collections.shuffle` sont décrits précisément par la documentation de Java :
   même graine, même suite, sur toutes les machines et toutes les versions. Ce n'est pas vrai de tous les générateurs
   (par exemple `Math.random()` ou `ThreadLocalRandom`, sans graine choisie).
3. **L'heure et le fuseau.** `LocalDate.now()` dépend du fuseau de la machine : à minuit à Paris, il est encore
   23 h à Londres. Chacun a donc la région de *son* jour, comme dans Wordle. C'est un choix, pas un oubli.

### Le hasard qui ne se répète pas : mélanger par cycles

Tirer une région par jour (`liste.get(random.nextInt(18))`) donne parfois la même deux jours de suite, et laisse
certaines régions absentes des semaines entières. On mélange plutôt les 18 régions **une fois par cycle de 18
jours** et on les distribue dans l'ordre : chacune revient exactement une fois par cycle. C'est le principe du jeu de
cartes qu'on bat puis qu'on distribue, plutôt que de tirer une carte au hasard et de la remettre.

Reste la jointure entre deux cycles : le dernier jour d'un cycle et le premier du suivant peuvent tomber sur la même
région (une chance sur 18). On échange alors les deux premières régions du nouveau cycle. Le test « jamais deux jours
de suite » a été vérifié en **retirant** cet échange : il échoue (Bourgogne-Franche-Comté deux jours de suite,
1 710 jours avant le lancement). Un test qui ne casse jamais ne prouve rien.

### `floorDiv` et `floorMod` : les nombres négatifs

Avant le premier jour, le numéro du jour est négatif. Or en Java, `-1 % 18` vaut **-1** (le reste garde le signe),
ce qui donnerait un index invalide. `Math.floorMod(-1, 18)` vaut **17**, le dernier jour du cycle précédent, ce qu'on
veut. De même, `-1 / 18` vaut 0 alors que `Math.floorDiv(-1, 18)` vaut -1. Dès qu'un calcul « tourne en rond »
(jours, heures, angles, positions dans un cercle), se demander s'il peut recevoir un nombre négatif.

### Le temps comme paramètre

`LocalDate.now()` au milieu du code rend celui-ci intestable : on ne peut pas vérifier « le lendemain » sans attendre
un jour. Deux réponses, à deux niveaux :

- la **règle** reçoit la date en paramètre (`RegionDuJour.pour(date)`) : le test choisit n'importe quel jour, passé
  ou futur ;
- la **fenêtre** reçoit une horloge (`Clock`), avec `Clock.systemDefaultZone()` par défaut. La vérification lui a
  donné une horloge réglée au 1er janvier 2030, puis l'a avancée d'un jour pour voir la nouvelle partie commencer.

C'est la même idée que la fonction de suggestions passée à `Autocompletion` en 4.4 : ce dont un code dépend, on le
lui **donne** au lieu qu'il aille le chercher (*injection de dépendance*).

### Afficher à partir de l'état

Revenir à la partie du jour après une partie libre doit la montrer **telle qu'on l'a laissée** : sinon, la
recommencer offrirait des essais supplémentaires. Plutôt que de mémoriser ce qui était affiché, `montrerPartie(p)`
reconstruit tout l'affichage à partir de la seule `Partie` (essais, indices, message, image, boutons). Une partie
neuve, en cours ou terminée passent par le même chemin. C'est plus robuste qu'une suite de mises à jour : il n'y a
rien à oublier de remettre à zéro.

### Valeurs de référence (tests « golden »)

Il n'existe pas de « bonne » région du jour en dehors du calcul lui-même. Le test ne peut donc pas en vérifier la
justesse, mais il peut vérifier qu'elle **ne change pas** : quelques dates et leurs régions sont figées dans le test.
S'il casse un jour, c'est que la région du jour a changé pour tout le monde. Ces dates sont **passées** : figer des
dates à venir aurait révélé les réponses des prochaines parties à qui lit le code.

### Mesurer avant d'optimiser

Les tests de la région du jour prenaient 4,4 secondes. La cause : le tri compare les régions par `getCle()`, qui
refait la simplification du nom (normalisation Unicode, expressions régulières) à **chaque comparaison**, et ce tri
était refait à chaque jour testé. La liste triée ne change jamais : elle est maintenant calculée une seule fois
(`static final`, rendue non modifiable par `List.copyOf`). On passe à 0,6 seconde, sans rien changer au résultat (les
valeurs de référence l'ont vérifié).

### Les notions Java rencontrées

- **`java.time`** : `LocalDate`, `ChronoUnit.DAYS.between`, `Clock` (et une sous-classe de `Clock` dans le harnais).
- **`Collections.shuffle(liste, random)`** et **`Collections.swap`**.
- **`List.copyOf`** : une copie non modifiable (toute tentative de modification lève une exception).
- **Plusieurs constructeurs** qui s'enchaînent : `Fenetre()` appelle `this(Clock.systemDefaultZone())`.
- **Un nombre en hexadécimal** (`0x4672616E636C65L`) : ici les codes ASCII de « Francle », écrits deux chiffres par lettre.

---

## Phase 5.2 : les statistiques

### Enregistrer le minimum, recalculer le reste

On aurait pu enregistrer des compteurs (« 12 parties, 9 victoires, série de 4 ») et les mettre à jour à chaque
partie. Le moindre bug, ou un fichier modifié à la main, les aurait désynchronisés pour toujours. On enregistre
plutôt **les faits** (chaque partie du jour : date, région, propositions, état), et les statistiques sont
**recalculées** à partir d'eux à chaque affichage. C'est le même principe que la Phase 2 (une information à un seul
endroit), appliqué aux données enregistrées.

Pour la même raison, une partie n'est pas enregistrée avec ses distances, pourcentages et indices : seulement ses
propositions. Pour la reprendre, `Historique` les **rejoue** dans une nouvelle `Partie`. Ce sont donc les règles du
jeu qui recalculent tout le reste, et rien ne peut contredire les règles.

> *La question à se poser :* avant d'enregistrer une valeur, « Peut-elle se recalculer à partir d'autre chose ? »
> Si oui, on enregistre la source, pas le résultat.

### JSON et Jackson : la sérialisation

*Sérialiser*, c'est transformer des objets en texte (ou en octets) pour les enregistrer ou les envoyer ;
*désérialiser*, c'est l'inverse. Jackson fait les deux à partir des records eux-mêmes : le nom de chaque composant
devient une clé JSON, une `LocalDate` devient `"2030-03-09"` (format ISO), un enum devient son nom (`"BRETAGNE"`),
une `List` un tableau. Aucune ligne de code d'écriture du JSON à écrire.

Ce que ça implique :

- **les noms deviennent un format.** Renommer la constante `BRETAGNE` de l'enum, ou le composant `propositions` du
  record, rendrait illisibles les fichiers déjà enregistrés. D'où le champ `version`, qui permettra un jour de
  reconnaître et convertir un ancien format ;
- **un fichier peut venir d'ailleurs.** On a désactivé `FAIL_ON_UNKNOWN_PROPERTIES` : un champ ajouté par une
  version plus récente est ignoré au lieu de tout rendre illisible.

Jackson existe en deux lignées : 2.x (`com.fasterxml.jackson`) et 3.x (`tools.jackson`, la version actuelle). La
3 lit et écrit déjà les dates `java.time` sans module à ajouter, et ses exceptions (`JacksonException`) sont non
vérifiées. Curiosité : elle dépend de `jackson-annotations` 2.22, resté dans l'ancien groupe `com.fasterxml`. C'est
pourquoi le filtre du plugin *shade* couvre les deux groupes.

### Un fichier n'est jamais fiable

Lire un fichier, c'est accepter qu'il soit absent, abîmé, modifié à la main ou plus récent que le programme. Chaque
cas a sa réponse :

| Cas | Réponse |
|---|---|
| fichier absent | premier lancement : historique vide, sans erreur |
| JSON illisible, région inconnue, fichier « null » | le fichier est **mis de côté** (`historique.json.illisible-…`), pas effacé : le joueur peut le récupérer ; le jeu repart de zéro et le prévient |
| champ inconnu | ignoré |
| échec d'écriture (disque plein, droits) | le joueur est prévenu une fois et peut continuer à jouer |

Et pour l'écriture : on écrit d'abord un **fichier temporaire**, puis on le renomme. Un renommage est quasi
instantané, et même « atomique » quand le système le permet. Si le jeu est coupé pendant l'écriture, l'ancien
historique reste intact au lieu d'être remplacé par un fichier à moitié écrit.

### Les exceptions vérifiées : forcer à traiter l'erreur

`Sauvegarde.charger()` déclare `throws IOException`. C'est une exception *vérifiée* : le compilateur refuse qu'on
l'appelle sans la traiter (`try / catch`) ou la transmettre (`throws`). C'est voulu, car une erreur de fichier n'est
pas un bug du programme, mais un aléa normal qu'il faut prévoir. `SauvegardeIllisible` hérite d'`IOException` et
transporte une information utile, le chemin où le fichier a été mis de côté. À l'inverse, jouer dans une partie
terminée est une erreur de programmation : `Partie` lève une `IllegalStateException`, non vérifiée.

### Les tests ne touchent jamais aux vraies données

Les tests et la vérification ont enregistré des dizaines d'historiques. Aucun n'est allé dans le vrai
`~/.francle` : la `Sauvegarde` reçoit son fichier en paramètre (encore l'injection de dépendance), et les tests
utilisent `@TempDir`, un dossier que JUnit crée avant chaque test et efface après. Un test qui écrirait dans le
dossier du joueur effacerait ses statistiques à chaque `mvnw test`.

Et un test a trouvé un vrai bug : trois fichiers abîmés mis de côté **dans la même seconde** recevaient le même nom
horodaté, et le deuxième déplacement échouait. Le fichier abîmé serait resté en place, et le jeu aurait buté dessus
à chaque lancement. Désormais, un numéro est ajouté si le nom est pris (`-2`, `-3`…).

### Dessiner soi-même : `paintComponent`

Les barres de la répartition ne sont pas des composants : c'est un `JComponent` qui redéfinit `paintComponent`, et
y dessine avec un `Graphics2D` (`fillRoundRect`, `drawString`, `FontMetrics` pour mesurer le texte). Les règles du
dessin Swing :

- c'est **Swing** qui appelle `paintComponent`, quand il le faut (affichage, redimensionnement, fenêtre découverte) :
  on y dessine seulement, à partir des données, sans rien modifier ;
- on travaille sur une **copie** du pinceau (`g.create()`, puis `dispose()`), pour que l'anticrénelage ou la couleur
  choisis ne débordent pas sur le dessin des autres composants ;
- les tailles se calculent à partir de `getWidth()`, `getHeight()` et des marges de la bordure (`getInsets()`).

### Les notions Java rencontrées

- **`java.nio.file`** : `Path`, `Files.readString` / `writeString` / `move` / `createDirectories` / `list`,
  `StandardCopyOption`.
- **try-with-resources** (`try (var fichiers = Files.list(dossier)) { … }`) : `Files.list` ouvre le dossier, et sous
  Windows un dossier resté ouvert ne peut plus être effacé ; le `try` le referme quoi qu'il arrive.
- **Le constructeur compact d'un record** (`public Resultat { propositions = List.copyOf(propositions); }`) : il
  s'exécute avant que les champs soient remplis, pour valider ou copier les valeurs.
- **Une exception personnalisée** (`SauvegardeIllisible extends IOException`) qui garde sa cause (`super(message, cause)`).
- **Les blocs de texte** dans les tests, pour écrire un JSON lisible.

---

## Bilan de la Phase 5

- **Ce qui était nouveau** : le temps (une réponse qui dépend de la date), et la persistance (des données qui
  survivent au programme). Les deux posent la même question : de quoi dépend ce résultat, et que se passe-t-il
  si cette chose change ou disparaît ?
- **Les paramètres plutôt que l'environnement** : la date (`Clock`) et l'emplacement du fichier (`Sauvegarde`) sont
  donnés au code au lieu qu'il aille les chercher. C'est ce qui a permis de tout vérifier en 2030, dans un dossier
  temporaire, sans attendre le lendemain et sans toucher aux vraies statistiques.
- **L'architecture des phases 3 et 4 a encore payé** : `Partie` n'a pas changé d'une ligne. Reprendre une partie,
  c'est rejouer ses propositions à travers les règles existantes.

---

## Phase 6.1 : les anciennes régions

### Rendre l'erreur impossible plutôt que d'y penser

**Pourquoi.** Les anciennes régions passaient par un constructeur « court » qui mettait 0 et "" partout. Le jeu
compilait, les tests passaient (ils ne vérifiaient que les nouvelles régions), et le joueur voyait « Superficie :
0 km² ». Le défaut n'était pas une donnée oubliée, mais un code qui **permettait** de l'oublier.

**Comment le faire.** On a remplacé ce constructeur par un autre qui exige les quatre indices et l'image : une ligne
incomplète dans l'enum ne compile plus. Un test parcourt ensuite **toutes** les régions (`RegionFr.values()`) au lieu
d'une partie d'entre elles. Repérer ce genre de piège : chercher les valeurs « bouche-trou » (`0`, `""`, `null`) passées
par un constructeur ou une méthode « simplifiée ».

> *La question à se poser :* « Qu'est-ce qui empêche quelqu'un de refaire cette erreur ? » Le mieux est le
> compilateur, puis un test, et en dernier un commentaire ou sa mémoire.

### Croiser deux sources indépendantes

Une superficie recopiée d'un site ne se vérifie pas à l'œil. On a croisé deux sources : la somme des anciennes
régions doit donner la nouvelle région qui les a réunies (Alsace + Champagne-Ardenne + Lorraine = Grand Est, au km²
près), et l'aire calculée sur les contours officiels doit concorder. La première vérification est devenue un **test**
(`superficiesCoherentes`) : une faute de frappe future dans l'enum sera attrapée.

### Une seule règle quand deux disent la même chose

`ModeRegions` avait deux règles : `peutTirer` (la région à deviner) et `reconnait` (les propositions acceptées). Elles
différaient seulement à cause du mode « toutes ». Une fois ce mode supprimé, elles donnaient exactement le même
résultat, et on les a fusionnées en `contient`. Garder deux méthodes identiques, c'est risquer qu'un jour l'une
change sans l'autre. La règle du jeu devient aussi plus simple à dire : « on ne peut proposer que ce qu'on pourrait
avoir à deviner ».

### Générer ses ressources par un script

**Pourquoi.** Il fallait 35 images de plus, dans le même style que les autres. Les dessiner ou les chercher une à une,
c'était 35 occasions d'incohérence. Et chaque retouche (couleur, marge, épaisseur du trait) aurait coûté 35 fois.

**Comment le faire.** `outils/generer_images.py` lit les contours officiels (GeoJSON : du JSON qui décrit des
polygones en longitude/latitude) et les dessine avec matplotlib. Une retouche, c'est **une ligne** à changer, puis on
relance le script. Le script est dans le dépôt, mais les 6 Mo de contours n'y sont pas : son en-tête dit d'où les
télécharger. Ce qui compte, c'est que le résultat soit **reproductible**.

Deux détails techniques utiles :

- **la projection** : un degré de longitude est plus court qu'un degré de latitude, d'un facteur `cos(latitude)`.
  Sans correction, la France paraît écrasée. C'est aussi pourquoi la Guyane (près de l'équateur) se projette avec sa
  propre latitude ;
- **la transparence et le flou** : flouter une image transparente mélange le noir des pixels invisibles aux bords
  (liseré sombre). On floute donc en couleurs « prémultipliées » (`RGBa` dans Pillow), puis on réduit à 256 couleurs
  (palette) : quatre à cinq fois plus léger.

> *La question à se poser :* « Vais-je refaire cette tâche, ou la retoucher ? » Si oui, l'automatiser coûte moins
> cher dès la deuxième fois, et le script documente la façon de faire.

---

## Phase 6.2 : les réglages enregistrés et le thème sombre

### Les génériques : écrire le mécanisme une seule fois

**Pourquoi.** Il fallait enregistrer les réglages comme l'historique : JSON, écriture sûre, fichier abîmé mis de côté.
Copier `Sauvegarde` en `SauvegardeReglages` aurait dupliqué une trentaine de lignes délicates, et un correctif futur
n'aurait été appliqué qu'à une des deux copies.

**Comment le faire.** `Sauvegarde<T>` : le `T` est un **paramètre de type**, remplacé par `Historique` ou `Reglages`
à l'utilisation (`Sauvegarde<Reglages>`). Le compilateur vérifie qu'on n'enregistre pas des réglages dans la
sauvegarde de l'historique. Deux particularités :

- Java **efface** les types génériques à la compilation (*type erasure*) : à l'exécution, `Sauvegarde<Reglages>` ne
  sait plus que son `T` est `Reglages`. Jackson doit pourtant savoir quoi fabriquer : on lui passe la classe
  elle-même, `Reglages.class` ;
- la valeur par défaut est un `Supplier<T>` (`Reglages::new`), pas un objet tout fait : `Reglages` est modifiable,
  et un même objet partagé entre deux appels changerait « tout seul ».

Une méthode peut aussi être générique : `private <T> T charger(Sauvegarde<T> sauvegarde, …)` dans `Fenetre` charge
l'historique comme les réglages.

> *La question à se poser :* « Ces deux codes ne diffèrent-ils que par le **type** de ce qu'ils manipulent ? » Si oui,
> un générique les réunit.

### Compatible avec le passé et l'avenir

Un fichier de réglages peut venir d'une version plus ancienne (sans `themeSombre`) ou plus récente (avec un réglage
inconnu). Avec Jackson et une classe à accesseurs (`isThemeSombre` / `setThemeSombre`), un champ **absent** garde la
valeur par défaut écrite dans la classe, et un champ **inconnu** est ignoré. Un mode qui n'existe plus (`"TOUTES"`)
rend le fichier illisible : il est mis de côté, et les réglages repartent des valeurs par défaut. C'est testé.

### Le *Look and Feel* et le thème à chaud

Un *Look and Feel* Swing est une grande table (`UIManager`) de couleurs, polices et bordures. Chaque composant y
puise **quand il est créé**. Changer de thème se fait donc en deux temps : installer la nouvelle table
(`FlatDarkLaf.setup()`), puis demander à tous les composants existants de s'y réabonner (`FlatLaf.updateUI()`).
Deux conséquences :

- une couleur **écrite dans le code** ne suit pas le thème. Il fallait donc des images sur fond transparent, et
  vérifier les rares couleurs en dur (les barres grises des statistiques, lisibles dans les deux thèmes) ;
- un composant qui n'est dans **aucune fenêtre** au moment du changement (la liste des suggestions, ajoutée à la
  fenêtre seulement quand elle s'ouvre) est oublié : on le met à jour nous-mêmes en l'ajoutant
  (`SwingUtilities.updateComponentTreeUI`).

---

## Phase 6.3 : les unités anglo-saxonnes et la silhouette tournée

### Stocker dans une unité, convertir à l'affichage

Le jeu calcule tout en kilomètres : distances, pourcentages, historique. L'option « miles » ne change **aucune**
donnée. Seul `Textes` divise par 1,609344 au moment d'écrire le texte. C'est pourquoi on peut basculer en pleine
partie : le tableau relit les kilomètres de chaque `Essai` et les réécrit dans la nouvelle unité. Si on avait
converti les données elles-mêmes, il aurait fallu tout reconvertir dans l'autre sens, avec des arrondis qui
s'accumulent.

> *Où ce réflexe s'applique ailleurs :* les dates (enregistrées en UTC, affichées dans le fuseau du joueur), l'argent
> (en centimes, affiché en euros), les textes traduits.

### Le hasard reproductible, encore

La silhouette du jour doit être tournée du **même angle** pour tout le monde, et du même après une relance. On
retrouve la solution de la Phase 5.1 : `new Random(graine).nextInt(360)`, avec une graine tirée de la date.
Un « sel » différent de celui des régions évite que l'angle et le mélange viennent de la même suite de nombres.
En partie libre, un `Random` ordinaire suffit.

### Tourner une image : les transformations de `Graphics2D`

On ne déplace pas les pixels un par un : on règle la **transformation** du pinceau, puis on dessine l'image
normalement. `translate` (centrer), `rotate` (tourner), `translate` (ramener au centre de la nouvelle toile) : Java2D
applique ces opérations **de la dernière écrite à la première** à chaque point de l'image. La toile doit être assez
grande pour le rectangle tourné, `|L cos a| + |H sin a|` sur `|L sin a| + |H cos a|`. Ensuite, on **rogne** les marges
transparentes, sinon la silhouette paraîtrait plus petite qu'à l'endroit une fois ajustée au cadre.

### Les notions Java rencontrées

- **Les génériques** : classe générique `Sauvegarde<T>`, méthode générique `<T> T charger(…)`, `Class<T>` pour
  contourner l'effacement des types, `Supplier<T>` et la référence de constructeur `Reglages::new`.
- **`Graphics2D`** : `translate`, `rotate`, `RenderingHints` (interpolation bilinéaire, anticrénelage).
- **`BufferedImage`** : `getRGB` (couleur ARGB, l'opacité dans l'octet de poids fort : `>>> 24`), `getSubimage`.
- **L'opérateur `>>>`** : décalage à droite sans signe, pour lire l'octet de poids fort d'un `int`.
- **`JCheckBoxMenuItem.setEnabled`** : griser une option qui n'a pas de sens dans l'état actuel.

---

## Bilan de la Phase 6

- **Une phase en une seule PR**, mais en trois commits (6.1, 6.2, 6.3) : l'historique reste lisible, et la relecture
  peut se faire commit par commit.
- **Les décisions avant le code** : les données, le style des images et le sort du mode « toutes » ont été tranchés
  avant d'écrire une ligne. Le codage n'a plus posé que des questions techniques.
- **Supprimer est aussi une amélioration** : le mode « toutes » mélangeait deux époques (Alsace à 0 km du Grand Est),
  compliquait les règles et justifiait une exception pour la silhouette. Sans lui, trois règles sont devenues plus
  simples.
- **L'architecture a encore payé** : les options n'ont touché que l'interface (`ui`), sauf l'angle du jour, qui est
  une règle de la partie du jour et va donc dans `jeu`, où la future version web le retrouvera.

---

## Phase 8 : reprendre les nouveautés de la version web

### Comparer deux versions d'un même jeu

- **Pourquoi** : la version web (TypeScript) a été écrite d'après le Java, puis a continué d'évoluer. Sans
  comparaison, les deux jeux divergent en silence : un joueur du web perd en 6 essais, celui du bureau en 5.
- **Comment le faire** : on compare **les règles et les données**, pas le code (les deux langages n'ont rien en
  commun). Lire le plan et l'historique Git du web (`git log --stat`), y chercher le mot « Java » (chaque écart voulu
  y est noté), puis comparer les données **par un programme** : le fichier des régions du web a été converti en JSON
  (`node`), puis un script Python l'a comparé à `RegionFr.java` et a régénéré l'enum, avec des `assert` qui
  s'arrêtent au premier nom qui ne correspond pas. Recopier 35 régions × 5 indices × 2 langues à la main, c'est
  l'assurance d'une faute de frappe.
- **Comment le penser** : une **source de vérité** par information. Ici, le web est devenu la source des indices et
  des traductions ; le Java les reprend. Se demander à chaque fois : « si je corrige ceci d'un côté, comment
  l'autre côté le saura-t-il ? »

### Les interfaces scellées : une liste fermée de cas

- **Pourquoi** : `proposer` renvoyait un `Optional<Essai>` : vide voulait dire « saisie inconnue ». Avec les doublons,
  il y a **trois** réponses possibles, et un `Optional` n'en distingue que deux. Ajouter un booléen ou une méthode
  `dejaProposee()` à appeler avant obligerait l'appelant à se souvenir de l'ordre des appels.
- **Comment le faire** : `public sealed interface Reponse` avec trois `record` imbriqués (`Jouee(Essai essai)`,
  `Inconnue()`, `DejaProposee(RegionFr region)`). La fenêtre fait un `switch` sur la réponse :
  `case Reponse.DejaProposee(RegionFr region) -> …` teste le type **et** sort le champ du record (*record pattern*,
  Java 21). Dans les tests, `assertInstanceOf(Reponse.Jouee.class, …)` vérifie le type et renvoie l'objet converti.
- **Comment le penser** : `sealed` dit au compilateur « il n'y aura jamais d'autres cas ». En échange, il vérifie que
  chaque `switch` les traite tous, sans `default`. Le jour où un quatrième cas apparaît, la compilation échoue à chaque
  endroit à compléter : l'erreur est trouvée avant de lancer le jeu. Même idée pour le `switch` sur `Langue` dans
  `Texte.dans` et sur `Partie.Etat` dans `Textes.fin`.

> *Où ce réflexe s'applique ailleurs :* le résultat d'une opération qui peut réussir ou échouer de plusieurs façons
> (un paiement accepté, refusé, en attente), les messages d'un protocole, les nœuds d'un arbre.

### Un indice de plus : la valeur d'une constante bien placée

- **Pourquoi** : passer de 5 à 6 essais aurait pu toucher partout : tableau, statistiques, messages, fenêtre.
- **Comment le faire** : il a suffi de `ESSAIS_MAX = 6` et d'une constante `MONUMENT` dans l'enum `Indice` : le tableau
  (`getRowCount`), la zone des indices (`Indice.values().length` lignes), la répartition des statistiques
  (`nCopies(ESSAIS_MAX, 0)`) ont suivi seuls. Ce qui n'a pas suivi : les tests qui écrivaient « 5 » en dur, et les
  phrases (« 5 essais » dans l'aide). Les tests en échec ont donné la liste exacte des endroits à revoir.
- **Comment le penser** : un nombre écrit une seule fois, sous un nom, se change une seule fois. Les tests, eux,
  doivent souvent garder des valeurs en dur (« Encore 5 essais ») : c'est leur rôle de vérifier le résultat attendu,
  pas de recopier le calcul.

### Quand les règles changent, les fichiers enregistrés restent

- **Pourquoi** : l'historique ne garde que les régions proposées, et rejoue la partie pour la reconstruire. Une partie
  perdue en 5 essais la veille de la mise à jour, rejouée avec 6 essais, serait **en cours** : le joueur aurait un
  essai de plus sur une partie finie. Même chose pour une ancienne partie avec un doublon, qui ne compte plus.
- **Comment le faire** : `Historique.rejouer` reçoit « la partie était terminée » ; si, après l'avoir rejouée, elle est
  encore en cours, on la termine (`abandonner`). Le résultat enregistré, lui, garde son état d'origine pour les
  statistiques. Un test construit exprès un vieil historique avec un doublon.
- **Comment le penser** : un fichier enregistré est écrit par **une ancienne version** du programme. Avant de changer
  une règle, se demander : « que devient ce qui a été enregistré avec l'ancienne ? »

### Traduire une application : `ResourceBundle`

- **Pourquoi** : toutes les phrases étaient écrites en français dans `Textes` et `Fenetre`. Traduire en ajoutant des
  `if (anglais)` partout rendrait chaque méthode deux fois plus longue, et l'oubli d'une phrase invisible.
- **Comment le faire** : un fichier `.properties` par langue, avec les **mêmes clés** (`textes_fr.properties`,
  `textes_en.properties`), lu par `ResourceBundle.getBundle("textes.textes", locale)`. Chaque phrase passe par
  `String.format` : `%s` pour un texte, `%d` pour un nombre, et donc `%%` pour écrire le signe %. Les longs textes
  (l'aide) sont dans des fichiers `.txt` à part. Deux tests protègent le tout : les deux fichiers ont les mêmes clés,
  et chaque phrase a les mêmes `%s` / `%d` dans les deux langues.
- **Les pièges rencontrés** :
  - **le repli silencieux** : sans `Control.getNoFallbackControl`, un fichier manquant serait remplacé en silence par
    celui de la langue du système. On préfère une erreur ;
  - **le pluriel** n'est pas « ajouter un s » : deux phrases (`apresEssai.un`, `apresEssai.plusieurs`) plutôt qu'un
    `s` collé par le code ;
  - **les nombres** : « 27 208 » en français, « 27,208 » en anglais (`DecimalFormatSymbols` de la `Locale`) ; « 76 % »
    contre « 76% » ;
  - **l'ordre alphabétique** dépend de la langue : `Collator.getInstance(locale)` ;
  - les `.properties` sont lus en **UTF-8** depuis Java 9 (avant, il fallait écrire `\u00e9` pour « é »).
- **Comment le penser** : séparer **ce qui est dit** (les phrases, l'affaire d'un traducteur) de **comment c'est
  calculé** (les nombres, les pluriels, l'affaire du programmeur). Ajouter une troisième langue, c'est ajouter des
  fichiers, une constante à `Langue`… et le compilateur montre le `switch` de `Texte.dans` à compléter.

### Mettre à jour une interface déjà construite

- **Pourquoi** : la langue change en pleine partie. Or Swing ne relit pas les textes tout seul : un bouton garde le
  texte qu'on lui a donné.
- **Comment le faire** : chaque `Action` est créée avec la **clé** de son nom (`nomsDesActions`), et
  `appliquerLangue()` lui redonne son nom par `putValue(Action.NAME, …)` : le bouton **et** l'article de menu qui la
  partagent changent ensemble. La barre de menus est simplement **reconstruite** (plus simple que de renommer chaque
  article). Piège : la `JTable` **copie** les titres des colonnes à sa création ; il faut les lui redonner
  (`setHeaderValue`) puis redessiner l'en-tête.
- **Comment le penser** : pour chaque composant, se demander « qui garde une copie de ce texte ? ». Ce qui se calcule
  à partir de l'état (le message sous la saisie, les indices) se recalcule ; ce qui a été copié doit être remplacé.

### Un réglage « pas encore choisi »

- **Pourquoi** : comme sur le web, l'unité suit la langue (miles en anglais) **tant que le joueur ne l'a pas
  choisie**. Un `boolean` ne sait dire que oui ou non : il n'a pas de troisième valeur « pas choisi ».
- **Comment le faire** : `Boolean unitesAnglaises` (l'objet, qui peut valoir `null`) et `Langue langue` (null =
  celle du système). Les méthodes `unitesAnglaises()` et `langue()`, sans `get` ni `is`, donnent la valeur à
  utiliser ; Jackson ne les voit pas et n'enregistre que le choix du joueur. Un ancien fichier de réglages qui
  contenait `"unitesAnglaises" : false` se lit toujours : ce `false` devient simplement un choix.
- **Comment le penser** : `null` a un sens précis ici (« pas de choix »), écrit en commentaire. Ailleurs, un `null`
  sans explication est un piège ; quand il veut dire quelque chose, le dire.

### Les notions Java rencontrées

- **Interfaces scellées** (`sealed`), **records imbriqués**, **`switch` sur les motifs de records** (Java 21).
- **`switch` expression** exhaustive sur un `enum` (`Texte.dans`, `Textes.indice`, `Textes.fin`, avec `yield`).
- **Internationalisation** : `ResourceBundle`, `Locale`, `DecimalFormatSymbols`, `Collator`, `String.format(locale, …)`.
- **Ressources du `.jar`** : `getResourceAsStream`, lu en entier avec `readAllBytes`.
- **`Boolean`** (objet) contre **`boolean`** (primitif) : la valeur `null` en plus.
- **`KeyEvent.getExtendedKeyCodeForChar`** : la touche d'une lettre, pour un raccourci Alt qui dépend de la langue.
- **`assertInstanceOf`** (JUnit) : vérifier un type et récupérer l'objet converti.

## Bilan de la Phase 8

- **Le Java redevient la version complète** : mêmes règles, mêmes indices, mêmes langues que le web ; ce qui reste
  propre au web (partage, compte à rebours) est noté dans la feuille de route.
- **Un commit par nouveauté** dans une seule PR : indices, doublons, monument et 6 essais, anglais.
- **Les tests ont guidé le changement** : passer à 6 essais a fait échouer exactement les tests à revoir, et deux
  nouveaux tests surveillent les fichiers de traduction. 189 → 203 tests.
- **La fenêtre a été vérifiée en image**, en français, en anglais et après un changement de langue en pleine partie :
  633 points de haut, toujours sous la limite d'un écran portable.

## Phase 9 : le bonus des départements

### Une seule liste pour deux langages

- **Pourquoi** : la liste « région -> départements » était écrite dans le script Python des images. Le Java en a besoin
  aussi (les questions du bonus, les tests). La recopier dans un `enum` Java ferait deux listes, qui finiraient par se
  contredire (un département oublié d'un côté seulement).
- **Comment le faire** : la liste est sortie dans un fichier de **données**, `resources/departements/departements.json`,
  que les deux lisent : Python avec `json.load`, Java avec Jackson (`Decoupage`). Le script vérifie en plus que les
  noms du fichier sont ceux des contours officiels, et les tests Java que chaque département est dans **une région et
  une seule** à chaque époque (101 départements, ni trou ni doublon).
- **Comment le penser** : quand deux programmes ont besoin de la même information, ni l'un ni l'autre ne doit la
  posséder : on la met **entre les deux**, dans un format que les deux savent lire (JSON, CSV), et chacun la vérifie.

### Charger une seule fois, au premier besoin : l'idiome du *holder*

- **Pourquoi** : lire le fichier des départements à chaque appel de `getDepartements()` serait lent ; le lire au
  démarrage du jeu ralentirait le lancement pour un bonus qu'on ne jouera peut-être pas.
- **Comment le faire** : une petite classe imbriquée `Charge` contient les données dans des champs `static`, remplis
  par un bloc `static`. Java ne charge une classe qu'au moment où l'on s'en sert pour la première fois, et garantit que
  son bloc `static` ne s'exécute qu'**une seule fois**, même si deux fils d'exécution arrivaient en même temps. Pour
  les contours, un `ConcurrentHashMap` et `computeIfAbsent` gardent chaque fichier déjà lu.
- **Comment le penser** : « paresseux » (*lazy*) et « une seule fois » sont deux besoins classiques ; la machine Java
  sait déjà faire les deux pour les classes : autant s'en servir plutôt que d'écrire ses propres `if (deja == null)`.

### Simplifier un tracé : Douglas-Peucker

- **Pourquoi** : les contours officiels ont 193 000 points. À 400 pixels de large, la plupart ne se voient pas : ils
  alourdissent le `.jar` et ralentissent chaque dessin.
- **Comment le faire** : on garde les deux bouts d'un tracé, puis le point le plus éloigné de la ligne droite qui les
  joint, s'il s'en écarte de plus d'une tolérance, et l'on recommence de chaque côté. Les points restants sont arrondis
  à des entiers dans un carré de 2000 unités. Écrit avec une **pile** plutôt que par récursion : un tracé de plusieurs
  milliers de points dépasserait la profondeur d'appels permise par Python. Résultat : 112 000 points, 1,1 Mo.
- **Comment le penser** : la précision utile dépend de **l'usage** (ici, un cinquième de pixel). Garder plus, c'est
  payer pour rien ; garder moins, c'est voir des escaliers.

### Dessiner soi-même : `Path2D` et la règle pair-impair

- **Pourquoi** : une image PNG ne dit pas sur quel département on a cliqué. Il faut les formes elles-mêmes.
- **Comment le faire** : chaque département devient un `Path2D` : `moveTo` le premier point d'un tracé, `lineTo` les
  suivants, `closePath`. Un département a parfois plusieurs tracés : ses îles, et ses **trous** (l'enclave des Papes,
  du Vaucluse, est un trou dans la Drôme). Avec `WIND_EVEN_ODD`, un point est dans la forme s'il est entouré par un
  nombre **impair** de tracés : dans l'enclave, on est entouré deux fois (le tour de la Drôme et le trou), donc dehors.
  `fill` (dessiner) et `contains` (le test du clic) appliquent la même règle.
- **Comment le penser** : dessiner et tester un clic sont deux usages d'**une même forme**. Si l'on dessinait d'un
  côté et testait de l'autre (une image et des rectangles), ils finiraient par ne plus correspondre.

### Du fichier à l'écran, et retour : `AffineTransform`

- **Pourquoi** : les contours sont en unités du fichier ; la carte doit tenir dans le composant, quelle que soit sa
  taille, sans être déformée. Et un clic arrive en pixels : il faut savoir à quel point du fichier il correspond.
- **Comment le faire** : `ajuster` construit une transformation (déplacer, agrandir, déplacer) avec le même rapport
  sur les deux axes. `createTransformedShape` donne la forme à dessiner, le trait restant à 1 pixel ; pour un clic,
  `inverseTransform` fait le chemin inverse, puis `contains` dit dans quel département on est. L'encart de Paris est
  la même carte avec **une autre transformation**, et `clip` empêche le dessin de déborder du cadre de l'encart.
- **Comment le penser** : séparer les **coordonnées du monde** (le fichier) de celles de l'**écran**, avec une seule
  transformation entre les deux, et son inverse. C'est le principe de tout logiciel de dessin, de carte ou de jeu.

### La souris, les bulles d'aide et le `CardLayout`

- **Pourquoi** : la carte doit réagir au survol (couleur plus foncée), au clic, et, une fois le bonus fini, dire le nom
  du département survolé. Et elle doit prendre la place de la silhouette sans changer la taille de la fenêtre.
- **Comment le faire** : un seul `MouseAdapter` sert d'écouteur de clics (`addMouseListener`) et de mouvements
  (`addMouseMotionListener`). `mousePressed` plutôt que `mouseClicked`, qui n'arrive pas si la souris a bougé d'un
  pixel entre l'appui et le relâchement. `setToolTipText("")` inscrit le composant auprès des bulles d'aide, puis
  `getToolTipText(MouseEvent)` donne le texte selon la position. Le `CardLayout` empile l'image et la carte au même
  endroit et n'en montre qu'une (`show`).
- **Comment le penser** : un composant fait maison (`JComponent` + `paintComponent`) se comporte comme les autres si
  l'on passe par les mêmes mécanismes de Swing (écouteurs, bulles, mises en page), au lieu de les réinventer.

### Attendre sans bloquer : `javax.swing.Timer`

- **Pourquoi** : après une réponse, le joueur doit voir si elle était juste avant la question suivante. Un
  `Thread.sleep` sur l'Event Dispatch Thread bloquerait tout : la fenêtre ne se redessinerait même pas, la réponse ne
  s'afficherait jamais.
- **Comment le faire** : un `Timer` de Swing, `setRepeats(false)`, rappelle `apresReponse` sur l'EDT au bout de
  1,2 seconde. Pendant ce temps, la carte est « bloquée » et les boutons grisés. Changer de partie arrête le `Timer`.
- **Comment le penser** : sur l'EDT, on ne fait jamais attendre : on **programme** la suite. Même idée que
  `SwingUtilities.invokeLater`, avec un délai.

### Faire évoluer un fichier enregistré sans casser les anciens

- **Pourquoi** : l'historique de chaque joueur a été écrit sans bonus. Le nouveau jeu doit le lire, et, si possible,
  un ancien jeu doit encore lire un fichier récent.
- **Comment le faire** : un **champ ajouté, facultatif** : `Resultat.bonus`, les numéros donnés, `null` pour « pas
  joué ». Un ancien fichier n'a pas ce champ : Jackson le laisse à `null`, ce qui est exactement vrai. Un ancien jeu
  ignore ce champ inconnu (`FAIL_ON_UNKNOWN_PROPERTIES` désactivé depuis la Phase 5). Un second constructeur à quatre
  valeurs évite de toucher à tous les endroits qui créent un résultat sans bonus. Comme la partie, le bonus n'est pas
  enregistré « tel quel » : on garde les réponses et on le **rejoue** ; relu en cours (jeu fermé au milieu), il est
  terminé comme « passé ». Un test lit un fichier écrit à la main au format de la Phase 8.
- **Comment le penser** : ajouter est sans risque, renommer ou supprimer ne l'est pas. Un champ absent doit avoir un
  sens naturel (`null` = « pas joué »), sinon il faut une conversion et un numéro de version.

### Une moyenne de pourcentages

- **Pourquoi** : « 40 départements trouvés sur 60 » donnerait 13 fois plus de poids à un bonus en Occitanie
  (13 départements) qu'à un bonus à Mayotte (un seul).
- **Comment le faire** : le pourcentage de chaque bonus, puis leur moyenne (`mapToDouble(…).average()`), arrondie à la
  fin seulement.
- **Comment le penser** : avant de faire une moyenne, se demander **ce qui doit peser autant** : chaque bonus, ou
  chaque département ? Les deux calculs sont justes, ils ne répondent pas à la même question.

### Les notions Java rencontrées

- **Java2D** : `Path2D` (`WIND_EVEN_ODD`), `Shape.contains`, `AffineTransform` (`translate`, `scale`,
  `inverseTransform`, `createTransformedShape`), `Graphics2D.clip`, `BasicStroke` (trait pointillé).
- **Souris** : `MouseAdapter`, `mousePressed`, `mouseMoved`, `mouseExited` ; bulles d'aide par `getToolTipText`.
- **Swing** : `CardLayout`, `javax.swing.Timer`, `setHideActionText` (un bouton qui garde son action mais pas son nom).
- **Chargement paresseux** : classe imbriquée *holder*, `ConcurrentHashMap.computeIfAbsent`.
- **Jackson** sur des ressources du `.jar`, vers des **records** privés qui décrivent la forme du fichier.
- **Records** à deux constructeurs (le canonique et un raccourci qui appelle `this(…)`).

### Quand le joueur change une règle

- **Pourquoi** : en jouant, l'utilisateur a voulu le bonus après **chaque** victoire, pas seulement celle du jour.
  Une décision prise « sur le papier » se corrige souvent une fois le jeu en main : c'est le but du test avant fusion.
- **Comment le faire** : la règle tenait à une seule question, « la partie affichée est-elle gagnée ? » au lieu de
  « la partie du jour est-elle gagnée ? ». La fenêtre garde maintenant le bonus **de la partie affichée** (`bonus`)
  et, à part, celui du jour (`bonusDuJour`), qu'elle retrouve en revenant à la partie du jour. L'ordre du bonus
  libre est tiré au hasard (`Bonus.auHasard(region, Random)`) ; le `Random` est un paramètre, si bien qu'un test peut
  donner une graine fixe et retrouver le même ordre.
- **Comment le penser** : quand une règle dépend de « laquelle », se demander si l'état appartient à **la chose
  affichée** ou à **une chose précise** ; les mélanger donne des bugs du type « le bonus du jour apparaît en partie
  libre ».

### Comparer encore les deux versions

- **Pourquoi** : la version web a continué d'avancer après la Phase 8 (web.6, web.6.2, la liste cliquable). Sans
  comparaison régulière, les deux jeux redivergent.
- **Comment le faire** : lire l'historique du web depuis la dernière comparaison (`git log`, les messages de PR
  détaillent chaque correction), puis classer chaque nouveauté : **utile sur le bureau** (partage, confirmation,
  minuit, liste cliquable, aide au premier lancement), ou **propre au navigateur** (synchroniser les onglets, thème
  « automatique »). Les mêmes valeurs de test que le web (les carrés du partage) vérifient qu'on calcule pareil.
- **Comment le penser** : reprendre une idée, pas un code : `navigator.clipboard` devient `Toolkit.getSystemClipboard`,
  `<dialog>` devient `JDialog`, `setTimeout` devient `javax.swing.Timer`.

### Un quatrième cas dans une interface scellée

- **Pourquoi** : « bret » + Entrée doit jouer la Bretagne, et « nor » (trois régions possibles) doit demander de
  choisir. C'est une réponse **nouvelle** de `Partie.proposer`.
- **Comment le faire** : ajouter `record Plusieurs()` à `Reponse`, puis compiler : le compilateur a refusé le `switch`
  de `Fenetre.jouer` (« does not cover all possible input values »), exactement à l'endroit à compléter.
- **Comment le penser** : c'est la promesse de `sealed` faite en Phase 8, tenue ici : ajouter un cas ne peut pas être
  oublié.

### Fixer une valeur au premier essai

- **Pourquoi** : le partage affiche 🌀 ou 🙈 si la partie a été jouée avec la silhouette tournée ou cachée. Si l'on
  regardait les réglages au moment de partager, on pourrait cacher la silhouette juste avant de partager une partie
  jouée sans. Il faut savoir avec quels modes la partie **a été jouée**.
- **Comment le faire** : un record `ModesDifficiles`, `null` tant que la partie n'a pas d'essai (les réglages
  comptent alors tout de suite), puis figé au premier essai et enregistré avec la partie du jour (champ `modes`,
  `null` dans les anciens fichiers). Son constructeur compact garantit qu'une silhouette cachée n'est jamais tournée.
- **Comment le penser** : distinguer **le réglage** (ce que le joueur veut maintenant) de **l'état de la partie** (ce
  qui s'est passé). Le second ne doit dépendre du premier qu'à un moment précis, puis plus du tout.

### Le presse-papiers, et un Timer qui s'arrête tout seul

- **Pourquoi** : partager, c'est copier un texte pour le coller dans une messagerie ; et le compte à rebours doit
  bouger chaque seconde, mais seulement pendant que la fenêtre des statistiques est ouverte.
- **Comment le faire** : `Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(texte),
  null)`, avec un `catch (IllegalStateException e)` : une autre application peut tenir le presse-papiers un instant.
  Le texte lui-même est construit par `Partage.texte`, sans rien afficher, donc testé. Le compte à rebours est une
  `JLabel` qui démarre son `Timer` dans `addNotify` (le composant entre dans une fenêtre affichée) et l'arrête dans
  `removeNotify` (la fenêtre se ferme). Le passage à minuit est un autre `Timer`, réglé sur le temps qui reste.
- **Comment le penser** : tout ce qui démarre (Timer, fil d'exécution, fichier ouvert) doit savoir **quand
  s'arrêter** ; le rattacher à la vie d'un composant le fait sans y penser.

### Un test qui lit le code

- **Pourquoi** : une clé de texte écrite dans le code mais oubliée dans le fichier ne se voit qu'en jeu, au moment
  d'afficher la phrase. C'est arrivé en écrivant la confirmation d'abandon (une modification de fichier ratée, sans
  que rien ne le signale).
- **Comment le faire** : `TextesTest.clesUtilisees` parcourt `src/main/java` (`Files.walk`), cherche `texte("…")` et
  `action("…")` avec une expression régulière, et vérifie que chaque clé existe.
- **Comment le penser** : quand une erreur est passée une fois, se demander quel test l'aurait attrapée, et l'écrire.

## Bilan de la Phase 9

- **Le bonus est complet** : carte cliquable, zoom sur Paris, question du numéro en outre-mer, mode B caché
  (`Bonus.MODE = NOM`), enregistrement, score moyen, textes en français et en anglais, aide.
- **Une seule liste de départements** pour Java et Python, et des contours générés (les anciennes régions comprises).
- **Un commit par étape** dans une seule PR : données, contours, règles, affichage, enregistrement, finitions ;
  puis, après le test du jeu, le bonus après chaque victoire et huit nouveautés reprises du web, une par commit.
- **307 tests** (203 avant) : les règles du bonus, le découpage, les contours, le clic (y compris dans l'encart),
  l'enregistrement et la lecture d'un ancien fichier.
- **La fenêtre a été vérifiée en image** (sans l'ouvrir à l'écran) : clair et sombre, français et anglais, Bretagne,
  Île-de-France, Occitanie, Guadeloupe, relance après un bonus interrompu, fenêtre des statistiques. Toujours
  625 points de haut.

---

## Phase 10 : le bonus revu

### Déplacer un moment du jeu sans le dupliquer

- **Pourquoi** : les résultats s'ouvraient à la victoire, et le bonus à leur fermeture. Il fallait inverser : le bonus
  d'abord, les résultats à sa fin. Or « ouvrir les résultats » arrive maintenant à cinq moments (fin du bonus, bonus
  passé, défaite, abandon, lancement du jeu) et de deux façons (statistiques du jour, fenêtre de fin d'une partie
  libre). Recopier le choix à chaque endroit, c'était risquer d'en oublier un.
- **Comment le faire** : une seule méthode, `montrerResultats()`, sait **quoi** ouvrir ; les cinq moments ne disent
  que **quand** (directement, par `invokeLater`, ou par un `Timer`). Pour trouver tous les endroits concernés, chercher
  les appels de l'ancienne méthode (Ctrl+Alt+H dans IntelliJ : la hiérarchie des appels), puis la renommer
  (Maj+F6) : le nouveau nom, `resultatsEnFin`, dit ce qu'elle fait désormais.
- **Comment le penser** : séparer la **décision** (quoi montrer) du **déclenchement** (quand). Le jour où l'on change
  ce qu'on montre, on ne touche qu'à un endroit ; le jour où l'on ajoute un moment, on ajoute un appel.

### Lire deux formats, n'en écrire qu'un

- **Pourquoi** : le bonus était enregistré comme la liste des numéros donnés, dans l'ordre du jour : le département
  demandé s'en déduisait. En mode C, le joueur choisit l'ordre : il faut garder **les deux** numéros. Mais les fichiers
  des joueurs contiennent déjà l'ancien format.
- **Comment le faire** : un nouveau champ, `paires` (`[["29", "22"], …]`), **à côté** de l'ancien `bonus`. On n'écrit
  plus que `paires` (`Resultat.avecBonus` met `bonus` à `null`) ; `rejouerBonus` lit l'un ou l'autre. Jackson laisse à
  `null` un champ absent du fichier : un fichier d'avant la phase 9 n'a ni l'un ni l'autre, « pas de bonus ». Un test
  relit un ancien format, puis le réenregistre et vérifie qu'il est passé au nouveau, avec les mêmes réponses.
- **Comment le penser** : un format enregistré est une **promesse** envers les fichiers d'hier. On peut l'enrichir,
  jamais la rompre ; et rejouer les réponses (plutôt qu'enregistrer le résultat) permet de relire un vieux fichier avec
  les règles d'aujourd'hui, comme pour la partie.

### Laisser le compilateur trouver ce qu'il faut compléter

- **Pourquoi** : le mode C ajoute une sorte de question (`CHOIX`) et deux réponses (`Plusieurs`, `DejaTrouve`). Chaque
  `switch` qui les traite doit le savoir.
- **Comment le faire** : `ReponseBonus` est une interface **scellée** (`sealed`), et `Question` un `enum`. Un `switch`
  écrit comme une **expression** (`return switch …`) ou sur une interface scellée doit couvrir tous les cas, sans
  `default`. Ajouter les cas fait donc échouer la compilation à chaque `switch` incomplet : `Fenetre.repondre`,
  `Textes.questionBonus`. La liste des erreurs **est** la liste du travail.
- **Comment le penser** : un `default` est commode, mais il fait taire le compilateur le jour où l'on ajoute un cas. Sur
  une liste fermée de possibilités, mieux vaut écrire chaque cas, et laisser le compilateur rappeler ceux qui manquent.

### Un composant dessiné à la main, au clavier

- **Pourquoi** : un bouton Swing sait recevoir le focus, se dessiner entouré, réagir à Espace. La carte, dessinée dans
  `paintComponent`, ne sait rien de tout cela : sans travail en plus, le bonus ne se jouait qu'à la souris.
- **Comment le faire** : `setFocusable(true)` pour que Tab s'y arrête ; deux tables pour les touches, `InputMap`
  (touche -> nom d'action) et `ActionMap` (nom -> ce qu'il faut faire), avec `WHEN_FOCUSED` : les flèches et Entrée
  n'agissent que quand la carte a le focus (ailleurs, Entrée garde son rôle de bouton par défaut) ; un `FocusListener`
  pour redessiner à l'arrivée et au départ du focus ; et, dans `paintComponent`, le département visé entouré de la
  couleur du focus du thème (`UIManager.getColor("Component.focusColor")`), seulement si `isFocusOwner()`.
- **Comment le penser** : l'accessibilité au clavier n'est pas un bonus : c'est la moitié du contrat d'un composant.
  Quand on dessine soi-même, on reprend aussi ce contrat à sa charge. Et on ne montre au clavier que ce que la souris
  montrerait : la carte entoure un département, sans écrire son nom, qui serait la réponse.

### Retirer une minuterie

- **Pourquoi** : après chaque réponse, un `Timer` attendait 1,2 s avant la question suivante. En mode C, il n'y a plus
  de question suivante : c'est le joueur qui choisit. Le garder, c'était bloquer la carte pour rien.
- **Comment le faire** : supprimer le champ `pause` et laisser le compilateur montrer chaque usage
  (`pause.isRunning()`, `pause.stop()`…), puis se demander pour chacun ce qu'il protégeait. Il ne reste qu'un `Timer`,
  celui qui ouvre les résultats 1,5 s après la dernière réponse ; il est arrêté dès qu'on quitte le bonus, sinon il
  ouvrirait les résultats de la partie d'avant.
- **Comment le penser** : chaque minuterie est un petit état caché (« quelque chose va se passer plus tard »). Moins il
  y en a, moins il y a de cas à imaginer : que se passe-t-il si le joueur change de partie, de langue, ferme le jeu
  pendant l'attente ?

### Garder le jeu jouable entre deux commits

- **Pourquoi** : la phase est faite en trois PR empilées. Si 10.2 avait déjà mis `Bonus.MODE` à `CHOIX`, le jeu de 10.2
  aurait proposé un mode dont la carte ne savait pas encore choisir.
- **Comment le faire** : 10.2 ajoute les règles sans changer le mode ; 10.3 change le mode en même temps que
  l'affichage. Les tests qui supposaient le mode A le disent maintenant eux-mêmes (`bonusCarte()` dans
  `HistoriqueTest`), au lieu de dépendre de la constante.
- **Comment le penser** : chaque commit devrait pouvoir être lancé. C'est ce qui permet de revenir à n'importe quel
  point de l'historique (`git bisect`) pour trouver quand un bug est apparu. Et un test ne devrait dépendre que de ce
  qu'il dit tester.

### Vérifier en image, à la vraie taille

- **Pourquoi** : la première série d'images montrait une fenêtre plus large que dans le jeu. Le harnais refaisait
  `pack()` à chaque image, alors que le jeu ne le fait qu'au lancement : la largeur est celle de l'état de départ
  (441 points), et la saisie se partage ce qui reste avec les boutons.
- **Comment le faire** : un seul `pack()`, juste après la création de la fenêtre, comme `afficher()`. À la bonne
  largeur, le texte grisé de la saisie était coupé (« Cliquez d'abord sur un dép… ») : il est devenu « Cliquez d'abord
  la carte ». Ce texte grisé (*placeholder*) n'existe pas en Swing pur : FlatLaf le dessine quand on le demande par
  `putClientProperty("JTextField.placeholderText", …)`.
- **Comment le penser** : un outil de vérification doit imiter le vrai programme jusque dans ses détails. Une image
  fausse rassure à tort.

## Bilan de la Phase 10

- **Le bonus commence dès la victoire**, et les résultats s'ouvrent à sa fin ; le mode C (choisir, puis nommer) est
  celui des joueurs, au clavier comme à la souris.
- **Trois PR empilées** : l'enchaînement, les règles (sans affichage), l'affichage.
- **318 tests** (307 avant) : le mode C (ordre libre, déjà trouvé, début de nom parmi les 101), les paires, la relecture
  de l'ancien format, le clavier de la carte, les textes.
- **Vérifié en image** (sans ouvrir de fenêtre à l'écran) : Bretagne, Île-de-France en thème sombre, Guadeloupe en
  anglais, partie libre, fin du bonus. Pas vus en image : le focus entouré (il faut une fenêtre affichée) et les
  boîtes de dialogue des résultats.

## Phase 11 : les corrections relevées en jouant

### Une action qui répond

- **Pourquoi** : en anciennes régions, « nor » puis Entrée disait « choisissez dans la liste »… que l'autocomplétion
  venait de fermer. Elle fermait sa liste **avant** de valider, sans savoir si la saisie serait acceptée : elle recevait
  un `Runnable`, une action qui ne répond rien.
- **Comment le faire** : remplacer le `Runnable` par un `BooleanSupplier` (`java.util.function`) : une action qui
  renvoie vrai ou faux. `Fenetre.jouer()` renvoie vrai si la saisie a compté ; `refuser(...)` renvoie toujours faux, ce
  qui permet d'écrire `return refuser(...)`. Refusée, l'autocomplétion appelle `mettreAJour()`, qui rouvre la liste sur
  ce que la saisie évoque, **sans ligne surlignée** : un second Entrée ne joue pas une région au hasard. Le test simule
  les deux réponses avec un simple champ `acceptee`.
- **Comment le penser** : un composant réutilisable (l'autocomplétion ne connaît ni les régions ni le bonus) a parfois
  besoin d'un **résultat** de celui qui l'utilise. On ne lui apprend pas les règles du jeu : on lui fait dire ce qu'il
  lui faut savoir, ici un seul booléen. Choisir l'interface fonctionnelle la plus petite qui porte l'information.

### Ne rien faire est aussi une décision

- **Pourquoi** : valider un champ vide affichait « «  » n'est pas une région reconnue », avec des guillemets vides.
- **Comment le faire** : deux lignes au début de `Fenetre.jouer()` : `if (texte.isBlank()) return false;`. Un seul
  endroit couvre la partie, le bonus, le bouton Valider et la touche Entrée.
- **Comment le penser** : chercher l'endroit par où **tout** passe, plutôt que de corriger chaque message. Et un Entrée
  de trop n'est pas une faute à reprocher au joueur : le silence est la bonne réponse.

### Déduire une donnée plutôt que la recopier

- **Pourquoi** : pour dire « Alsace : une ancienne région, aujourd'hui dans la région Grand Est », il faut savoir quelle
  nouvelle région contient l'Alsace. On aurait pu l'écrire dans l'`enum` (un champ de plus, 22 fois).
- **Comment le faire** : `RegionFr.autreEpoque()` le **déduit** des départements, déjà connus pour le bonus : deux
  régions d'époques différentes qui ont un département en commun. Un test paramétré (`@EnumSource(RegionFr.class)`)
  vérifie l'invariant sur toutes les régions : chaque ancienne est dans une seule nouvelle, et le lien va dans les deux
  sens.
- **Comment le penser** : une information écrite deux fois finit par se contredire. Quand une donnée découle d'une autre,
  la calculer ; et écrire en test la règle qui la rend juste (« en 2016, aucun département n'a changé de région »).

### L'ordre des règles compte

- **Pourquoi** : en nouvelles régions, « Bourgogne » n'évoque qu'une suggestion, Bourgogne-Franche-Comté, qui était
  donc jouée : un essai que le joueur n'avait pas voulu.
- **Comment le faire** : dans `Partie.proposer`, chercher le **nom exact** d'une région de l'autre époque **avant** les
  suggestions. La nouvelle réponse `Reponse.AutreEpoque` est refusée sans coûter d'essai. L'interface étant scellée, le
  compilateur a montré le seul `switch` à compléter (`Fenetre.jouer`).
- **Comment le penser** : quand plusieurs règles peuvent s'appliquer à une même saisie, la plus précise passe en
  premier. Écrire un test pour chaque cas où deux règles se croisent (`autreEpoqueAvantSuggestions`).

### La grammaire dans les fichiers de textes

- **Pourquoi** : « Quel est le numéro de : La Réunion ? » : les deux-points évitaient de choisir entre « de la
  Guadeloupe », « de La Réunion » et « de Mayotte ». Et « A, B et C » s'écrit « A, B and C » en anglais.
- **Comment le faire** : une phrase entière par département d'outre-mer (`bonus.numero.971`…), et une clé
  `enumeration = %s et %s` qui joint le dernier nom. Le code ne fait que choisir la clé ; un test vérifie que chaque
  région d'un seul département a sa phrase dans les deux langues.
- **Comment le penser** : les articles, les accords, les pluriels sont propres à chaque langue. Les laisser au traducteur
  (le fichier de textes) plutôt qu'au code, même si cela fait quelques lignes de plus.

### Un message sur deux lignes

- **Pourquoi** : « Grand Est : une région d'après 2016, qui regroupe Alsace, Champagne-Ardenne et Lorraine. » était
  coupé par « … » : un `JLabel` n'écrit qu'une ligne. Vu seulement **en image**, à la vraie largeur de la fenêtre.
- **Comment le faire** : une petite classe `Message extends JLabel` habille le texte en HTML (que Swing sait couper),
  centré par `text-align`, et **échappe** `<`, `>` et `&` (une saisie du joueur n'est pas du HTML). Le JLabel calcule sa
  hauteur pour une seule ligne : `getPreferredSize` demande à la « vue » HTML (`BasicHTML.propertyKey`) sa hauteur à la
  largeur réelle (`vue.setSize(largeur, 0)`, puis `getPreferredSpan(View.Y_AXIS)`).
- **Comment le penser** : un texte plus long arrive toujours un jour (une autre langue, un nom composé). Prévoir qu'il
  passe à la ligne plutôt que de raccourcir la phrase. Et toute donnée venue de l'utilisateur, insérée dans un format
  (HTML, SQL, JSON), doit être échappée.

### Ce qu'on montre doit pouvoir être relu

- **Pourquoi** : les suggestions du bonus montrent maintenant « Finistère (29) », pour apprendre les numéros en
  passant. Mais choisir une suggestion écrit ce texte dans la saisie : il doit être une réponse acceptée.
- **Comment le faire** : `Departement.nomEtNumero()` fabrique le texte, et `Departement.chercher` le reconnaît
  (`simplifier` enlève les parenthèses et garde les chiffres : « finistere29 »). Un test fait l'**aller-retour** pour
  les 101 départements : `chercher(d.nomEtNumero())` redonne `d`. Un nom et un numéro qui ne vont pas ensemble
  (« Finistère (22) ») ne reconnaissent rien.
- **Comment le penser** : quand un même texte est écrit par le programme et relu par lui, tester l'aller-retour sur
  toutes les valeurs, pas sur un exemple.

### Un test qui échoue au hasard

- **Pourquoi** : deux fois, un test qui se servait d'un dossier temporaire (`@TempDir`) a échoué sur « Failed to delete
  temp directory », puis est passé à la relance. Rien dans le code testé : sous Windows, un fichier encore ouvert (par
  l'antivirus, l'indexation) ne peut pas être supprimé.
- **Comment le faire** : relancer, lire le message jusqu'au bout (`DirectoryNotEmptyException` : c'est le nettoyage
  qui échoue, pas une assertion), et noter le cas. S'il revenait souvent, JUnit sait régler le nettoyage de ses dossiers
  temporaires (l'attribut `cleanup` de `@TempDir`) : à regarder à ce moment-là.
- **Comment le penser** : distinguer un test **rouge** (le code est faux) d'un test **instable** (l'environnement
  hésite). Les deux se traitent, mais pas de la même façon.

## Bilan de la Phase 11

- **Trois PR empilées**, comme le web, les mêmes jours : 11.1 les bugs (liste rouverte, saisie vide), 11.2 la saisie et
  la fin de partie (autre époque, tous les indices, message sur deux lignes), 11.3 le bonus (question d'outre-mer,
  numéros dans les suggestions).
- **403 tests** (318 avant) : la plupart sont des tests paramétrés sur toutes les régions (le lien entre les époques, la
  question du numéro) et l'aller-retour des 101 départements.
- **Vérifié en image** : le message de « Grand Est » sur deux lignes, la liste rouverte après « nor », les indices
  après une victoire au premier essai, les suggestions « Corse-du-Sud (2A) », la question de La Réunion.
- Le point 12 (la carte de fin, avec les régions proposées) reste pour plus tard.

## Phase 12 : la liste des départements

### Le domaine décide, la fenêtre affiche

- **Pourquoi** : deux questions de règle se posaient : quand le bonus a-t-il sa liste (pas pour la question du numéro
  d'outre-mer, où la liste et ses numéros donneraient la réponse) ? quels départements barrer ?
- **Comment le faire** : deux méthodes de `Bonus`, sans rien d'affichage : `avecListe()` (vrai en mode `CHOIX`
  seulement) et `repondus()` (le département **joué** de chaque tentative, `Tentative::demande`, trouvé ou manqué).
  Testées dans `BonusTest` en quelques lignes, sans ouvrir de fenêtre. Les mêmes que le web (`avecListe`, `repondus`).
- **Comment le penser** : dès qu'une phrase commence par « seulement si » ou « sauf quand », c'est une règle du jeu :
  elle va dans le domaine, où elle se teste en une ligne. La fenêtre se contente de demander.

### Une action, deux listes

- **Pourquoi** : la même commande (menu Jeu, Ctrl+L) ouvre la liste des régions pendant la partie, celle des
  départements pendant le bonus. Le web gardait deux compteurs de demandes, partagés entre deux composants : un piège
  qu'il a fallu déjouer.
- **Comment le faire** : en Swing, `montrerListe()` regarde l'état du jeu **au moment du clic** (`listeDuBonus()`) et
  ouvre la bonne liste. Seul le **nom** doit suivre : `nommerListe()` change la valeur `Action.NAME`, et l'article du
  menu, qui écoute son `Action` (un `PropertyChangeListener` posé par Swing), se renomme tout seul. Appelée aux trois
  endroits où la réponse peut changer : l'entrée dans le bonus, la sortie, le changement de langue.
- **Comment le penser** : ce qui peut se **recalculer** au moment voulu n'a pas besoin d'être mémorisé (pas de risque
  d'oubli). Ce qui doit être **affiché d'avance** (un nom de menu), lui, se met à jour à chaque transition : les
  compter (ici trois) et y appeler la même méthode.

### Extraire au deuxième usage

- **Pourquoi** : la liste des départements ressemble à celle des régions : un nom par bouton, barré au besoin, une
  phrase d'aide, Échap pour fermer.
- **Comment le faire** : deux petites méthodes communes, `nomDeListe(texte, barre, actif, clic)` et
  `ouvrirListe(fenetre, aide, noms)`, que les deux listes appellent. Ce qui diffère (le titre, la règle du grisé, ce
  que fait un clic) reste dans chacune, passé en paramètre (`Runnable clic`).
- **Comment le penser** : copier-coller le premier code aurait été plus rapide, mais une correction (une bordure,
  l'accessibilité) aurait dû être faite deux fois. Au deuxième usage, chercher ce qui est **pareil** et ce qui
  **varie** : le pareil devient une méthode, ce qui varie devient ses paramètres.

### Une liste trop longue pour l'écran

- **Pourquoi** : 101 départements sur deux colonnes, c'est 51 lignes : bien plus que les 672 points de haut d'un écran
  portable à 150 %.
- **Comment le faire** : les noms dans un `JScrollPane` de hauteur fixe (420, comme l'aide), et
  `getVerticalScrollBar().setUnitIncrement(16)` : sans cela, un cran de molette ne descend que d'un point.
- **Comment le penser** : chaque fenêtre se pense à la taille du plus petit écran visé, avec le contenu le plus long
  (ici, toutes les lignes ; ailleurs, la langue la plus bavarde).

### Ce qui ne se voit pas, se dit

- **Pourquoi** : un nom barré se voit, mais un lecteur d'écran lit seulement « Finistère (29) », sans le trait.
- **Comment le faire** : `nom.getAccessibleContext().setAccessibleName(nom + ", déjà répondu")`, comme le
  `aria-label` du web.
- **Comment le penser** : chaque information portée **seulement** par l'apparence (une couleur, un trait, une icône)
  a besoin d'un équivalent en mots.

### Vérifier une fenêtre modale par programme

- **Pourquoi** : le harnais de vérification en images (perdu entre deux sessions) a été réécrit. Une liste est modale :
  `setVisible(true)` ne rend la main qu'à sa fermeture, alors comment la photographier ?
- **Comment le faire** : un `javax.swing.Timer` lancé **juste avant** l'ouverture : la liste ouverte, Swing continue de
  traiter les événements (une « boucle secondaire »), le Timer se déclenche, trouve la fenêtre (`Window.getWindows()`),
  la dessine dans une image (`getRootPane().paint(g)`), puis clique un nom (`doClick()`) ou la ferme. Les méthodes
  privées de `Fenetre` sont appelées par **réflexion** (`getDeclaredMethod`, `setAccessible(true)`) : permis dans un
  outil de vérification, jamais dans le jeu.
- **Comment le penser** : une fenêtre modale n'arrête pas Swing, elle arrête seulement le code qui l'a ouverte. Et la
  date fixée par l'horloge (`Clock.fixed`) choisit la région : quatre dates d'outre-mer ont d'abord montré le
  cas du numéro (la liste des régions, toute grisée), puis la Bretagne le cas principal.

## Bilan de la Phase 12

- **Une seule PR** (#48), ménage du retour sur le PC compris, le 23 octobre 2026 : étiquette `phase-12.0` posée par
  une autre session au même moment (qui a ouvert #47 pour le noter), branche du cloud supprimée. Deux sessions qui
  font le même ménage en parallèle : vérifier ce qui est **déjà fait** (`git ls-remote`) avant d'agir, et ne pas
  s'étonner d'un « already exists ».

### Séparer deux projets (le 23 octobre 2026)

- **Pourquoi** : le Java et le web se renvoyaient l'un à l'autre (plans, tâches communes, PR jumelles). Deux sessions
  travaillaient en parallèle sur les mêmes documents, d'où le conflit de la #48. Le web n'est plus qu'un outil de
  comparaison.
- **Comment le faire** : retirer les **liens de travail** (renvois au plan du web, « à faire aussi côté web »,
  numéros de PR du web), garder l'**histoire** et les **comparaisons**, et écrire la règle dans `CLAUDE.md`, que
  Claude lit au début de chaque conversation.
- **Comment le penser** : un renvoi vers un autre dépôt est une dépendance, comme un `import` : il faut le tenir à
  jour, et il casse quand l'autre bouge. Un document se suffit à lui-même quand on peut le lire sans ouvrir l'autre
  projet.
- **406 tests** (403 avant) : `avecListe`, `repondus`, le tri des 101 départements.
- **Vérifié en image** : la liste sans département choisi (grisée), avec un choix, un département trouvé puis un
  manqué (barrés), en anglais, le bonus fini ; l'outre-mer (Guadeloupe, Guyane : la liste des régions reste) ; le
  nom de la commande à chaque étape (partie, bonus, anglais, bonus fini, partie libre). Pas vu : le focus après la fermeture (il faut une
  fenêtre affichée à l'écran).

## Phase 13 : le bonus simplifié

### Revenir sur une décision sans la perdre

- **Pourquoi** : à la phase 12, la liste du bonus montrait les 101 départements (« ça serait trop simple sinon »).
  En jouant, le bonus s'est révélé trop difficile pour être le bonus de tout le monde. Supprimer l'ancien choix aurait
  déçu ceux qui l'aimaient.
- **Comment le faire** : l'ancien comportement devient une **option** (« Départements : version difficile »), et le
  nouveau est celui par défaut. Le code ne garde qu'une règle, avec un paramètre : `Bonus.proposes()` donne la région
  ou les 101.
- **Comment le penser** : une décision de *game design* se teste en jouant. Quand elle change, se demander si l'ancienne
  est fausse (on la remplace) ou seulement moins bonne pour la plupart (elle devient une option).

### Le domaine répond, la fenêtre demande (encore)

- **Pourquoi** : la liste **et** les suggestions doivent proposer les mêmes départements. Écrire la règle deux fois,
  c'était risquer qu'elles se contredisent un jour.
- **Comment le faire** : `Bonus.proposes()` décide (selon la question et la version) ; `Fenetre.suggestions` et
  `montrerListeDepartements` se contentent de demander. Le `switch` qui vivait dans la fenêtre a disparu. La règle de
  saisie (`repondre`) cherche ses débuts de nom dans la même liste : ce qu'on suggère est ce qui est joué.
- **Comment le penser** : quand deux affichages doivent montrer la même chose, ils doivent la demander au même endroit.

### Nommer un champ pour que son absence dise vrai

- **Pourquoi** : Jackson donne `false` à un `boolean` absent du fichier. Deux règles demandées : un ancien **bonus**
  se relit « difficile », un ancien **réglage** vaut « simple ».
- **Comment le faire** : dans `Resultat`, le champ s'appelle `bonusSimple` (absent : `false`, donc difficile) ; dans
  `Reglages`, `departementsDifficiles` (absent : `false`, donc simple). Le même mécanisme, deux noms opposés, et
  chacun dit vrai pour les fichiers d'hier. Deux tests lisent un fichier écrit à la main au format d'avant.
- **Comment le penser** : avant d'ajouter un champ enregistré, se demander « que vaut-il dans un fichier qui ne le
  connaît pas ? », puis choisir le nom (ou le type, `Boolean` et `null`) qui donne cette valeur sans conversion.

### Fixer une valeur à la première réponse

- **Pourquoi** : le partage affiche 💪 pour la version difficile. Si l'on pouvait la cocher juste avant de partager,
  le repère mentirait.
- **Comment le faire** : `Bonus.changerVersion` est permis tant que le bonus n'a **aucune réponse**, puis lève une
  `IllegalStateException`. La fenêtre l'appelle par `appliquerVersion()` à deux moments : quand la case change, et
  quand le bonus s'affiche (un bonus passé avant toute réponse peut être repris après un changement). Un refus
  (« pas dans la région ») ne fixe rien : il ne coûte rien.
- **Comment le penser** : c'est la règle des modes difficiles (phase 9), qui sépare le **réglage** de **l'état de la
  partie**. Le second suit le premier jusqu'à un moment précis, puis plus du tout.

### L'ordre des règles, encore

- **Pourquoi** : dans les Pays de la Loire, en version simple, « Loire » est à la fois le nom complet d'un département
  d'une autre région (42) et un mot de Loire-Atlantique et de Maine-et-Loire.
- **Comment le faire** : chercher le nom complet parmi les 101 **avant** les débuts de nom parmi la région : « Loire »
  est refusé (« pas dans la région »), « loire a » joue Loire-Atlantique. Un test pour ce croisement
  (`nomCompletAvantDebut`).
- **Comment le penser** : la leçon de la phase 11 (« la règle la plus précise passe en premier ») se retrouve à chaque
  nouvelle règle de saisie. Chercher dans les données l'exemple où deux règles se croisent, et l'écrire en test.

### Adapter une demande au composant

- **Pourquoi** : la demande parlait d'une rubrique avec une phrase d'aide. Les réglages du Java sont un menu Swing, où
  un article n'a qu'une ligne.
- **Comment le faire** : un **sous-menu** (`JMenu` dans un `JMenu`) fait la rubrique « Bonus 🗺️ » ; la phrase va dans
  la bulle d'aide (`setToolTipText`) et dans « Comment jouer ». La liste, elle, prend la taille de son contenu : 4
  noms en Bretagne, 13 en Occitanie, et le défilement seulement pour les 101 (`Math.min` avec `HAUTEUR_LISTE`).
- **Comment le penser** : une demande décrit une intention ; chaque interface a sa façon de la tenir. Dire l'écart
  avant de coder, puis choisir l'équivalent le plus proche.

### Deux PR empilées, un jeu jouable à chaque étape

- **Pourquoi** : 13.1 ajoute les règles sans le réglage. Si la fenêtre avait suivi la version par défaut (simple), les
  joueurs auraient changé de bonus sans pouvoir revenir en arrière.
- **Comment le faire** : en 13.1, la fenêtre crée ses bonus en version difficile, explicitement (`true`) ; en 13.2,
  elle lit le réglage. La seconde PR a pour base la branche de la première.
- **Comment le penser** : comme à la phase 10, chaque commit doit pouvoir être lancé, et rien ne doit changer pour le
  joueur avant que tout soit prêt.

## Bilan de la Phase 13

- **Deux PR empilées** : 13.1 les règles (`Bonus.proposes`, `changerVersion`, `ReponseBonus.HorsRegion`,
  `Resultat.bonusSimple`), 13.2 le réglage et l'affichage (sous-menu « Bonus 🗺️ », liste et suggestions tirées du
  bonus, message « aucun département de la région », 💪 dans le partage, aide et README).
- **416 tests** (406 avant) : les deux versions, le cas « Loire », la version fixée à la première réponse, la
  relecture des anciens fichiers (historique et réglages), le partage.
- **Vérifié en images** : suggestions « c » en Bretagne (Côtes-d'Armor seul ; 13 noms en difficile), les refus
  « cant » et « Cantal » en français et en anglais, la liste de Bretagne (4 noms), d'Occitanie (13) et la difficile
  (101, défilante), le changement de version avant la première réponse puis sa fixation, le menu Paramètres et son
  sous-menu, le fichier d'historique (`bonusSimple`) et le texte du partage (`🗺️ 1/4 💪`). Pas vu : la bulle d'aide
  (il faut survoler un menu affiché à l'écran ; son texte a été lu par programme).

## Phase 14 : la carte de fin en couleur

### Une image toute faite ne connaît pas la partie

- **Pourquoi** : la carte de fin était une image PNG par région (35 en tout), préparée une fois pour toutes par le
  script Python. Une image fixe ne peut montrer que ce qu'on savait en la fabriquant : la réponse. Les propositions du
  joueur changent à chaque partie ; il y a bien trop de combinaisons pour les préparer toutes.
- **Comment le faire** : garder les **données** (les contours des régions) et laisser le jeu **dessiner** au moment
  voulu, comme la carte des départements du bonus. `CarteFin` reçoit la partie finie et colorie chaque région
  d'après elle. Les 35 images et `Representation.carte` ont disparu.
- **Comment le penser** : précalculer, c'est figer une réponse. C'est bien quand la réponse ne change jamais (une
  silhouette). Dès qu'elle dépend de ce que fait l'utilisateur, il faut conserver la matière première et calculer
  le résultat à la demande.

### Un repère commun, et des encarts

- **Pourquoi** : les fichiers des départements avaient chacun **leur propre repère** (chaque région remplit son
  carré de 2000 unités). Mis côte à côte, ils ne se raccorderaient pas : la Bretagne serait aussi grande que la
  Nouvelle-Aquitaine.
- **Comment le faire** : un nouveau fichier, `france.json`, met toutes les régions de métropole dans **un seul
  repère**, avec la même projection que les anciennes images (`LATITUDE_FRANCE`, la Corse rapprochée). Les régions
  d'outre-mer gardent chacune le leur : ce sont des **encarts**, comme sur les cartes de l'INSEE. Un encart n'est
  ni à sa place ni à l'échelle, d'où le cadre en pointillés qui le dit.
- **Comment le penser** : avant d'assembler des données, se demander « dans quel repère est chacune ? ». Deux
  mesures ne se comparent que dans la même unité, deux formes ne se juxtaposent que dans le même repère.

### Tester des données qu'on ne peut pas relire à la main

- **Pourquoi** : `france.json` fait 87 Ko de nombres. Personne ne le relira, et une erreur (une région oubliée,
  deux régions qui se chevauchent, une ancienne région rangée dans la mauvaise nouvelle) ne se verrait qu'en jouant,
  dans le bon mode.
- **Comment le faire** : des tests qui **balayent** la carte, un point toutes les 8 unités. Chaque point doit tomber
  dans une seule région du mode (à quelques points près, sur les bords). Chaque point d'une ancienne région doit
  aussi tomber dans sa nouvelle région. Celle-ci n'est pas lue dans les contours : elle est **déduite des
  départements** (`RegionFr.autreEpoque`). Deux sources indépendantes doivent dire la même chose.
- **Comment le penser** : pour des données produites par un programme, on ne teste pas chaque valeur. On teste les
  **propriétés** qu'elles doivent respecter (pas de trou, pas de chevauchement, l'inclusion), et on les recoupe avec
  une autre source quand il en existe une.

### Un dégradé, c'est un mélange calculé

- **Pourquoi** : « du jaune pâle à l'orange foncé selon la proximité » : il faut une couleur pour chaque pourcentage,
  de 0 à 100, sans palier visible.
- **Comment le faire** : `melanger(a, b, t)` calcule chaque composante (rouge, vert, bleu) à la part `t` du chemin de
  `a` vers `b` : `a + (b − a) × t`. C'est une **interpolation linéaire**. `degrade` passe par **trois** couleurs : le
  mélange direct de deux couleurs éloignées traverse des teintes ternes. Ce sont des fonctions sans affichage,
  testées à part. Les tests vérifient les bouts, le milieu, et qu'en avançant d'un pour cent la couleur ne
  s'éclaircit jamais et ne saute pas.
- **Comment le penser** : une règle visuelle (« plus foncé quand plus proche ») se traduit en propriété testable
  (« aucune composante ne remonte »). Ce qui est vrai à l'œil doit pouvoir s'écrire comme une inégalité.

### Remplir d'abord, tracer ensuite

- **Pourquoi** : en dessinant région par région (remplir puis tracer le bord), le remplissage de la voisine recouvre
  la moitié du bord déjà tracé. Selon l'ordre du fichier, certaines frontières sont fines et d'autres épaisses.
- **Comment le faire** : deux boucles. D'abord toutes les couleurs, puis tous les bords par-dessus.
- **Comment le penser** : un dessin se fait par **couches**, comme en peinture : le fond, puis les aplats, puis les
  traits. L'ordre des couches compte plus que l'ordre des objets.

### Un champ initialisé, une lambda, et l'ordre de la classe

- **Pourquoi** : la bulle d'aide de la carte nomme la région dans la langue du joueur. Le champ `carteFin` reçoit donc
  de quoi nommer, mais les textes (`textes`) sont lus plus tard, dans le constructeur.
- **Comment le faire** : une **lambda**, `region -> this.textes.nom(region)`, et non une référence de méthode
  `textes::nom`. La référence évalue `textes` **tout de suite**, à la création du champ, alors qu'il vaut encore
  `null` : NullPointerException. La lambda, elle, ne lit le champ qu'au moment du survol. Et `this.textes` plutôt que
  `textes` : Java refuse de lire par son nom seul un champ déclaré plus bas (« illegal forward reference »), même
  dans une lambda.
- **Comment le penser** : `objet::methode` fixe l'objet **maintenant** ; `x -> objet.methode(x)` le relit **à chaque
  appel**. Choisir selon que l'objet peut changer (ici, la langue) ou pas encore exister.

### Charger une seule fois, au premier besoin

- **Pourquoi** : la carte de France est la même pour toutes les parties. La relire à chaque fin de partie serait
  inutile. La lire au lancement ralentirait le démarrage pour rien, si le joueur ne finit jamais de partie.
- **Comment le faire** : une petite classe imbriquée, `ContoursFrance.Lu`, qui contient le champ `static final`.
  Java ne charge une classe qu'à sa première utilisation, et une seule fois, même depuis deux threads. Le fichier est
  donc lu au premier appel de `de()`, puis gardé. C'est l'idiome du **« holder »**.
- **Comment le penser** : c'est le lazy loading (chargement paresseux) sans `synchronized` ni test de `null`. La
  garantie vient de la JVM, pas de notre code.

### Faire le ménage sans rien changer d'autre

- **Pourquoi** : en 14.1, la simplification des contours servait à deux endroits (les départements, la France). En
  14.3, le script ne devait plus produire les 35 images. Toucher un script qui régénère 70 fichiers, c'est risquer
  de les changer sans le vouloir.
- **Comment le faire** : la boucle commune est devenue une fonction, `traces()`. On a vérifié ensuite que les
  fichiers des départements sortaient **identiques**, à la fin de ligne près (`git diff --ignore-cr-at-eol` vide).
  Après le ménage de 14.3, seule la fonction `france()` a été relancée, et son fichier a été comparé à celui de 14.1.
- **Comment le penser** : un *refactoring* ne change pas le résultat. Pour un script, la preuve est simple : on le
  relance et on compare les fichiers produits.

### Trois PR empilées : données, dessin, branchement

- **Pourquoi** : chaque étape se relit seule, et le jeu ne change pas avant la dernière.
- **Comment le faire** : 14.1 ajoute un fichier et sa lecture (rien ne s'en sert encore), 14.2 un composant (rien ne
  l'affiche encore), 14.3 le branche et retire l'ancien. Chaque PR a pour base la précédente.
- **Comment le penser** : construire de bas en haut (les données, puis ce qui les dessine, puis ce qui l'affiche). À
  chaque étape, le jeu se lance et les tests passent.

## Bilan de la Phase 14

- **Trois PR empilées** : 14.1 les contours de la France (`france.json`, `ContoursFrance`, `traces()`), 14.2 le
  dessin (`CarteFin`, le dégradé), 14.3 le branchement (une troisième « carte » du `CardLayout` de la fenêtre, les
  35 images et `Representation.carte` retirées, l'aide, le README).
- **Nouveau pour le joueur** : les régions proposées en couleur, la réponse en vert quand elle est trouvée, l'outre-mer
  en encarts (une réponse en outre-mer a enfin sa carte), le nom de la région au survol.
- **445 tests** (416 avant ; 3 tests des anciennes images retirés) : le contenu du fichier, les chevauchements,
  l'inclusion des anciennes régions, le dégradé, les couleurs d'une partie, la position de chaque région, la bulle
  d'aide, un vrai dessin.
- **Vérifié en images** : la carte seule (gagnée, perdue en thème sombre, anciennes régions, réponse en outre-mer)
  puis la fenêtre entière après une victoire (Mayotte) et une défaite (Martinique, thème sombre). Pas vu : la bulle
  d'aide à l'écran (il faut survoler une fenêtre affichée ; son texte est vérifié par un test).

## Phase 15 : les corrections de la revue

### Une journée ne dure pas toujours 24 heures

- **Pourquoi** : le compte à rebours « Prochaine région dans… » faisait `Duration.between` entre deux
  `LocalDateTime`, des heures **sans fuseau**. Pour elles, toutes les journées durent 24 heures. Mais le 25 octobre
  2026, à 3 h, les montres reculent à 2 h : la journée dure 25 heures. À 1 h du matin, le jeu annonçait 23 heures
  alors qu'il en restait 24. Au printemps (journée de 23 heures), le minuteur de minuit se serait déclenché à 1 h.
- **Comment le faire** : repérer le symptôme, c'est se demander « que se passe-t-il le jour du changement d'heure ? »
  et l'écrire en test : une date, une heure, le temps attendu. Le calcul est passé dans `RegionDuJour.jusquAMinuit`,
  qui prend un `ZonedDateTime` (une heure **avec** son fuseau) : `atStartOfDay(zone)` donne le vrai minuit du
  lendemain, et `Duration.between` compte alors les vraies secondes. La fenêtre lui donne
  `ZonedDateTime.now(horloge)`. Les tests fixent le fuseau `Europe/Paris` : ils passent partout, même sur la machine
  de la CI, réglée sur l'heure universelle.
- **Comment le penser** : `LocalDateTime` dit « ce qu'affiche la montre », `ZonedDateTime` (ou `Instant`) « un moment
  réel ». Pour une **durée** entre deux moments, il faut des moments réels. Les dates sans fuseau conviennent pour
  le calendrier (la région du jour ne dépend que de `LocalDate`), pas pour chronométrer.

### Sortir un calcul de la fenêtre pour pouvoir le tester

- **Pourquoi** : `Fenetre` n'a pas de tests (il faudrait un écran). Un calcul qui y reste ne se vérifie qu'en jouant,
  et le bug du changement d'heure ne se voit que deux nuits par an.
- **Comment le faire** : déplacer le calcul dans une méthode `static` sans affichage, qui reçoit tout ce dont elle a
  besoin en paramètre (`jusquAMinuit(maintenant)` ; `FenetreStatistiques.ligneBonus(stats, textes)`). La fenêtre ne
  fait plus que l'appeler.
- **Comment le penser** : c'est la séparation de la phase 3 (la logique d'un côté, l'affichage de l'autre), appliquée
  en petit. Avant d'écrire un calcul dans une classe d'interface, se demander : « comment je le testerai ? ».

### Le message dit vrai dans tous les cas

- **Pourquoi** : sous les statistiques, « gagnez une partie du jour pour jouer le bonus » s'affichait dès qu'aucun
  bonus n'était enregistré. C'était vrai au début, mais aussi juste après une victoire, avant la première réponse du
  bonus. Le joueur venait de gagner, et le jeu lui demandait de gagner.
- **Comment le faire** : énumérer les situations (pas de victoire ; une victoire, pas de bonus ; des bonus) et donner
  une phrase à chacune. Un test par situation.
- **Comment le penser** : une condition (`bonusJoues == 0`) regroupe souvent plusieurs situations différentes. Pour
  chaque message, se demander « dans quels cas exactement est-il affiché, et est-il vrai dans chacun ? ».

### Une condition qui ne pense qu'au cas ordinaire

- **Pourquoi** : `duJourFini()` demandait que la partie du jour soit celle **d'aujourd'hui**. C'est juste en partie
  libre après minuit : la partie d'hier n'a plus à être partagée. Mais le jeu laisse finir le bonus quand minuit
  passe en plein milieu (voulu). Une fois le bonus fini, le partage était grisé, et les statistiques ne montraient
  plus la partie qu'on venait de jouer.
- **Comment le faire** : la condition accepte aussi la partie d'hier **tant qu'elle est à l'écran**. Le compte à
  rebours montre alors 00:00:00 (la région suivante est déjà là). Une fois les résultats fermés, `rattraperMinuit`
  fait ce que minuit n'avait pas fait : passer à la nouvelle région. Vérifié avec une horloge qu'on avance à la main :
  `Clock` est une classe abstraite, une petite sous-classe dont `instant()` rend une variable suffit.
- **Comment le penser** : quand on ajoute une exception à une règle (« pas de changement en plein bonus »), chercher
  tout ce qui supposait la règle sans exception. Ici, tout ce qui comparait la date de la partie à celle du jour.

### Un seul programme à la fois : le verrou de fichier

- **Pourquoi** : chaque fenêtre garde l'historique en mémoire et réécrit tout le fichier à chaque essai. Avec deux
  jeux ouverts (un double-clic de trop), le dernier à enregistrer effaçait les parties jouées dans l'autre.
- **Comment le faire** : au lancement, `Verrou.prendre` ouvre `~/.francle/francle.lock` et demande au système un
  **verrou** (`FileChannel.tryLock`). Le second lancement le trouve pris : il le dit, et s'arrête sans rien créer.
  C'est le système qui tient le verrou, pas le contenu du fichier : si le jeu plante, le verrou est relâché avec lui.
  Vérifié avec deux programmes lancés en même temps. Le test JUnit, lui, tourne dans un seul programme, où Java
  signale un verrou déjà tenu par une exception (`OverlappingFileLockException`), traitée comme « pris ».
- **Comment le penser** : un fichier qui dit « je suis ouvert » ne s'efface pas tout seul après un plantage : le jeu
  refuserait ensuite de démarrer. Un verrou du système, si. Plus généralement : quand deux programmes partagent une
  ressource, se demander qui a le droit d'écrire, et ce qui se passe quand l'un s'arrête brutalement.

## Bilan de la Phase 15

- **Une PR**, quatre bugs trouvés en relisant le code et en regardant la fenêtre en images, chacun avec son test :
  le changement d'heure (`RegionDuJour.jusquAMinuit`), la phrase du bonus dans les statistiques
  (`FenetreStatistiques.ligneBonus`, clé `statistiques.bonus.aucun`), minuit pendant le bonus (`duJourFini`,
  `avantLaSuivante`, `rattraperMinuit`), deux jeux ouverts (`Verrou`, clé `dejaOuvert`).
- **457 tests** (445 avant). Vérifié en plus hors des tests : minuit en plein bonus, dans la vraie fenêtre, avec une
  horloge avancée à la main ; le verrou entre deux programmes.

## Phase 16 : l'esthétique de la fenêtre

### Regarder la fenêtre comme la voit le joueur

- **Pourquoi** : sur l'écran du développeur, tout semblait net. Sous Windows à 150 % (l'écran de l'utilisateur), un
  « point » de Swing fait 1,5 pixel, et les défauts n'apparaissent qu'à cette échelle.
- **Comment le faire** : le harnais de vérification dessine la fenêtre dans une image en mémoire, avec
  `g.scale(1.5, 1.5)` avant `paint` : exactement ce que fait Windows. On le lance pour chaque état (début, essais,
  défaite, bonus), dans les deux thèmes et les deux langues, puis on regarde les images. C'est en le faisant que deux
  bugs de cette phase ont été vus (le bouton « Valider » caché, le bouton par défaut perdu) : aucun test ne les
  attrapait.
- **Comment le penser** : un test vérifie ce qu'on a pensé à vérifier. Une image montre aussi le reste. Pour une
  interface, les deux se complètent.

### Réduire au dernier moment, à la vraie taille

- **Pourquoi** : la silhouette (440 pixels) était réduite d'avance à 220 points, puis agrandie à 330 pixels par
  Windows. Réduire puis agrandir, c'est perdre des détails, puis inventer des pixels : des bords en escalier.
- **Comment le faire** : `ImageNette` implémente `Icon` (une taille en points, et `paintIcon`). Elle garde l'image
  d'origine. Au dessin, l'échelle de la transformation du pinceau (`getTransform().getScaleX()`) donne la taille en
  pixels ; l'image est réduite une fois à cette taille (`SCALE_SMOOTH`, qui fait la moyenne des pixels), gardée, puis
  posée pixel pour pixel.
- **Comment le penser** : garder la source la plus riche le plus longtemps possible, et ne transformer qu'à la fin,
  quand on connaît la destination. C'est la même idée que les distances gardées en kilomètres et converties en miles
  seulement à l'affichage (phase 6).

### Dessiner plutôt que fournir un fichier

- **Pourquoi** : sans icône, Windows montre la tasse de café de Java. Une icône se fournit d'habitude en fichiers, une
  image par taille.
- **Comment le faire** : `IconeFenetre` dessine la France (les contours de la carte de fin) sur un carré arrondi, dans
  neuf tailles ; `setIconImages` les donne toutes, et Windows choisit. Les régions, remplies l'une après l'autre,
  laissaient entre elles une couture pâle (l'anticrénelage éclaircit le bord de chaque forme) : un trait fin de la
  même couleur la recouvre.
- **Comment le penser** : quand les données existent déjà (les contours), un dessin de quelques lignes vaut mieux
  qu'un fichier de plus à fabriquer et à tenir à jour.

### Une couleur, un sens, partout

- **Pourquoi** : la carte de fin colore les régions proposées du jaune pâle (loin) à l'orange foncé (proche). Le
  tableau disait la même chose en chiffres, sans couleur.
- **Comment le faire** : `CaseProximite`, un « renderer » de la JTable, peint une pastille de `CarteFin.degrade` sous
  le pourcentage (vert pour la réponse). Deux pièges : un renderer opaque peint son fond par-dessus tout (on redéfinit
  `isOpaque`), et le texte doit rester lisible sur toutes les couleurs (testé : écart de luminosité).
- **Comment le penser** : réutiliser la même fonction de couleur (et non recopier les valeurs) garantit que le tableau
  et la carte ne divergeront jamais. Un code couleur n'a de sens que s'il est le même partout.

### Le thème sombre : demander au moment de dessiner

- **Pourquoi** : les couleurs écrites dans le code ne suivent pas le thème. La carte de fin restait presque blanche
  sur une fenêtre sombre.
- **Comment le faire** : `Theme.sombre()` (`FlatLaf.isLafDark()`), demandé dans `paintComponent`. La carte des
  départements a deux palettes (`Palette`, un record : CLAIRE et SOMBRE). En sombre, le département à nommer devient
  plus clair que les autres, et non plus foncé : ce qui compte, c'est l'écart, testé dans les deux palettes.
- **Comment le penser** : ne pas retenir le thème dans un champ, mais le redemander à chaque dessin : un changement de
  thème se voit tout de suite, sans rien à tenir à jour. Et une règle visuelle (« se détache ») se teste comme un
  écart, pas comme une couleur précise.

### BorderLayout ne retient qu'un composant par place

- **Pourquoi** : en fin de partie, le champ vide disparaît et les boutons passent au milieu. Première version : mettre
  les boutons au CENTRE du `BorderLayout`. Ensuite, dans le bonus, le champ recouvrait « Valider ».
- **Comment le faire** : le harnais a affiché les positions (`getBounds`) : le champ gardait son ancienne largeur.
  `BorderLayout` garde **une** référence par place ; ajouter les boutons au centre avait remplacé celle du champ, qui
  n'était plus jamais placé. La ligne est maintenant refaite en entier (`removeAll`, puis les bons `add`).
- **Comment le penser** : un gestionnaire de disposition a son propre état, distinct de la liste des enfants du
  conteneur. Avant de déplacer un composant, se demander ce que le gestionnaire en retient.

### Retirer un bouton lui fait perdre son rôle

- **Pourquoi** : après ce changement, « Partie libre » n'était plus le bouton par défaut (Entrée ne le déclenchait
  plus, et il n'était plus coloré).
- **Comment le faire** : un bouton retiré de la fenêtre (`removeNotify`) cesse d'être le bouton par défaut de sa
  `JRootPane`. `montrerChamp` est donc appelé **avant** `setDefaultButton`.
- **Comment le penser** : en Swing, retirer puis remettre un composant n'est pas neutre (focus, bouton par défaut,
  bulles d'aide). Quand l'ordre de deux appels compte, l'écrire dans un commentaire.

### Une donnée propre à une langue

- **Pourquoi** : « La réponse était Grand Est » : en français, un nom de région prend un article au milieu d'une
  phrase (le Grand Est, l'Occitanie, les Hauts-de-France, Mayotte sans article). L'anglais n'en met pas.
- **Comment le faire** : un fichier à part, `articles_fr.properties`, et non une clé de plus dans les fichiers de
  textes (qui doivent avoir les mêmes clés dans les deux langues). `Textes.nomDansUnePhrase` le lit en français, et
  rend le nom seul en anglais. Un test, une fois par région, vérifie qu'aucune n'est oubliée et que chaque article
  finit bien par le nom de la région.
- **Comment le penser** : la traduction n'est pas toujours « la même phrase dans une autre langue ». Certaines langues
  ont des règles que d'autres n'ont pas (articles, genres, pluriels) : leur donnée va là où elle a un sens.

## Bilan de la Phase 16

- **Trois PR empilées** : 16.1 la silhouette nette et l'icône, 16.2 les couleurs (tableau, thème sombre), 16.3 les
  finitions (fin de partie, indices, articles), avec les docs.
- **Nouveau pour le joueur** : une silhouette nette à 150 %, une vraie icône, la proximité en couleur, un thème sombre
  qui n'éblouit plus, les indices à venir annoncés, « la réponse était le Grand Est ».
- **504 tests** (457 avant). Vérifié en images, à 150 %, dans les deux thèmes et les deux langues : début, essais,
  défaite, bonus, partie libre après une défaite. La fenêtre garde sa taille (466 × 635 points, sous les 650).

---

## Phase 17 : trois points d'interface

### Demander seulement quand il y a quelque chose à perdre

- **Pourquoi** : Ctrl+N remplaçait une partie libre commencée sans rien demander. Une partie libre n'est enregistrée
  nulle part : ses essais étaient perdus. Mais une question à chaque Ctrl+N deviendrait vite pénible, et le joueur
  apprendrait à répondre « Oui » sans lire : la question ne protégerait plus rien.
- **Comment le faire** : une condition à part, `libreAPerdre()` (une partie libre en cours avec au moins un essai, ou
  son bonus avec au moins une réponse), puis `quitterPartieLibre()`, qui ne pose la question (`confirmer`, comme pour
  l'abandon) que si elle est vraie. Les deux sont appelées au début de `jouerLibre()` et de `jouerDuJour()`. C'est
  en analysant le premier cas qu'on a trouvé le second : Ctrl+D perdait aussi la partie libre.
- **Comment le penser** : une confirmation coûte de l'attention au joueur. Elle ne vaut que si l'action est
  irréversible **et** que quelque chose serait perdu. Et quand on protège une action, se demander quelles autres
  actions ont le même effet : la protection va dans ce qu'elles ont en commun (ici, quitter la partie affichée).

### Séparer la condition de la question

- **Pourquoi** : la boîte de dialogue s'ouvrirait à l'écran pendant la vérification. Une condition sans affichage,
  elle, se vérifie sans rien ouvrir.
- **Comment le faire** : `libreAPerdre()` ne fait que calculer. La sonde de vérification l'interroge dans chaque
  situation (partie neuve, avec un essai, gagnée, bonus avec une réponse, finie, partie du jour). Ce qui reste à
  vérifier à la main, c'est seulement la boîte elle-même, déjà utilisée pour l'abandon.
- **Comment le penser** : c'est la séparation logique / affichage de la phase 3, à petite échelle. Ce qui décide se
  teste ; ce qui montre se regarde.

### Les suggestions disent la même chose que la liste

- **Pourquoi** : la liste des régions barrait les régions déjà proposées, mais les suggestions les proposaient encore.
  Deux vues de la même information, deux réponses différentes : le joueur choisit une suggestion, et le jeu la refuse.
- **Comment le faire** : `Partie.proposees()` (l'ensemble des régions jouées) sert maintenant à trois endroits : le
  refus dans `Partie.proposer`, la liste qui les barre, les suggestions qui les retirent. Pendant le bonus,
  `Bonus.repondus()` fait de même pour les départements. `Collectors.toUnmodifiableSet()` : l'interface lit l'ensemble,
  elle ne peut pas le modifier. Un test dans `PartieTest`.
- **Comment le penser** : quand deux endroits montrent la même règle, ils doivent la lire au même endroit. La question
  à se poser : « où d'autre cette information est-elle affichée, et dit-elle la même chose ? »

### Griser plutôt qu'ouvrir une fenêtre vide

- **Pourquoi** : pendant la question du numéro (outre-mer), « Liste » ouvrait la liste des régions, toute grisée : une
  fenêtre qui ne sert à rien, à fermer aussitôt.
- **Comment le faire** : `actualiserListe()` (l'ancien `nommerListe()`) règle à la fois le nom et l'état de l'action
  `liste`. Comme l'article du menu et le raccourci Ctrl+L partagent la même `Action`, la griser grise les deux.
  L'état était réglé à deux autres endroits (`montrerPartie`, la case du réglage) : ils passent maintenant par elle.
- **Comment le penser** : un état (actif ou grisé) calculé à un seul endroit, à partir de tout ce dont il dépend
  (réglage, bonus, question), ne peut pas se contredire. Trois endroits qui le règlent chacun à moitié finissent
  toujours par en oublier un.

## Bilan de la Phase 17

- **Une PR, trois commits**, un par point, avec les docs.
- **Nouveau pour le joueur** : une partie libre commencée ne se perd plus par mégarde (Ctrl+N ou Ctrl+D) ; les
  suggestions ne proposent plus ce qui a déjà été joué ; « Liste » est grisée quand elle n'a rien à montrer.
- **505 tests** (504 avant). Vérifié par une sonde (la fenêtre construite sans être affichée) : 23 situations, dans
  les deux langues et les deux époques, dont la Martinique (question du numéro) et l'Occitanie (choix sur la carte).

---

## Phase 18 : la passe de vérification

### Vérifier avant de corriger

- **Pourquoi** : sur sept points soupçonnés, trois étaient déjà bons et un n'avait pas de sens en Swing (la
  silhouette à la fin : la carte de France la remplace). Les corriger « par précaution » aurait ajouté du code pour
  rien, ou cassé ce qui marchait.
- **Comment le faire** : pour chaque point, une preuve : un `fichier:ligne` lu, un calcul (les proximités de toutes
  les paires de régions, avec `Partie.pourcentage`), ou le harnais qui pilote la vraie fenêtre. Le harnais vit hors
  du dépôt : une classe dans le package `fr.francle.ui` (pour appeler les méthodes de `Fenetre` par réflexion,
  `setAccessible(true)`), une horloge factice (`Clock`) et un dossier temporaire pour les sauvegardes. On le compile
  avec `javac -cp target/classes;…` et le classpath que donne `mvnw dependency:build-classpath`.
- **Comment le penser** : un constat se prouve avant de devenir une tâche. La question : « qu'est-ce qui me montre
  que c'est faux, ici, dans ce jeu, et pas dans un autre (la version web, un souvenir) ? »

### Une fenêtre modale n'arrête pas le temps

- **Pourquoi** : la question « Abandonner ? » est modale : `showOptionDialog` ne rend la main qu'une fois fermée.
  Mais pendant ce temps, Swing continue de traiter les événements, minuteries comprises. À minuit, `aMinuit` passait
  à la partie du nouveau jour sous la question ; « Oui » abandonnait alors cette nouvelle partie, sans un seul essai,
  et celle de la veille restait en cours. Le harnais l'a montré : `partie du nouveau jour : ABANDONNEE, 0 essai(s)`.
- **Comment le faire** : retenir ce qu'on vise **avant** la question (`Partie visee = partie;`), et vérifier
  **après** que c'est toujours lui (`partie != visee` : on ne fait rien). Même garde pour un clic dans une liste
  (régions ou départements), et `montrerStatistiques` arrête la minuterie des résultats en attente : sinon elle
  sonnait pendant que « Résultats » était ouvert, et une seconde fenêtre s'empilait sur la première.
- **Comment le penser** : tout ce qui attend (une question, une liste, une minuterie, un `invokeLater`) laisse le
  monde changer entre le moment où l'on décide et celui où l'on agit. Après chaque attente, se demander : « est-ce
  que ce que j'ai lu avant est encore vrai ? » Une référence comparée avec `!=` (le même objet ?) suffit souvent.

### Une commande grisée dit pourquoi

- **Pourquoi** : une commande grisée sans explication laisse le joueur chercher. « Liste des régions » se grise pour
  deux raisons très différentes : un réglage qu'il peut changer, ou une question qui n'a pas de liste.
- **Comment le faire** : la bulle d'aide d'une `Action`, c'est sa valeur `Action.SHORT_DESCRIPTION` : le bouton et
  l'article de menu qui partagent l'action la reprennent, et la suivent quand elle change. Une seule méthode,
  `activer(action, active, raison)`, règle l'état et la bulle ensemble : grisée, la raison ; active, rien (le nom dit
  déjà ce que fait la commande). La raison de la liste est choisie par `Textes.listeGrisee`, testée sans fenêtre.
  Swing montre bien la bulle d'un article grisé (vérifié en survolant le menu avec un `Robot`).
- **Comment le penser** : l'état et son explication sont une seule information. Les régler au même endroit
  empêche qu'une commande soit grisée avec la bulle d'une autre raison, ou d'une autre langue (`appliquerLangue`
  les recalcule).

### Rendre lisible ce qu'on dessine à la main

- **Pourquoi** : les barres de la répartition sont des rectangles peints dans `paintComponent`. Pour un lecteur
  d'écran, il n'y a rien : un `JComponent` « nu » n'a même pas de contexte accessible (`getAccessibleContext()`
  renvoie `null`). Les `JLabel` et `JButton`, eux, en ont un tout fait.
- **Comment le faire** : redéfinir `getAccessibleContext()` pour créer, à la première demande, un
  `AccessibleJComponent` (une classe interne de `JComponent`, faite pour ça) avec le rôle `LABEL`. Puis lui donner un
  nom (le titre du cadre) et une description (`FenetreStatistiques.description` : « 2 essais : 5 victoires (la partie
  du jour). »). Le pluriel est une phrase par cas dans les fichiers de textes, comme pour `apresEssai`.
- **Comment le penser** : tout ce qu'on dessine soi-même, on doit aussi le dire soi-même. La question à se poser
  devant un `paintComponent` : « si je ne voyais pas l'écran, qu'est-ce que j'apprendrais ici ? »

## Bilan de la Phase 18

- **Une PR, trois commits** (18.1, 18.2, 18.3), puis les docs.
- **Nouveau pour le joueur** : minuit ne touche plus une question ou une liste ouverte ; les résultats d'une partie
  libre se rouvrent ; les commandes grisées disent pourquoi ; la répartition se lit avec un lecteur d'écran.
- **508 tests** (505 avant). Vérifié au harnais : l'abandon à minuit, une seule fenêtre de statistiques, le bouton
  « Résultats » d'une partie libre (qui rouvre bien sa fenêtre), les bulles dans le menu, la ligne des boutons de fin
  en français et en anglais (258 points sur 420).

---

## Phase 19 : la carte de fin après le bonus

### Un écran sans chemin pour y revenir

- **Pourquoi** : en partie libre gagnée, la carte de fin était affichée puis remplacée par le bonus dans le même
  clic : le joueur ne la voyait jamais. Le bonus fini, aucune commande n'y ramenait. La partie du jour n'avait pas ce
  défaut, mais par chance : Ctrl+D la réaffiche, et passe donc par la carte de fin.
- **Comment le faire** : dresser la carte des écrans (silhouette, carte de fin, carte des départements) et, pour
  chacun, les commandes qui y mènent. Il manquait une flèche : bonus fini → carte de fin. Le bouton « Carte »
  (`montrerCarteDeFin`) l'ajoute, en réutilisant ce qui existe : `quitterBonus()` puis `terminer()`. La flèche
  inverse existait déjà (`jouerBonus` sait montrer un bonus fini) : il suffisait de laisser « Bonus » visible
  (`bonusGagne()` au lieu de `bonusAJouer()`).
- **Comment le penser** : un écran qu'on peut quitter doit pouvoir se retrouver, surtout s'il contient le résultat.
  La question à se poser : « depuis chaque écran, comment revient-on à chacun des autres ? » Un chemin qui n'existe
  que par un détour (Ctrl+D pour la partie du jour) cache souvent un trou dans l'autre mode.

### Ne pas annuler ce qu'on attendait

- **Pourquoi** : `quitterBonus()` arrête la minuterie des résultats, parce qu'en temps normal on quitte le bonus pour
  une autre partie. Ici, on reste dans la même : cliquer « Carte » dans les 1,5 s après la dernière réponse aurait
  fait disparaître les résultats, sans raison.
- **Comment le faire** : regarder l'état de la minuterie **avant** de l'arrêter (`avantResultats.isRunning()`), puis,
  la carte affichée, ouvrir les résultats tout de suite (`resultatsEnFin()`).
- **Comment le penser** : quand on réutilise une méthode, relire ses effets de bord avec le nouveau contexte. Ce qui
  était juste pour « je pars ailleurs » ne l'est plus forcément pour « je reste, mais je regarde autre chose ».

## Bilan de la Phase 19

- **Une PR** : le code et « Comment jouer », puis les docs.
- **Nouveau pour le joueur** : « Carte » sous le bonus fini, « Bonus » sous la carte de fin, dans les deux modes.
- **508 tests**, sans nouveau : la logique est dans `Fenetre`, que les tests ne peuvent pas charger sans écran
  (`HeadlessException` à l'initialisation de sa constante `RACCOURCI`). Vérifié au harnais : partie libre gagnée
  avec bonus joué jusqu'au bout, « Carte » avec et sans résultats en attente, « Bonus » pour revenir, partie
  abandonnée (ni l'un ni l'autre), partie du jour au bonus passé, en français et en anglais.

## Phase 20 : les corrections de la passe du 9 novembre

### Une même perte, plusieurs portes

- **Pourquoi** : « Abandonner » demandait une confirmation, « Passer » non. Pourtant, après une réponse, passer le
  bonus le fige pour de bon, comme un abandon. Et le bouton n'était pas le seul chemin : Ctrl+D et Ctrl+N, en plein
  bonus du jour, le passaient aussi, sans rien demander. `libreAPerdre` ne protégeait que les parties libres.
- **Comment le faire** : nommer une fois la condition de la perte (`Bonus.aPerdre()` : en cours, avec au moins une
  réponse), puis chercher **tous** les chemins qui y mènent. Ici, tout ce qui appelle `quitterBonus()` : `passerBonus`,
  `jouerDuJour`, `jouerLibre` (par `montrerPartie`). Chacun pose la question, ou ne fait rien quand il n'y a rien à
  faire (Ctrl+D déjà dans le bonus du jour, comme Ctrl+B).
- **Comment le penser** : on protège une **conséquence**, pas un bouton. La question à se poser : « où, dans le code,
  cette perte se produit-elle vraiment ? », puis remonter vers chaque commande qui y arrive.

### Un message qui ne dure qu'un temps

- **Pourquoi** : « Résultat copié… » remplaçait le message de fin pour de bon. Et un second clic réécrivait le même
  texte : rien ne bougeait, le joueur ne savait pas si la copie avait marché.
- **Comment le faire** : une minuterie (`apresPartage`, 3 s, relancée à chaque clic) remet le message du jeu. Ce
  message est **recalculé** (`messageDuJeu()`), pas mémorisé, car la langue a pu changer entre-temps. Et il ne revient
  que si le message affiché est encore celui du partage : un refus de saisie écrit pendant le délai reste à l'écran
  (vu au harnais). Au second clic, le message s'efface 150 ms avant d'être réécrit : un `invokeLater` aurait été trop
  court pour se voir.
- **Comment le penser** : un message temporaire doit savoir s'il est encore à l'écran avant de s'effacer. Sinon, il
  efface ce que quelqu'un d'autre a écrit après lui.

### Mesurer un contraste plutôt que l'estimer

- **Pourquoi** : les tests comparaient des sommes de composantes (rouge + vert + bleu). L'œil ne les voit pas toutes
  pareil : le vert compte dix fois plus que le bleu. Ces sommes ne garantissaient donc pas le 3:1 demandé pour un
  repère. Le focus de la carte du bonus, lui, faisait 1,06:1 en sombre : invisible.
- **Comment le faire** : la formule des règles d'accessibilité (WCAG 2), dans une petite classe, `Contraste` : la
  luminance relative (composantes linéarisées, pesées 0,2126 / 0,7152 / 0,0722), puis le rapport (L1 + 0,05) / (L2 +
  0,05). Un anneau double (foncé large, blanc fin) : quelle que soit la couleur dessous, l'un des deux tranche. Le test
  vérifie chaque couleur de la carte dans les deux thèmes (4,56:1 au pire).
- **Comment le penser** : une couleur « qui se voit bien » sur son écran n'est pas une preuve. En remplaçant les sommes
  par la vraie mesure, un défaut de plus est apparu : le blanc sur le vert des pastilles ne fait que 3,37:1 (noté pour
  plus tard dans la feuille de route).

## Bilan de la Phase 20

- **Une PR**, un commit par point, puis les docs.
- **Nouveau pour le joueur** : une question avant de passer un bonus commencé (et avant Ctrl+N en plein bonus du jour) ;
  Ctrl+D ne passe plus le bonus du jour ; le message du partage revient au message du jeu après 3 s ; un focus visible
  sur la carte du bonus ; l'exemple de « Comment jouer » en miles quand le tableau l'est ; une taille minimale de la
  fenêtre (sa taille d'ouverture).
- **513 tests** (508 avant) : `Bonus.aPerdre`, l'anneau du focus, `Contraste` (deux), l'exemple dans les deux unités.
  Vérifié au harnais : « Passer » sans réponse (pas de question), après une réponse (« Non » ne change rien, « Oui » le
  passe), Ctrl+D (rien) et Ctrl+N (la question) en plein bonus du jour ; deux partages à 1 s d'écart (le message
  s'efface puis revient, le message de fin est de retour 3 s après le second) ; un refus pendant le délai (il reste) ;
  l'anneau en images, dans les deux thèmes ; l'aide en anglais (« 156 mi ») ; la fenêtre réduite à 300 × 300 (elle
  reste à 448 × 635), puis agrandie.

---

## Phase 21 : la dernière passe

### Unicode a plus d'une espace

- **Pourquoi** : un nom collé depuis une page web n'était pas reconnu. Il portait une espace insécable ou un tiret
  insécable, invisibles à l'écran, que `\s` et `\p{Punct}` ignorent : en Java, ces classes ne connaissent que l'ASCII.
  `String.strip()` non plus ne retire pas l'espace insécable.
- **Comment le faire** : les catégories Unicode. `\p{Z}` : toutes les espaces ; `\p{P}` : toute la ponctuation ;
  `\p{Pd}` : tous les tirets. Pour un caractère qui n'est pas classé où on l'attend (ʼ, U+02BC, est une « lettre »),
  l'ajouter à la main. Dans un test, `\u00A0` dans une chaîne Java donne le caractère lui-même.
- **Comment le penser** : une saisie ne vient pas toujours du clavier. Penser au copier-coller, et tester avec les
  caractères qu'on ne voit pas.

### Un clic, c'est un appui et un relâchement au même endroit

- **Pourquoi** : la liste des suggestions écoutait `mouseClicked`. Si la souris bouge d'un pixel entre l'appui et le
  relâchement, Swing n'envoie pas de clic : le choix semblait perdu. La carte du bonus avait déjà eu ce défaut.
- **Comment le faire** : `mousePressed` pour une liste ou une carte, où il n'y a rien à annuler en glissant hors de
  l'élément. Le test n'envoie que l'appui : il échoue sur l'ancien code, ce qui prouve qu'il mesure le bon défaut.
- **Comment le penser** : une correction faite à un endroit (phase 9) vaut d'être cherchée ailleurs. Un `grep` de
  `mouseClicked` l'aurait trouvée.

### Ne pas dire une chose par la couleur seule

- **Pourquoi** : sur la carte du bonus, vert et rouge avaient presque la même luminance (1,54:1). Un daltonien les
  confond.
- **Comment le faire** : un second signal, qui ne dépend pas de la couleur : des rayures sur les ratés. Dessinées sur la
  forme déjà transformée, dans un `clip`, pour que leur écart reste le même en pixels à toutes les échelles. Le test
  dessine le composant dans une `BufferedImage` et lit les pixels.
- **Comment le penser** : mesurer la luminance de deux couleurs qui doivent se distinguer. Si le rapport est faible,
  la couleur ne suffit pas : ajouter une forme, un motif ou un mot.

## Bilan de la Phase 21

- **Une PR**, un point par commit, puis les docs.
- **Nouveau pour le joueur** : un nom collé depuis une page web est reconnu ; un clic sur une suggestion n'est plus
  perdu ; « 100 % » se lit sur la pastille verte ; les nombres des barres des statistiques et les bords des
  départements se voient mieux ; les départements ratés sont rayés ; « Cliquez d'abord sur la carte ».
- **524 tests** (513 avant) : six saisies collées, deux numéros, le clic sur une suggestion, les rayures, les bords,
  le gris des barres. Vérifié en images : la carte du bonus et le tableau, dans les deux thèmes.

---

## Aide-mémoire


### Raccourcis IntelliJ

| Raccourci | Action |
|---|---|
| `Ctrl+Shift+F` | Chercher un texte dans tout le projet |
| `Alt+F7` | *Find Usages* : qui appelle cette méthode ? |
| `Shift+F6` | *Rename* : renommer partout d'un coup |
| `Ctrl+N` | Ouvrir une classe par son nom |
| `Ctrl+Alt+M` | *Extract Method* : transformer une sélection en méthode |
| `Alt+Suppr` | *Safe Delete* : supprimer, sauf si c'est encore utilisé |
| `F6` | *Move* : déplacer une méthode `static` vers une autre classe |
| `Ctrl+Alt+O` | *Optimize Imports* : retirer les imports inutiles |
| `Ctrl+Shift+F10` | Lancer le test (ou la classe) sous le curseur |
| Icône 🐞 | Lancer en *Debug* (avec points d'arrêt) |

### Commandes Git

| Commande | Usage |
|---|---|
| `git switch -c nom` | Créer une branche et s'y placer |
| `git mv ancien nouveau` | Renommer en gardant l'historique |
| `git log --oneline main..HEAD` | Les commits de ma branche absents de `main` |
| `git diff --stat` | Résumé des fichiers modifiés |
| `git rev-parse A^{tree} B^{tree}` | Comparer l'état exact des fichiers de deux versions |
| `git branch -d` / `-D` | Supprimer une branche (avec / sans vérification de fusion) |
| `git push origin --delete nom` | Supprimer une branche sur GitHub |
| `git fetch --prune` | Oublier en local les branches supprimées sur GitHub |
| `git tag -a nom -m "…"` | Poser une étiquette annotée |
| `git reflog` | Retrouver un commit « perdu » |

### Compilateur

| Commande | Usage |
|---|---|
| `javac -encoding UTF-8 -d out main.java` | Compiler dans `out/` |
| `javac -Xlint:all …` | Afficher tous les avertissements |
| `java -cp out main` | Lancer le programme |
| `java --patch-module java.desktop=dossier …` | Remplacer des classes du JDK par des doublures (tests) |

### Maven

| Commande | Usage |
|---|---|
| `.\mvnw.cmd test` | Compiler et lancer les tests |
| `.\mvnw.cmd package` | Compiler, tester et produire `target/francle.jar` |
| `java -jar target/francle.jar` | Lancer le jeu empaqueté |
| `.\mvnw.cmd clean` | Supprimer `target/` |
| `.\mvnw.cmd "-Dtest=PartieTest" test` | Lancer une seule classe de tests |
| `.\mvnw.cmd dependency:build-classpath "-Dmdep.outputFile=cp.txt"` | Écrire le classpath des dépendances (pour compiler un harnais avec `javac`) |

Sous PowerShell, le `.\` est obligatoire : par sécurité, PowerShell ne lance jamais un programme du dossier
courant sans qu'on le désigne explicitement (sinon un faux `notepad.cmd` déposé dans un dossier serait lancé à la
place du vrai). Les guillemets autour de `-Dtest=…` évitent que PowerShell découpe l'argument.
Sous Git Bash, macOS ou Linux : `./mvnw test`.

### Images (Python)

| Commande | Usage |
|---|---|
| `pip install matplotlib pillow` | Installer ce dont le script a besoin (une fois) |
| `python outils/generer_images.py <dossier des contours> src/main/resources` | Régénérer silhouettes, contours des départements et carte de France (une douzaine de minutes) |

Les contours (fichiers GeoJSON) se téléchargent depuis le dépôt indiqué en tête du script.
