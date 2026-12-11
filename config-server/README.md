# Config Server — Boutique en ligne

Java 21, Spring Boot 4.2.0, Spring Cloud 2026.0.0.
Importer pom.xml dans IntelliJ, lancer ConfigServerApplication puis ouvrir http://localhost:8888/customer-service/default.
Le serveur est local (127.0.0.1), en profil native, et utilise src/main/resources/config-repo.
Ce projet ne modifie pas les autres services. Le fichier de configuration client est un exemple de test : la migration des configurations et l'ajout des clients Config restent à faire.
Ne jamais placer les mots de passe dans config-repo ni dans Git.
