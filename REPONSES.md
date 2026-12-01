# Réponses — TP JDBC IsepCash

## Partie 1 — Projet Maven

### 1. À quoi servent `groupId`, `artifactId` et `version` ?

Ce sont les **coordonnées** du projet : elles l'identifient de façon unique, comme une adresse.

| Élément | Rôle | Dans notre projet |
|---|---|---|
| `groupId` | le nom de l'organisation, écrit comme un nom de domaine à l'envers | `sn.isep.dbe` |
| `artifactId` | le nom du logiciel | `isepcash-jdbc` |
| `version` | l'étape de son évolution | `1.0-SNAPSHOT` |

> `SNAPSHOT` veut dire que la version est en cours de développement.

### 2. Où Maven a-t-il rangé le fichier `mysql-connector-j-9.1.0.jar` ?

Dans le dépôt local de Maven, le dossier `.m2` de mon dossier utilisateur :

```text
C:\Users\7MAKSACOD PC\.m2\repository\com\mysql\mysql-connector-j\9.1.0\mysql-connector-j-9.1.0.jar
```

Maven télécharge une bibliothèque une seule fois et la garde ici pour tous mes projets.

### 3. `mvn dependency:tree` : quelle dépendance apparaît sans que je l'aie écrite ? Pourquoi ?

```text
[INFO] sn.isep.dbe:isepcash-jdbc:jar:1.0-SNAPSHOT
[INFO] \- com.mysql:mysql-connector-j:jar:9.1.0:compile
[INFO]    \- com.google.protobuf:protobuf-java:jar:4.26.1:compile
```

C'est `protobuf-java`. C'est une **dépendance transitive** : dans le `pom.xml`, j'ai seulement demandé le pilote MySQL, mais ce pilote a lui-même besoin de protobuf pour fonctionner. Maven le télécharge donc automatiquement.

### 4. Que contient `target` après `mvn compile` ? Pourquoi ne pas le pousser ?

Après `mvn compile`, Maven range dans `target` le résultat de la compilation : les fichiers `.class` et d'autres dossiers générés.

On ne le pousse pas sur GitHub car :
- il est recréé à chaque compilation : chacun peut le régénérer avec `mvn compile` ;
- il change à chaque fois, ce qui crée des conflits quand on travaille en équipe.

Je l'ai exclu dans le `.gitignore` :

```text
target/
```

## Partie 2 — Connexion

### 5. Mauvais mot de passe : message de l'exception

```text
Exception in thread "main" java.sql.SQLException: Access denied for user 'root'@'localhost' (using password: YES)
```

Le serveur MySQL répond, mais il refuse l'accès car le mot de passe est faux.

### 6. Que se passe-t-il si on retire `mysql-connector-j` du `pom.xml` ?

```text
java.sql.SQLException: No suitable driver found for jdbc:mysql://localhost:3306/isepcash?allowPublicKeyRetrieval=true&useSSL=false
```

Le programme compile quand même, car `Connection` et `DriverManager` viennent de Java (`java.sql`). Mais à l'exécution, `DriverManager` ne trouve aucun pilote capable de comprendre une adresse `jdbc:mysql://`. Sans le pilote MySQL, Java ne sait pas parler à MySQL.

### 7. Pourquoi ne jamais pousser un vrai mot de passe dans `db.properties` ?

Le mot de passe ne doit jamais être public : une personne mal intentionnée qui le voit sur GitHub pourrait accéder à notre base de données, lire, modifier ou supprimer les données. Même si on le retire ensuite, il reste visible dans l'historique Git.

## Partie 3 — CREATE TABLE

### 8. Pourquoi commencer par `DROP TABLE IF EXISTS` ?

Au deuxième lancement, la table `compte` existe déjà. Sans le `DROP`, le `CREATE TABLE` plante avec l'erreur « Table 'compte' already exists ». Le `DROP` repart d'une table vide à chaque lancement. `IF EXISTS` évite une erreur au tout premier lancement, quand la table n'existe pas encore.

### 9. Pourquoi `colonnes()` utilise `executeQuery` et pas `executeUpdate` ?

