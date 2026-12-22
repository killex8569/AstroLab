# Remise à niveau Java avec AstroLab

22 déc. 2026 · @Alex

Chaque notion est montrée sur AstroLab, une application en ligne de commande qui affiche des leçons d’astronomie. Les exemples visent Java 21 et fonctionnent aussi avec Java 25. JavaFX n’est pas nécessaire.

## Comment s’en servir

Tape le code toi-même au lieu de le copier : c’est là que la syntaxe revient. Chaque partie se termine par un petit exercice à cocher.

1. **Bases** : syntaxe, POO, interfaces et énumérations.
2. **Projet** : compilation avec Maven, puis design patterns.
3. **Solidité** : base de données, tests, puis CI.

Pour essayer un bout de code sans créer de fichier, lance `jshell` dans un terminal. Pour en sortir, tape `/exit`.

## Syntaxe

Java est typé : chaque variable a un type fixé, vérifié avant l’exécution.

### Variables et types

```java
int lunes = 2;
double distance = 1.52;
boolean habitable = false;
char symbole = 'M';
String nom = "Mars";
var annee = 687;               // type déduit : int
final int PLANETES = 8;        // ne peut plus changer
```

Deux pièges classiques :

- `7 / 2` donne `3`, car les deux nombres sont entiers. Écris `7 / 2.0` pour obtenir `3.5`.
- `==` compare les références des objets, pas leur contenu. Pour du texte, utilise `a.equals(b)`.

### Conditions

```java
if (lunes == 0) {
    System.out.println("Aucune lune");
} else if (lunes == 1) {
    System.out.println("Une lune");
} else {
    System.out.println(lunes + " lunes");
}

String type = switch (nom) {
    case "Mercure", "Vénus", "Terre", "Mars" -> "rocheuse";
    case "Jupiter", "Saturne" -> "géante gazeuse";
    case "Uranus", "Neptune" -> "géante de glaces";
    default -> "inconnue";
};
```

### Boucles

```java
for (int i = 0; i < 3; i++) {
    System.out.println(i);
}

for (String planete : List.of("Terre", "Mars")) {
    System.out.println(planete);
}

while (lunes > 0) {
    lunes--;
}
```

### Collections

| Type | À utiliser pour | Exemple |
| --- | --- | --- |
| `List` | Une suite ordonnée, doublons permis | Les leçons dans l’ordre |
| `Set` | Des valeurs uniques | Les leçons déjà lues |
| `Map` | Associer une clé à une valeur | Un titre et sa leçon |

```java
List<String> planetes = new ArrayList<>();
planetes.add("Terre");

Set<String> lues = new HashSet<>();
lues.add("Mars");              // true, puis false si on recommence

Map<String, Integer> nbLunes = new HashMap<>();
nbLunes.put("Mars", 2);
nbLunes.getOrDefault("Vénus", 0);   // 0
```

`List.of(...)` crée une liste non modifiable : un `add` dessus lève une exception.

### Exceptions

```java
try {
    int choix = Integer.parseInt(saisie);
} catch (NumberFormatException e) {
    System.out.println("Ce n'est pas un nombre");
}
```

Java distingue deux familles. Les exceptions **vérifiées**, comme `SQLException`, doivent être attrapées ou déclarées avec `throws`. Les **non vérifiées**, comme `IllegalArgumentException`, n’imposent rien.

- [ ] Exercice : demande un nombre avec `Scanner`, et redemande tant que la saisie est invalide.

## POO

Une classe regroupe des données et les actions qui les concernent. Un objet est un exemplaire de cette classe.

### Classe et encapsulation

```java
public class Quiz {
    private final String question;
    private final String reponse;
    private int essais = 0;

    public Quiz(String question, String reponse) {
        this.question = question;
        this.reponse = reponse;
    }

    public boolean repondre(String saisie) {
        essais++;
        return reponse.equalsIgnoreCase(saisie.strip());
    }

    public String question() { return question; }
    public int essais() { return essais; }
}
```

Les champs sont `private` : personne ne peut remettre `essais` à zéro depuis l’extérieur. C’est l’**encapsulation**. N’ajoute un setter que si la modification a un sens.

