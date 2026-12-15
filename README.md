#  ECOLOOP — Gestion des déchets et participation citoyenne

> Projet intégré **COO – POO** · Niveau **2BI** · Thème **ECOCITY : une application pour une ville durable**

ECOLOOP est une application de bureau (Java / JavaFX) qui aide à améliorer la propreté urbaine et à encourager le recyclage en Tunisie. Elle repose sur deux fonctionnalités complémentaires :

1. **Signalement et gestion des déchets urbains** : les citoyens signalent les déchets abandonnés (description, catégorie, localisation) ; les agents municipaux prennent en charge les signalements, organisent les interventions et suivent leur avancement.
2. **Recyclage participatif et récompenses** : les citoyens déposent leurs déchets recyclables dans des points de collecte ; l'agent enregistre les quantités, le système contrôle automatiquement le dépôt et crédite des **Eco Points (EP)**, échangeables contre des produits utiles du quotidien.

---

##  Fonctionnalités par rôle

| Rôle | Fonctionnalités |
|---|---|
| **Citoyen** | Inscription et connexion · création d'un signalement · suivi de ses signalements · consultation des points de collecte · solde et historique d'Eco Points · échange d'Eco Points contre une récompense |
| **Agent municipal** | Consultation des signalements · prise en charge et planification d'une intervention · mise à jour de l'état et clôture · enregistrement des dépôts avec contrôle automatique et attribution des EP · historique |
| **Administrateur** | Gestion des comptes (ajout d'agents, liste, suppression) · gestion des catégories de déchets et des barèmes d'EP · gestion des points de collecte · gestion du catalogue de récompenses |

**Règles de fiabilité :** un même dépôt ne peut pas créditer des points deux fois (anti-doublon) et le solde d'EP ne devient jamais négatif.

---

##  Technologies

- **Java** — le projet est configuré pour le JDK **25** (`maven.compiler.release` dans le `pom.xml`)
- **JavaFX 21.0.6** (`javafx-controls`, `javafx-fxml`) avec feuille de style CSS commune
- **Maven** (wrapper inclus : `mvnw` / `mvnw.cmd`)
- **JUnit 5** · **UML** (modélisation) · **Git** / GitHub

---

##  Installation et lancement

### Prérequis
- Un JDK compatible avec la version indiquée dans le `pom.xml` (JDK 25)
- Aucune installation de Maven ni de JavaFX n'est nécessaire : le wrapper et les dépendances sont téléchargés automatiquement

### Cloner et lancer

```bash
git clone https://github.com/HediHachicha/ECOLOOP.git
cd ECOLOOP

# Linux / macOS
./mvnw clean javafx:run

# Windows
mvnw.cmd clean javafx:run
```

Depuis un IDE (IntelliJ IDEA, Eclipse…), lancez la classe `com.ecoloop.ecoloop.Launcher` (ou `Main`).

> ⚠️ Les données sont **stockées en mémoire** : elles sont réinitialisées à chaque redémarrage de l'application.

---

##  Comptes de démonstration

| Rôle | E-mail | Mot de passe |
|---|---|---|
| Administrateur | `admin@ecoloop.tn` | `admin123` |
| Agent municipal | `agent@ecoloop.tn` | `agent123` |
| Citoyen | `citoyen@ecoloop.tn` | `citoyen123` |
| Citoyen (compte désactivé, pour tester le refus) | `bloque@ecoloop.tn` | `bloque123` |

Un nouveau citoyen peut aussi créer son compte depuis l'écran d'accueil.

---

##  Architecture

Architecture modulaire en packages (besoin de maintenabilité) :

```
src/main/java/com/ecoloop/ecoloop/
├── model/        Classes métier (Utilisateur, Citoyen, Depot, Signalement, …)
├── service/      Logique métier (AuthService, DepotService, RecompenseService, …)
│                 + interfaces Notifiable et Verifiable
├── controller/   Contrôleurs JavaFX (un par écran)
├── test/         Tests console (anti-doublon des dépôts, récompenses)
├── Main.java     Application JavaFX (navigation entre les vues)
└── Launcher.java Point d'entrée
src/main/resources/com/ecoloop/ecoloop/
├── view/         Écrans FXML + style.css
└── images/       Logos, illustrations, avatars, récompenses
```

### Écrans JavaFX

Connexion · Inscription · Espace citoyen · Signalements · Dépôts · Récompenses · Espace agent · Interventions · Espace administrateur

---

##  Concepts POO mis en œuvre

- **Encapsulation** : attributs privés ou protégés, constructeurs, getters/setters avec contrôle des valeurs (ex. validation à l'inscription, solde protégé dans `PortefeuilleEP`).
- **Héritage** : `Utilisateur` (abstraite) → `Employe` (abstraite) → `AgentMunicipal` / `Administrateur`, et `Utilisateur` → `Citoyen`.
- **Polymorphisme** : redéfinition de méthodes (`@Override` : `verifierConformite()`, `getMotifRefus()`, `notifier()`, `toString()`, `equals()`/`hashCode()`) et manipulation d'objets via un type commun (`Utilisateur`, `Notifiable`, `Verifiable`).
- **Interfaces** :
  - `Notifiable` : implémentée par `Utilisateur` (donc par tous les profils) pour envoyer des notifications.
  - `Verifiable` : implémentée par `Depot` et `Echange` pour le contrôle de conformité (dépôt conforme, échange possible) et le motif de refus.

---

##  Conception (UML)

Le cahier de conception contient le diagramme de cas d'utilisation, le diagramme de classes, un diagramme de séquence (signalement) et un diagramme d'activité (échange d'Eco Points).

---

##  Équipe

| Membre | Responsabilité en conception (COO) | Responsabilité en programmation (POO) |
|---|---|---|
| Hedi Hachicha | Analyse du contexte, objectifs, cahier de conception | AdminService et l’espace Administrateur |
| Edam Guermazi | Diagramme de cas d'utilisation | Classes Signalement, Intervention, SignalementService et le volet signalement de l’espace citoyen |
| Fourat Moatemri | Diagramme de classes | Classes Utilisateur, Employe, Citoyen, AgentMunicipal, Administrateur, AuthService, Interface Notifiable et Écrans de Connexion et d'Inscription citoyenne |
| Nourhene Ben Amor | Diagramme de séquence | Classes PointCollecte, TypeDechet, Depot, LigneDepot, DepotService, interface verifiable et le volet depot de l’espace agent municipal |
| Mariem Azzouz | Besoins fonctionnels et non fonctionnels | InterventionService, feuille de style CSS et le volet intervention de l’espace agent municipal |
| Mariem Amri | Diagramme d'activité | Classes PortefeuilleEP, TransactionEP, Recompense, RecompenseService et le volet recpompenses de l’espace citoyen |

La répartition détaillée du développement est consultable dans l'**historique des commits** du dépôt.

---

## 🎓 Contexte académique

Projet intégré des modules **COO** (Mmes Imen Ben Mansour, Abir Zakraoui) et **POO** (Mmes Jihene Tounsi, Maroua Laabdi).