`SHOW COLUMNS` lit des informations sans rien modifier, et renvoie des **lignes**. `executeQuery` renvoie ces lignes dans un `ResultSet`, qu'on parcourt avec `rs.next()`. `executeUpdate` renvoie seulement un nombre: on ne pourrait pas lire les colonnes.

## Partie 4 — INSERT

### 10. Que se passe-t-il pour le doublon ?

```text
java.sql.SQLIntegrityConstraintViolationException: Duplicate entry '771234567' for key 'compte.PRIMARY'
```

Le numéro `771234567` existe déjà. Comme `numero` est la **clé primaire**, il doit être unique : MySQL refuse l'insertion et le programme s'arrête.

### 11. Ajouter le titulaire `Ndeye N'Diaye`

```text
java.sql.SQLSyntaxErrorException: You have an error in your SQL syntax; check the manual that corresponds to your MySQL server version for the right syntax to use near 'Diaye', 'STD', 0)' at line 1
```


L'apostrophe de `N'Diaye` ferme la chaîne SQL trop tôt : MySQL lit `'Ndeye N'`, puis tombe sur `Diaye'`, qu'il ne comprend pas. La requête est cassée. C'est aussi une faille, l'**injection SQL**. Les requêtes préparées du prochain TP règlent ce problème.

## Partie 5 — SELECT

### 12. Que se passe-t-il si on appelle `rs.getString("numero")` sans `rs.next()` ?

Le curseur du `ResultSet` est placé **avant** la première ligne. Il n'y a donc aucune ligne à lire : Java lance une `SQLException` (« Before start of result set »). Il faut toujours appeler `rs.next()` d'abord.

### 13. Dans `trouver`, pourquoi un `if (rs.next())` suffit, sans `while` ?

On cherche par `numero`, qui est la **clé primaire** : il y a au plus **une** ligne. Pas besoin de boucle : si `rs.next()` renvoie `true`, on lit le compte ; sinon, il n'existe pas et on renvoie `null`.

### 14. Pourquoi faire la somme en SQL (`SUM`) plutôt qu'en Java ?

Avec `SUM`, MySQL fait le calcul lui-même et envoie seulement **une ligne par type**. En Java, il faudrait charger **tous** les comptes, les transférer, puis les additionner : c'est plus lent et ça prend plus de mémoire, surtout avec des milliers de comptes. La base de données est faite pour ce genre de calcul.

## Partie 6 — UPDATE

### 15. Pourquoi écrire `solde = solde + 50000` plutôt que lire, ajouter en Java, puis écrire ?

Avec `solde = solde + 50000`, MySQL fait la lecture et l'ajout **en une seule requête**, au même moment. Si on lit le solde en Java, qu'on ajoute, puis qu'on réécrit, il faut deux requêtes : entre les deux, quelqu'un d'autre peut modifier le solde (un autre dépôt par exemple), et son changement serait écrasé. On perdrait de l'argent. C'est aussi plus court et plus rapide.

### 16. Qu'aurait fait `bonusParType` sans le `WHERE` ?

Sans `WHERE type = 'PRM'`, le bonus aurait été ajouté à **tous** les comptes, pas seulement aux PRM. On l'aurait remarqué dans la valeur renvoyée : `executeUpdate` aurait renvoyé **5** (toutes les lignes de la table) au lieu de **2** (les deux comptes PRM).

## Partie 7 — DELETE

### 17. Différence entre `DELETE FROM compte`, `TRUNCATE TABLE compte` et `DROP TABLE compte` ?

| Commande | Ce qu'elle fait | La table reste ? |
|---|---|---|
| `DELETE FROM compte` | supprime les lignes une par une (on peut ajouter un `WHERE` pour en choisir certaines) | oui |
| `TRUNCATE TABLE compte` | vide **toute** la table d'un coup, plus rapide, sans `WHERE` possible | oui, vide |
| `DROP TABLE compte` | supprime la table entière : les lignes **et** sa structure (les colonnes) | non |

### 18. Avant un `DELETE` avec un `WHERE` compliqué, quelle requête prudente exécuter d'abord ?

Un `SELECT` avec **le même `WHERE`** :

```sql
SELECT * FROM compte WHERE solde = 0;
```

On voit ainsi exactement quelles lignes seront supprimées. Si le résultat est correct, on remplace `SELECT *` par `DELETE`.