| Visibilité | Accessible depuis |
| --- | --- |
| `private` | La classe seulement |
| *(rien)* | Le même package |
| `protected` | Le package et les sous-classes |
| `public` | Partout |

`static` désigne ce qui appartient à la classe, et non à un objet précis.

### Héritage et polymorphisme

```java
public abstract class Corps {
    private final String nom;

    protected Corps(String nom) { this.nom = nom; }

    public String nom() { return nom; }
    public abstract String description();
}

public class Lune extends Corps {
    private final String planete;

    public Lune(String nom, String planete) {
        super(nom);
        this.planete = planete;
    }

    @Override
    public String description() {
        return nom() + " tourne autour de " + planete;
    }
}
```

Le **polymorphisme**, c’est pouvoir écrire `Corps c = new Lune("Phobos", "Mars")` : l’appel à `c.description()` exécute la version de `Lune`.

### Composition avant héritage

Hérite seulement si la phrase « X **est un** Y » est vraie. Si c’est « X **a un** Y », mets un champ. Une leçon *a un* quiz, elle n’*est* pas un quiz.

- [ ] Exercice : ajoute à `Quiz` une méthode qui donne un indice après deux essais ratés.

## Interfaces, énumérations et records

Ces outils décrivent ton domaine en peu de code, et le compilateur vérifie davantage de choses pour toi.

| Outil | Sert à | Dans AstroLab |
| --- | --- | --- |
| `interface` | Promettre des méthodes sans dire comment | `LeconDepot` |
| `enum` | Une liste fermée de valeurs | `Theme` |
| `record` | Un objet de données non modifiable | `Lecon` |
| `sealed` | Une liste fermée de sous-types | `Astre` |

### Enum

```java
public enum Theme {
    SYSTEME_SOLAIRE("Système solaire"),
    ETOILES("Étoiles"),
    GALAXIES("Galaxies");

    private final String libelle;

    Theme(String libelle) { this.libelle = libelle; }

    public String libelle() { return libelle; }
}
```

`Theme.values()` les liste tous, et `Theme.valueOf("ETOILES")` retrouve une valeur par son nom.

### Record

```java
public record Lecon(String titre, Theme theme, String texte) {
    public Lecon {
        if (titre == null || titre.isBlank()) {
            throw new IllegalArgumentException("Le titre est obligatoire");
        }
    }
}
```

Java génère le constructeur, `titre()`, `equals`, `hashCode` et `toString`. Le bloc sans parenthèses vérifie les valeurs à la création.

### Interface

```java
public interface LeconDepot {
    void ajouter(Lecon lecon);
    List<Lecon> toutes();
    Optional<Lecon> parTitre(String titre);
}
```

Le reste du programme ne connaît que cette promesse. Tu peux donc passer d’une liste en mémoire à une base de données sans rien casser. `Optional` signale clairement que la leçon peut ne pas exister, au lieu de renvoyer `null`.

### Sealed et switch par type

```java
sealed interface Astre permits Etoile, Planete {}
record Etoile(String nom, double temperature) implements Astre {}
record Planete(String nom, int lunes) implements Astre {}

static String decrire(Astre astre) {
    return switch (astre) {
        case Etoile e  -> e.nom() + " brille à " + e.temperature() + " K";
        case Planete p -> p.nom() + " a " + p.lunes() + " lune(s)";
    };
}
```

Si tu ajoutes un type `Comete` sans le traiter ici, le code ne compile plus : l’oubli devient impossible.

### Génériques, lambdas et streams

`List<Lecon>` est un **générique** : la liste n’accepte que des leçons. Une **lambda** est une petite fonction que l’on passe en argument. Un **stream** enchaîne des opérations sur une collection.

```java
List<String> titres = lecons.stream()
    .filter(l -> l.theme() == Theme.ETOILES)
    .map(Lecon::titre)
    .sorted()
    .toList();
```

- [ ] Exercice : ajoute le thème `EXPLORATION`, puis affiche le nombre de leçons par thème.

## Compilation

Le compilateur `javac` transforme les fichiers `.java` en bytecode `.class`, que la machine virtuelle exécute avec `java`. Ce bytecode est le même sur Windows, Linux et Mac.

