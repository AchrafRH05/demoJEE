# TP4 – Persistance JDBC (suite du TP3)

Projet Maven WAR basé sur le projet TP3 fourni, adapté aux consignes du TP4 JDBC.

## Prérequis
- JDK 21
- Maven 3.9+
- MySQL 8.x
- Tomcat 10.1+ (Jakarta Servlet 6)

## 1. Créer la base
Dans MySQL Workbench, exécuter le script `database/boutique.sql` avec un compte administrateur.
Le script crée la base `boutique`, l'utilisateur `boutique` (mot de passe `boutique`) et les tables `produit` et `vente`.
Attention : le script contient `DROP TABLE` et réinitialise les deux tables.

## 2. Vérifier la connexion
Le fichier `src/main/resources/db.properties` est fourni comme exemple local :
```properties
db.url=jdbc:mysql://localhost:3306/boutique?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Africa/Casablanca
db.username=boutique
db.password=boutique
```
Modifiez-le si vos paramètres MySQL sont différents. Il est ignoré par Git.

## 3. Compiler et déployer
À la racine du projet :
```bash
mvn clean package
```
Déployer `target/tp4-jdbc.war` dans Tomcat, puis ouvrir :
`http://localhost:8080/tp4-jdbc/`

Connexion reprise du TP3 : `admin` / `password`.

## 4. Fonctionnalités TP4
- Contrat `ProduitDao`, implémentations mémoire et JDBC.
- Recherches `LIKE` et tris autorisés : `nom`, `prix`, `prix_desc`, `stock`.
- `PreparedStatement`, `try-with-resources`, identifiants générés MySQL.
- Gestion des erreurs SQL avec `DonneesException` et `ContrainteException`.
- Vente atomique : verrouillage de la ligne, contrôle du stock, décrémentation et insertion de la vente dans une transaction.
- Protection de `/ventes` par `AuthFilter`.

## 5. Tests du sujet
1. Ajouter/modifier/supprimer un produit puis redémarrer Tomcat.
2. Vérifier que l'identifiant retourné correspond à MySQL.
3. Ajouter un nom accentué, par exemple « Écouteurs ».
4. Rechercher `sou`, puis tester les tris prix croissant/décroissant.
5. Tester ` ' OR '1'='1 ` et `tri=nom;DROP TABLE produit` : aucune injection ne doit fonctionner.
6. Vendre 2 Laptop : stock de 5 à 3 et une ligne dans `vente`.
7. Vendre 10 Laptop : message de stock insuffisant, aucune modification.
8. Supprimer un produit déjà vendu : message clair.
9. Arrêter MySQL puis ouvrir `/produits` : page d'erreur BD.

## Questions du TP
- Q1 : Quelles classes ont changé depuis TP3 ? Lesquelles restent identiques ? Que montre MVC et l'interface DAO ?
- Q2 : Pourquoi `ORDER BY ?` ne fonctionne-t-il pas ? Comment le paramètre `tri` est-il sécurisé ? Résultat du test d'injection ?
- Q3 : Que devient le stock si l'INSERT de vente échoue avec et sans transaction ?
- Q4 : Pourquoi conserver le prix unitaire au moment de la vente dans la table `vente` ?

## Remarque
Le DAO mémoire est conservé pour illustrer l'interface, mais `AppInitListener` sélectionne `ProduitDaoJdbc` conformément au TP4.
