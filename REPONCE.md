1. À quoi servent groupId , artifactId et version ?
Ce sont des coordonnes qui identifie un projet :
groupeId c'est le nom de l'entreprise ou de l'organisation ecrit ou parfois comme une sorte de nom de domaine,
artifactId c'est le nom du logiciel,
version cest les etapes de sont evolution (on a donne une seulement ici).

3. Lancez mvn dependency:tree . Quelle dépendance apparaît sans que vous l'ayez écrite ? Pourquoi est-elle là ?
le resultat :
[INFO] sn.isep.dbe:isepcash-jdbc:jar:1.0-SNAPSHOT
[INFO] \- com.mysql:mysql-connector-j:jar:9.1.0:compile
[INFO]    \- com.google.protobuf:protobuf-java:jar:4.26.

On ici une dependance transitive cest a dire que nous avons dit dans notre pom.xml que nous voullons myql mais catte derniere a aussi besoin de protobuf pour sont fonctionnement donc ille telecharge automatiquement.