```bash
javac -d out Main.java      # compile dans le dossier out
java -cp out Main           # exécute la classe Main
java Main.java              # raccourci pour un seul fichier
```

Dès qu’il y a plusieurs packages, des bibliothèques et des tests, on confie ce travail à **Maven**.

### Structure du projet

```text
AstroLab/
├── pom.xml
├── .gitignore
└── src/
    ├── main/java/fr/astrolab/
    │   ├── Main.java
    │   ├── cli/        AstroCli
    │   ├── service/    LeconService, LeconIntrouvableException
    │   ├── depot/      LeconDepot, LeconDepotMemoire, LeconDepotSqlite
    │   └── modele/     Lecon, Theme
    └── test/java/fr/astrolab/
        ├── cli/  service/  depot/
```

La première ligne de chaque fichier correspond à son dossier, par exemple `package fr.astrolab.modele;`.

### Le fichier pom.xml

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0">
  <modelVersion>4.0.0</modelVersion>

  <groupId>fr.astrolab</groupId>
  <artifactId>astrolab</artifactId>
  <version>0.1.0</version>

  <properties>
    <maven.compiler.release>21</maven.compiler.release>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
  </properties>

  <dependencies>
    <dependency>
      <groupId>org.xerial</groupId>
      <artifactId>sqlite-jdbc</artifactId>
      <version>3.53.2.1</version>
    </dependency>
    <dependency>
      <groupId>org.junit.jupiter</groupId>
      <artifactId>junit-jupiter</artifactId>
      <version>6.1.3</version>
      <scope>test</scope>
    </dependency>
  </dependencies>

  <build>
    <finalName>astrolab</finalName>
    <plugins>
      <plugin>
        <artifactId>maven-surefire-plugin</artifactId>
        <version>3.5.3</version>
      </plugin>
      <plugin>
        <artifactId>maven-shade-plugin</artifactId>
        <version>3.6.0</version>
        <executions>
          <execution>
            <phase>package</phase>
            <goals><goal>shade</goal></goals>
            <configuration>
              <transformers>
                <transformer implementation="org.apache.maven.plugins.shade.resource.ManifestResourceTransformer">
                  <mainClass>fr.astrolab.Main</mainClass>
                </transformer>
              </transformers>
            </configuration>
          </execution>
        </executions>
      </plugin>
    </plugins>
  </build>
</project>
```

Surefire lance les tests. Shade fabrique un seul `.jar` contenant aussi les bibliothèques.

### Commandes utiles

```bash
sudo dnf install maven
mvn -version                    # vérifie aussi quel Java est utilisé

mvn compile                     # compile
mvn test                        # compile et lance les tests
mvn package                     # crée target/astrolab.jar
mvn clean                       # supprime target/

java -jar target/astrolab.jar
```

Le `.gitignore` écarte ce qui se régénère :

```text
target/
*.db
```

- [ ] Exercice : crée l’arborescence et le `pom.xml`, puis fais passer `mvn compile`.

## Design patterns

Un design pattern est une solution connue à un problème courant. AstroLab n’en a besoin que de quelques-uns ; en ajouter sans raison complique le code.

*Diagram: Changer d’interface ou de base ne touche pas au service (architecture d'AstroLab · interface, service, dépôt)*

+ AstroCli · lit les commandes, affiche
+ Interface web · plus tard
+ LeconService · les règles de l’application
+ LeconDepot (interface) · ajouter, lister, retrouver
+ LeconDepotMemoire · pour les tests
+ LeconDepotSqlite · pour l’application
+ implémentent
+ AstroCli → LeconService
+ Interface web → LeconService
+ LeconService → LeconDepot (interface)
+ LeconDepotMemoire → LeconDepot (interface)
+ LeconDepotSqlite → LeconDepot (interface)

Le service ignore d’où viennent les commandes et où sont stockées les leçons. C’est ce qui rendra le passage au web facile.

| Pattern | Problème résolu | Dans AstroLab |
| --- | --- | --- |
| Repository | Isoler le stockage | `LeconDepot` |
| Injection de dépendances | Ne pas créer soi-même ce dont on dépend | Constructeur de `LeconService` |
| Strategy | Changer un comportement sans `if` partout | Correction d’un quiz |
| Command | Traiter chaque action comme un objet | Commandes de la CLI |
| Factory | Centraliser une création | Choix du dépôt au démarrage |

### Repository et injection de dépendances

```java
public class LeconService {
    private final LeconDepot depot;

