# Chatop:

## Description du projet:

Chatop est une application de location immobilière permettant aux utilisateurs de :

- Créer un compte et s'authentifier de manière sécurisée.
- Consulter la liste des biens disponibles à la location.
- Voir les détails d'un bien (photos, description, prix, surface).
- Contacter le propriétaire via un système de messagerie.
- Publier ses propres annonces de location.

## Stack technique:

- Angular 20
- node 22
- Java 21
- Spring Boot
- Base de données MySQL

## Démarrer le projet:

- cloner le Backend: 
git clone https://github.com/HassanCHKIRROU/modeliser-et-implementer-le-backend-en-utilisant-du-code-Java-maintenanble.git

- cloner le Frontend:
git clone https://github.com/OpenClassrooms-Student-Center/Mod-lisez-et-impl-mentez-le-back-end-en-utilisant-du-code-Java-maintenable.git
 
### Démarrer le front-end:

Ouvrir un terminal dans le dossier du projet

- Installer les dépendences:
npm install

- Lancer le front-end:
ng serve ou npm start

### Démarrer le back-end:

- cloner le dépot:
git clone .......

## Configurer la base de données:

1- Démarrer MySQL:
- sous Windows:  net start MySQL80
- sous Linux /Mac:  sudo systemctl start mysql

2- Se connecter à MySQL:
mysql -u root -p

3- Créer la base de données (sql):

 CREATE DATABASE IF NOT EXISTS chatop_db;

4- Créer un utilisateur dédié (sql):

 CREATE USER 'chatop_user'@'localhost' IDENTIFIED BY 'TonMotDePasse';

 GRANT ALL PRIVILEGES ON chatop_db.* TO 'chatop_user'@'localhost';

 FLUSH PRIVILEGES;


Important: Remplace 'TonMotDEPasse' par un mot de passe sécurisé!

5- Vérifier la création de la base de données(sql):

 SHOW DATABASES;

 USE chatop_db;

 SHOW TABLES;  


6- Configurer les variables d'environnement(properties):

 DB_URL=jdbc:mysql://localhost:3306/chatop_db?useSSL=false&allowPublicKeyRetrieval=true

 DB_USER=chatop_user

 DB_PASSWORD=TonMotDePasse



### Lancer le backend:
1- Avec maven:
mvn clean spring-boot:run

2- Avec Eclipse /intellij:
- bouton droit sur le projet
- Run As
- Spring Boot Application

## L'URL du Swagger:

http://localhost:8080/swagger-ui/index.html#/

