# Ce qui manque dans les deux autres microservices

Je n'ai modifié ni Profiling ni Cours.

## PROFILING-SERVICE (port 8082)

### Bloquant : sans cela, la liste de classe ne peut pas être importée

**1. L'étudiant n'a pas de classe.** Seul `Enseignant` a des `classIds`.

```java
// entity/Etudiant.java
@Column(name = "class_id", length = 50)
private String classId;
```

Il faut aussi remplir ce champ à l'import CSV (`AdminService.importerEtudiants`) :

```java
int iClasse = colonnes.indexOf("classe");        // à ajouter au test des colonnes obligatoires
// inclure iClasse dans le calcul de maxIndex, puis :
e.setClassId(p[iClasse].trim());
```

En-tête CSV : `email;nom;prenom;identifiant;gpa;classe`. Les étudiants déjà importés
ont `class_id` vide : mettez-les à jour en base.

**2. Il n'existe pas d'endpoint « étudiants d'une classe ».**

```java
// repository/EtudiantRepository.java  (ajouter l'import java.util.List)
List<Etudiant> findByClassId(String classId);
```

```java
// controller/ClasseController.java
package com.teamify.profiling_service.controller;

import com.teamify.profiling_service.repository.EtudiantRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/classes")
public class ClasseController {

    public record CompetenceClasse(String nom, int niveau) {}

    public record EtudiantClasse(UUID id, String identifiant, String nom, String prenom,
                                 double gpa, List<CompetenceClasse> competences) {}

    private final EtudiantRepository repository;

    public ClasseController(EtudiantRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    @GetMapping("/{classId}/etudiants")
    public List<EtudiantClasse> etudiants(@PathVariable String classId) {
        return repository.findByClassId(classId).stream()
                .map(e -> new EtudiantClasse(e.getId(), e.getIdentifiant(), e.getNom(), e.getPrenom(),
                        e.getGpa(), e.getCompetences().stream()
                                .map(c -> new CompetenceClasse(c.getNom(), c.getNiveau()))
                                .toList()))
                .toList();
    }
}
```

### Nécessaire pour exploiter tous les critères et le modèle KMeans

Profiling ne fournit aujourd'hui que `gpa` et `competences`. Champs à collecter et à
renvoyer, avec exactement ces noms :

| Champ JSON | Type / valeurs |
|---|---|
| `sgpa` | nombre sur 4 |
| `credits` | entier |
| `semestre` | entier |
| `assiduite` | 0 à 100 |
| `heuresEtude`, `seancesEtude`, `heuresCompetences`, `heuresReseaux` | nombre par jour |
| `niveauAnglais` | 1 (Basic), 2 (Intermediate), 3 (Advance) |
| `modeApprentissage` | `"Online"` ou `"Offline"` |
| `interets` | liste de textes |

Le profil KMeans n'est calculé que si chaque variable est renseignée pour au moins 80 % de la classe.

Vous pouvez aussi renvoyer `cgpa` (sur 4). Sinon le service ML convertit `gpa / 5`,
une approximation linéaire à faire valider.

### À prévoir
- Aucune authentification : n'importe qui peut lire les données des étudiants.
- Eureka est désactivé (`eureka.client.enabled: false`) et la dépendance est absente du `pom.xml`.

## Service Cours / Groupes (port 8085)

**Rien de bloquant** : `GET /api/courses` suffit pour la liste déroulante des cours.

À prévoir :
- Il n'y a ni entité « classe » ni entité « groupe », alors que le README annonce leur gestion.
  Décidez en équipe qui possède les classes. Ma proposition : `classId` dans Profiling.
- Pour valider ou modifier les équipes, un endpoint du type `POST /api/courses/{id}/groups`
  qui enregistre le résultat du service ML.
- README et configuration se contredisent : H2 annoncé, MySQL configuré.
- Eureka : Cours vise le port 8761, le service ML le port 8765. Il faut le même.