    public LeconService(LeconDepot depot) { this.depot = depot; }

    public List<Lecon> lister() { return depot.toutes(); }

    public Lecon lire(String titre) {
        return depot.parTitre(titre.strip())
            .orElseThrow(() -> new LeconIntrouvableException(titre));
    }

    public List<Lecon> rechercher(String mot) {
        String m = mot.strip().toLowerCase();
        return depot.toutes().stream()
            .filter(l -> l.titre().toLowerCase().contains(m)
                      || l.texte().toLowerCase().contains(m))
            .toList();
    }
}
```

Le service reçoit un dépôt, il ne fait jamais `new LeconDepotSqlite(...)`. Les tests peuvent donc lui donner la version en mémoire :

```java
public class LeconDepotMemoire implements LeconDepot {
    private final List<Lecon> lecons = new ArrayList<>();

    @Override
    public void ajouter(Lecon lecon) { lecons.add(lecon); }

    @Override
    public List<Lecon> toutes() { return List.copyOf(lecons); }

    @Override
    public Optional<Lecon> parTitre(String titre) {
        return lecons.stream()
            .filter(l -> l.titre().equalsIgnoreCase(titre))
            .findFirst();
    }
}
```

L’exception maison tient en quelques lignes :

```java
public class LeconIntrouvableException extends RuntimeException {
    public LeconIntrouvableException(String titre) {
        super("Leçon introuvable : " + titre);
    }
}
```

### Strategy

```java
@FunctionalInterface
interface Correction { boolean estJuste(String attendu, String recu); }

Correction stricte = String::equals;
Correction souple  = (attendu, recu) -> attendu.equalsIgnoreCase(recu.strip());
```

Un quiz reçoit la correction voulue, sans contenir de `if` pour chaque niveau.

### Command

```java
interface Commande { void executer(String argument); }

Map<String, Commande> commandes = new LinkedHashMap<>();
commandes.put("liste", arg -> afficher(service.lister()));
commandes.put("lire", arg -> lire(arg));

commandes.getOrDefault(mot, arg -> sortie.println("Commande inconnue"))
         .executer(argument);
```

Avec quatre commandes, un `switch` suffit, et c’est ce que fait la CLI ci-dessous. Passe à ce pattern quand la liste s’allonge.

### La CLI

```java
public class AstroCli {
    private final LeconService service;
    private final Scanner entree;
    private final PrintStream sortie;

    public AstroCli(LeconService service, Scanner entree, PrintStream sortie) {
        this.service = service;
        this.entree = entree;
        this.sortie = sortie;
    }

    public void lancer() {
        sortie.println("AstroLab. Commandes : liste, lire <titre>, chercher <mot>, quitter");
        while (entree.hasNextLine()) {
            String[] mots = entree.nextLine().strip().split("\\s+", 2);
            String argument = mots.length > 1 ? mots[1] : "";
            switch (mots[0].toLowerCase()) {
                case "liste"    -> afficher(service.lister());
                case "chercher" -> afficher(service.rechercher(argument));
                case "lire"     -> lire(argument);
                case "quitter"  -> { return; }
                default         -> sortie.println("Commande inconnue");
            }
        }
    }

    private void lire(String titre) {
        try {
            sortie.println(service.lire(titre).texte());
        } catch (LeconIntrouvableException e) {
            sortie.println(e.getMessage());
        }
    }

    private void afficher(List<Lecon> lecons) {
        lecons.forEach(l -> sortie.println(
            "- " + l.titre() + " [" + l.theme().libelle() + "]"));
    }
}
```

Le clavier et l’écran sont eux aussi injectés, ce qui permettra de tester la CLI sans personne devant.

- [ ] Exercice : ajoute une commande `hasard` qui affiche une leçon au hasard.

## Base de données

SQLite convient bien pour commencer : toute la base tient dans un fichier, sans serveur à installer. Java y accède par **JDBC**, l’API commune à toutes les bases SQL.

### Le SQL de base

```sql
CREATE TABLE IF NOT EXISTS lecon (
    id    INTEGER PRIMARY KEY,
    titre TEXT NOT NULL UNIQUE,
    theme TEXT NOT NULL,
    texte TEXT NOT NULL
);

