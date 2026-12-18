# Site du projet

Le site de présentation du projet, sous WordPress. Il réunit nos rendus (rapports, présentations, fiches, vidéos) et sert aux dépôts jusqu'à la fin du projet.

![Charte graphique](charte/planche.png)

## Lancer le site en local

Il faut Docker. Depuis ce dossier `cms/` :

```bash
docker compose up -d
docker compose run --rm wpcli bash scripts/installer.sh
```

La première commande lance WordPress et sa base de données. La seconde, à faire une seule fois, installe WordPress puis le contenu de départ : les pages, les médias et les premiers dépôts.

- Site : http://localhost:8080
- Administration : http://localhost:8080/wp-admin (identifiant `admin`, mot de passe `admin`, à changer)

Pour tout arrêter : `docker compose down`. Pour repartir de zéro : `docker compose down -v`.

## Ce que contient ce dossier

| Dossier | Rôle |
|---|---|
| `wp-content/themes/observabilite/` | Le thème : mise en page, couleurs, typographie, compositions de blocs |
| `wp-content/plugins/observabilite-depots/` | L'extension « Dépôts » : un type de contenu pour nos rendus, avec un fichier ou un lien |
| `content/` | Le contenu de départ des pages, au format blocs WordPress |
| `media/` | Les images et les PDF importés au départ |
| `scripts/` | L'installation (`installer.sh`) et le contenu de départ (`installer.php`) |
| `charte/` | La charte graphique et la marque |

Le thème et l'extension sont montés directement dans le conteneur : une modification dans ces dossiers se voit tout de suite sur le site.

## Ajouter un dépôt

Dans l'administration, menu **Dépôts > Ajouter** :

1. un titre et deux ou trois phrases de description ;
2. un **extrait** (une phrase), affiché dans la liste des dépôts ;
3. le **type** (Rapport, Présentation, Fiche, Vidéo, Ressource technique) ;
4. dans le panneau **Fichier du dépôt**, à droite : le fichier (PDF de préférence), ou un lien pour une vidéo ; et la période, par exemple « Semaine 6 ».

Le dépôt apparaît alors sur la page Dépôts et dans les derniers rendus de l'accueil.

## Modifier les pages

Les pages se modifient normalement dans l'éditeur de WordPress. Le thème propose ses propres compositions (catégorie **Observabilité** dans l'outil d'insertion) : la liste des dépôts, la trace d'exemple, et des styles de blocs comme *Surtitre*, *Chapô*, *Carte*, *Encadré* ou *Capture d'écran*.

Attention : relancer `scripts/installer.sh` remet les pages à leur contenu de départ.

## Mettre le site en ligne

Sur un serveur avec PHP 8.1 ou plus et MySQL ou MariaDB (un serveur de l'IUT par exemple) :

1. installer WordPress normalement ;
2. copier `wp-content/themes/observabilite` et `wp-content/plugins/observabilite-depots` dans le `wp-content` du serveur ;
3. activer le thème et l'extension ;
4. si WP-CLI est disponible sur le serveur, copier aussi `content/`, `media/` et `scripts/`, puis lancer `wp eval-file scripts/installer.php` pour retrouver le contenu de départ.

Le site fonctionne aussi dans un sous-dossier (par exemple `https://serveur/~login/projet/`).
