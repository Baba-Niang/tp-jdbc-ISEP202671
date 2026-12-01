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

```text ```
[INFO] sn.isep.dbe:isepcash-jdbc:jar:1.0-SNAPSHOT
[INFO] \- com.mysql:mysql-connector-j:jar:9.1.0:compile
[INFO]    \- com.google.protobuf:protobuf-java:jar:4.26.

On ici une dependance transitive cest a dire que nous avons dit dans notre pom.xml que nous voullons myql mais catte derniere a aussi besoin de protobuf pour sont fonctionnement donc ille telecharge automatiquement.

## 4. Que contient le dossier target après mvn compile ? Pourquoi ne faut-il pas le pousser sur GitHub ? Créez le fichier .gitignore qui l'exclut.

Apres avoir executer `mvn compile` notre programme a compile et a generer des classes qui sont enregistrer dans **target**, donc cette derniere contient les points classe et dautre dossier qui nous sont propres. On ne doit pas pousser les puis .class car il peuveut creer des conflit ou erreur sur github si nous travaillons en equipe donc , je l'est mis dans le .gitignore (**\targer**) pour eviter tout conflit.