INSERT INTO lecon (titre, theme, texte) VALUES ('Mars', 'SYSTEME_SOLAIRE', '...');
SELECT titre, texte FROM lecon WHERE theme = 'SYSTEME_SOLAIRE' ORDER BY titre;
UPDATE lecon SET texte = '...' WHERE titre = 'Mars';
DELETE FROM lecon WHERE titre = 'Mars';
```

Un `UPDATE` ou un `DELETE` sans `WHERE` touche **toutes** les lignes.

### Le dépôt SQLite

```java
package fr.astrolab.depot;

import fr.astrolab.modele.Lecon;
import fr.astrolab.modele.Theme;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LeconDepotSqlite implements LeconDepot {
    private final String url;

    public LeconDepotSqlite(String fichier) {
        this.url = "jdbc:sqlite:" + fichier;
        String sql = """
            CREATE TABLE IF NOT EXISTS lecon (
                id    INTEGER PRIMARY KEY,
                titre TEXT NOT NULL UNIQUE,
                theme TEXT NOT NULL,
                texte TEXT NOT NULL
            )""";
        try (Connection c = DriverManager.getConnection(url);
             Statement s = c.createStatement()) {
            s.execute(sql);
        } catch (SQLException e) {
            throw new IllegalStateException("Base inaccessible : " + fichier, e);
        }
    }

    @Override
    public void ajouter(Lecon lecon) {
        String sql = "INSERT INTO lecon (titre, theme, texte) VALUES (?, ?, ?)";
        try (Connection c = DriverManager.getConnection(url);
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, lecon.titre());
            ps.setString(2, lecon.theme().name());
            ps.setString(3, lecon.texte());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Ajout impossible : " + lecon.titre(), e);
        }
    }

    @Override
    public List<Lecon> toutes() {
        List<Lecon> resultat = new ArrayList<>();
        String sql = "SELECT titre, theme, texte FROM lecon ORDER BY id";
        try (Connection c = DriverManager.getConnection(url);
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) resultat.add(lire(rs));
        } catch (SQLException e) {
            throw new IllegalStateException("Lecture impossible", e);
        }
        return resultat;
    }

    @Override
    public Optional<Lecon> parTitre(String titre) {
        String sql = "SELECT titre, theme, texte FROM lecon WHERE lower(titre) = lower(?)";
        try (Connection c = DriverManager.getConnection(url);
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, titre);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(lire(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lecture impossible", e);
        }
    }

    private static Lecon lire(ResultSet rs) throws SQLException {
        return new Lecon(rs.getString("titre"),
            Theme.valueOf(rs.getString("theme")), rs.getString("texte"));
    }
}
```

Trois réflexes à retenir :

- **`PreparedStatement` avec des `?`** : ne colle jamais une saisie dans le SQL avec `+`, c’est la porte ouverte aux injections SQL.
- **`try (...)`** ferme la connexion tout seul, même en cas d’erreur.
- **Garde la cause** : le `e` passé à la nouvelle exception conserve l’erreur d’origine.

Limite connue : le `lower` de SQLite ne gère pas les majuscules accentuées. « étoiles » ne retrouvera donc pas « Étoiles ».

### Le point d’entrée

```java
public class Main {
    public static void main(String[] args) {
        LeconDepot depot = new LeconDepotSqlite("astrolab.db");
        if (depot.toutes().isEmpty()) {
            depot.ajouter(new Lecon("Mars", Theme.SYSTEME_SOLAIRE,
                "Mars doit sa couleur rouge à l'oxyde de fer de son sol."));
            depot.ajouter(new Lecon("Le Soleil", Theme.ETOILES,
                "Le Soleil contient plus de 99 % de la masse du système solaire."));
        }
        new AstroCli(new LeconService(depot), new Scanner(System.in), System.out).lancer();
    }
}
```

`Main` est le seul endroit qui assemble les pièces. Des avertissements `SLF4J` ou « native access » peuvent s’afficher au lancement : ils ne bloquent rien.

- [ ] Exercice : ajoute une table `lecture` pour retenir les leçons lues et leur date.

## Tests

Écris beaucoup de tests unitaires, quelques tests d’intégration et fonctionnels, et très peu de tests système. Plus un test couvre de pièces, plus il est lent et difficile à dépanner.

| Type | Question posée | Dans AstroLab |
| --- | --- | --- |
| Unitaire | Cette classe fait-elle son travail, seule ? | `LeconService` avec le dépôt en mémoire |
| Intégration | Ces pièces marchent-elles ensemble ? | `LeconDepotSqlite` avec un vrai fichier |
| Fonctionnel | L’utilisateur obtient-il ce qu’il veut ? | Taper `lire Mars` affiche la leçon |
| Système | Le programme livré fonctionne-t-il en entier ? | Lancer le `.jar` dans un terminal |
| Non-régression | Un bug corrigé reste-t-il corrigé ? | Les espaces autour du titre |

La non-régression n’est pas un niveau à part. C’est un test de n’importe quel type, écrit pour un bug précis, et relancé à chaque changement.

### Test unitaire et non-régression

```java
package fr.astrolab.service;

