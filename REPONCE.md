## 1. À quoi servent `groupId`, `artifactId` et `version` ?

Ce sont les **coordonnées** qui identifient un projet de façon unique (comme une adresse) :

| Élément | Rôle | Dans notre projet |
|---|---|---|
| `groupId` | le nom de l'entreprise ou de l'organisation, souvent écrit comme un nom de domaine **à l'envers** | `sn.isep.dbe` |
| `artifactId` | le nom du logiciel | `isepcash-jdbc` |
| `version` | l'étape de son évolution (ici une seule version) | `1.0-SNAPSHOT` |

> `SNAPSHOT` signifie que la version est **en cours de développement** (pas encore finale).

---

## 3. Lancez `mvn dependency:tree`. Quelle dépendance apparaît sans que vous l'ayez écrite ? Pourquoi est-elle là ?

**Résultat :**

```text
[INFO] sn.isep.dbe:isepcash-jdbc:jar:1.0-SNAPSHOT
[INFO] \- com.mysql:mysql-connector-j:jar:9.1.0:compile
[INFO]    \- com.google.protobuf:protobuf-java:jar:4.26.
```

**Explication :**

La dépendance `protobuf-java` apparaît alors qu'on ne l'a pas écrite : c'est une **dépendance transitive**.

- Dans notre `pom.xml`, on a seulement demandé `mysql-connector-j` (le pilote MySQL).
- Mais ce pilote a lui-même besoin de `protobuf` pour fonctionner.
- Maven le **télécharge donc automatiquement**.

```text
notre projet ──► mysql-connector-j ──► protobuf-java
   (on l'a demandé)        (Maven l'ajoute tout seul)
```
## 4. Que contient le dossier target après mvn compile ? Pourquoi ne faut-il pas le pousser sur GitHub ? Créez le fichier .gitignore qui l'exclut.

Apres avoir executer `mvn compile` notre programme a compile et a generer des classes qui sont enregistrer dans **target**, donc cette derniere contient les points classe et dautre dossier qui nous sont propres. On ne doit pas pousser les puis .class car il peuveut creer des conflit ou erreur sur github si nous travaillons en equipe donc , je l'est mis dans le .gitignore (**\targer**) pour eviter tout conflit.