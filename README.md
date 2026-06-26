# 🎓 Système de Gestion des Soutenances PFE

Application desktop développée en Java Swing permettant d'automatiser l'organisation des soutenances de Projets de Fin d'Études (PFE).

L'application gère les étudiants, les professeurs, les salles, les créneaux horaires et génère automatiquement les plannings ainsi que les procès-verbaux (PV) afin de simplifier la gestion académique.

![Aperçu du projet](docs/images/dashboard.png)

---

## 🚀 Points forts

✅ Génération automatique du planning des soutenances

✅ Gestion des étudiants, professeurs et salles

✅ Affectation intelligente des soutenants et jurys

✅ Génération de PV Word (.docx)

✅ Export des PV par professeur

✅ Archivage automatique des documents

✅ Architecture MVC avec Design Patterns

✅ Application légère sans framework externe

---

## 🏗️ Architecture

Le projet suit une architecture MVC (Model-View-Controller) avec plusieurs Design Patterns :

- Observer Pattern
- Strategy Pattern
- DAO Pattern
- Service Layer Pattern

### Structure

```text
src/
├── dao/
├── model/
├── service/
├── ui/
├── util/
└── main/
```

---

## 🛠️ Technologies

| Technologie | Utilisation |
|------------|------------|
| Java 11+ | Développement principal |
| Swing | Interface graphique |
| OpenXML / Apache POI | Génération DOCX |
| JDBC | Accès aux données |
| UML | Conception du système |

---

## 📊 Fonctionnalités

### Gestion académique
- Gestion des étudiants
- Gestion des encadrants
- Gestion des jurys
- Gestion des salles

### Planification
- Création automatique du planning
- Une soutenance par jour
- Gestion des disponibilités
- Évitement des conflits

### Génération documentaire
- PV individuels
- PV par professeur
- Export PDF
- Archive ZIP

---

## 📈 Résultats

- Réduction du temps de planification
- Suppression des conflits manuels
- Génération automatique des documents administratifs
- Centralisation des informations académiques

---

## 🎯 Perspectives

- Version Web (Spring Boot + React)
- Authentification des utilisateurs
- Notifications Email
- Tableau de bord statistique
- Export Excel avancé

---

## 👩‍💻 Auteur

**Hiba Jebabra**

Étudiante ingénieure en Data Science – ENSAH

---

## 📄 Licence

Projet académique développé dans le cadre de la gestion des soutenances de PFE.