import static org.junit.jupiter.api.Assertions.*;

import fr.astrolab.depot.LeconDepotMemoire;
import fr.astrolab.modele.Lecon;
import fr.astrolab.modele.Theme;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class LeconServiceTest {
    private LeconService service;

    @BeforeEach
    void preparer() {
        var depot = new LeconDepotMemoire();
        depot.ajouter(new Lecon("Mars", Theme.SYSTEME_SOLAIRE, "La planète rouge"));
        service = new LeconService(depot);
    }

    @Test
    void trouveUneLeconParUnMotDuTexte() {
        var resultat = service.rechercher("rouge");
        assertEquals(1, resultat.size());
        assertEquals("Mars", resultat.getFirst().titre());
    }

    @Test
    void signaleUneLeconInconnue() {
        assertThrows(LeconIntrouvableException.class, () -> service.lire("Pluton"));
    }

    // Non-régression : les espaces autour du titre doivent être ignorés
    @ParameterizedTest
    @ValueSource(strings = {"mars", "MARS", "  Mars  "})
    void ignoreLaCasseEtLesEspaces(String saisie) {
        assertEquals("Mars", service.lire(saisie).titre());
    }
}
```

Chaque test suit trois temps : préparer, agir, vérifier.

### Test d’intégration

```java
class LeconDepotSqliteTest {
    @TempDir
    Path dossier;

    @Test
    void retrouveUneLeconApresReouverture() {
        String fichier = dossier.resolve("test.db").toString();
        var mars = new Lecon("Mars", Theme.SYSTEME_SOLAIRE, "La planète rouge");

        new LeconDepotSqlite(fichier).ajouter(mars);

        assertEquals(mars, new LeconDepotSqlite(fichier).parTitre("mars").orElseThrow());
    }
}
```

`@TempDir` fournit un dossier temporaire, supprimé ensuite. Ta vraie base n’est jamais touchée.

### Test fonctionnel

```java
class AstroCliTest {
    @Test
    void lUtilisateurPeutLireUneLecon() {
        var depot = new LeconDepotMemoire();
        depot.ajouter(new Lecon("Mars", Theme.SYSTEME_SOLAIRE, "La planète rouge"));
        var sortie = new ByteArrayOutputStream();

        new AstroCli(new LeconService(depot), new Scanner("lire Mars\nquitter\n"),
            new PrintStream(sortie)).lancer();

        assertTrue(sortie.toString().contains("La planète rouge"));
    }
}
```

### Test système

```bash
mvn package
printf 'lire Mars\nquitter\n' | java -jar target/astrolab.jar | grep -q "oxyde de fer"
```

La commande `grep -q` échoue si le texte manque, ce que la CI saura détecter.

- [ ] Exercice : casse volontairement `rechercher`, lance `mvn test` et lis le message d’erreur.

## GitHub Actions

La CI (intégration continue) compile et teste le projet sur une machine de GitHub à chaque `push`. Si quelque chose casse, tu le vois tout de suite.

Crée le fichier `.github/workflows/ci.yml` :

```yaml
name: CI

on:
  push:
    branches: [main]
  pull_request:

permissions:
  contents: read

jobs:
  tests:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v7

      - uses: actions/setup-java@v6
        with:
          distribution: temurin
          java-version: '21'
          cache: maven

      - name: Compiler, tester et créer le jar
        run: mvn -B package

      - name: Test système
        run: |
          printf 'lire Mars\nquitter\n' | java -jar target/astrolab.jar | grep -q "oxyde de fer"
```

| Mot | Signification |
| --- | --- |
| `on` | Ce qui déclenche le workflow |
| `job` | Un ensemble d’étapes sur une même machine |
| `step` | Une commande (`run`) ou une action toute faite (`uses`) |
| `cache: maven` | Garde les bibliothèques pour aller plus vite |

Si ta branche s’appelle `master`, remplace `main` dans le fichier.

### Tester sur les trois systèmes

Plus tard, tu peux vérifier que l’application marche partout en remplaçant `runs-on` :

```yaml
    strategy:
      matrix:
        os: [ubuntu-latest, windows-latest, macos-latest]
    runs-on: ${{ matrix.os }}
```

Ajoute alors `shell: bash` à l’étape de test système, car Windows utilise PowerShell par défaut.

### Travailler avec la CI

1. Crée une branche : `git switch -c commande-hasard`.
2. Code, teste avec `mvn test`, puis fais un commit.
3. Envoie-la : `git push -u origin commande-hasard`.
4. Ouvre une pull request sur GitHub et attends la coche verte.
5. Fusionne, puis reviens sur `main` et fais `git pull`.

- [ ] Exercice : pousse un test qui échoue sur une branche, lis le journal dans l’onglet **Actions**, puis corrige.

## Bonnes pratiques

Un bon code se lit facilement, même six mois plus tard.

| Règle | Exemple |
| --- | --- |
| Classes en `PascalCase`, méthodes et variables en `camelCase` | `LeconService`, `parTitre` |
| Constantes en majuscules | `ESSAIS_MAX` |
| Un nom dit ce que c’est | `leconsLues` plutôt que `l2` |
| Une méthode fait une seule chose | `lire` ne modifie rien |
| `final` et `record` par défaut | Moins de changements surprises |
| Déclarer le type le plus général | `List<Lecon>`, pas `ArrayList<Lecon>` |
| `Optional` plutôt que `null` en retour | `parTitre` |
| Vérifier les entrées tôt | Constructeur de `Lecon` |

À éviter :

- un `catch` vide, qui cache le problème ;
- un `System.out.println` dans le service : l’affichage appartient à la CLI ;
- un commentaire qui répète le code. Explique plutôt **pourquoi** ;
- un mot de passe ou une clé dans Git.

Fais de petits commits avec un message clair, comme « Ajoute la recherche par mot ». Lance `mvn test` avant chaque `git push`.

## De la CLI au web

Avance par petites versions qui fonctionnent, sans attendre que tout soit prêt.

- [ ] CLI avec les leçons en mémoire
- [ ] Tests unitaires et CI sur GitHub
- [ ] Stockage dans SQLite
- [ ] Quiz et suivi des leçons lues
- [ ] Interface web

Pour le web, `LeconService` et les dépôts restent identiques : seule une nouvelle interface s’ajoute à côté de `AstroCli`. **Javalin** est léger et suffit pour quelques pages. **Spring Boot** est plus complet et très demandé en entreprise, mais plus long à apprendre. Pour une TUI, regarde **Lanterna**.

## Versions et sources

Les numéros de version changent souvent. Vérifie-les ici avant de démarrer :

- [Versions de sqlite-jdbc](https://github.com/xerial/sqlite-jdbc/releases)
- [Notes de version de JUnit](https://docs.junit.org/6.1.3/release-notes/)
- [Action setup-java](https://github.com/actions/setup-java)
