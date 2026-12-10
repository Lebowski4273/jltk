# jltk (java learning toolkit)

**Deutsch** | [English](README.en.md)

jltk steht für **J**AVA **L**earning **T**ool**k**it. Es ist eine Java-Bibliothek für den Informatikunterricht. Sie bietet zahlreiche Möglichkeiten:  


- **Turtle-Grafiken** in Java: Auf einem Fenster (Klasse *Window*) kann man mit einem Stift (Klasse *Pen*) Bewegungen und Aktionen ausführen, so dass man zeichnen kann.
- **GUI-Bibliothek**: Man kann schnell und einfach grafische Oberflächen erstellen. Elemente der GUI sind Objekte der Klassen *Button*, *Label*, *Table* usw. Sie können ohne komplexen Layoutmanager auf einem Fenster (*Window*) platziert werden.
- **Ereignisbehandlung**: Ereignisse wie ein Mausklick, ein Tastendruck oder ein gedrückter Button sind an Methoden ohne Parameter gebunden, deren Namen man angibt. Listener oder anonyme Klassen braucht man dafür nicht.
- **Datenstrukturen**: Es gibt dynamische Datenstrukturen, wie z.B. *List*, *Queue* oder *Graph*. Die Schnittstellen entsprechen den Vorgaben für das [Abitur in Informatik in NRW](https://www.standardsicherung.schulministerium.nrw.de/zentralabitur-gost/faecher/informatik-gost).
- **Netz-** und **Datenbankklassen**: In den Paketen *net* und *db* findet man Klassen zur Anbindung an Datenbanken und zur Kommunikation im Netzwerk. Auch diese haben die Schnittstellen, die das [Abitur in Informatik in NRW](https://www.standardsicherung.schulministerium.nrw.de/zentralabitur-gost/faecher/informatik-gost) verlangt.
- **Shapes** und **Sprites**: Ähnlich der Bibliothek [Shapes and Sprites (SaS)](http://www.dingemann.de/sas/DokumentationSaS.5.7.pdf) kann man Formen und Sprites erzeugen, bewegen und animieren. Seit der Version vom 8.12.2026 sind die Schnittstellen gleich. Anstelle eines Objekts der Klasse *sas.View* benötigt man ein Objekt der Klasse *jltk.Window*.


Detailliertere Informationen, Beispiele, Aufgaben, Animationen und Unterrichtsreihen findet man unter [jltk.org](https://jltk.org).

Die aktuelle jar-Datei erhält man unter [lib.jltk.org](https://lib.jltk.org).

Die Dokumentation erreicht man unter [doc.jltk.org](https://doc.jltk.org).

Man kann diese Bibliothek mit [BlueJ](https://www.bluej.org) verwenden.

Die Grundidee für *jltk* entstammt dem Projekt [SuM (Stifte und Mäuse)](https://www.mg-werl.de/sum/), das ich jahrelang im Unterricht eingesetzt habe. Es wird aber nicht mehr aktiv weiterentwickelt.

## Pakete

| Paket | Inhalt |
|---|---|
| `jltk` | `App` (Grundlage für Programme mit Fenster und Ereignissen), `Window`, `Pen`, `ColoredPen`, `Keyboard`, `Mouse` |
| `jltk.gui` | `Button`, `Label`, `TextField`, `TextArea`, `PasswordField`, `CheckBox`, `RadioButton`, `ComboBox`, `ListView`, `Table`, `Slider`, `Spinner`, `ProgressBar`, `ProgressIndicator`, `Image`, `Video`, `Separator` |
| `jltk.shape` | Formen wie in *Shapes and Sprites*: `Circle`, `Ellipse`, `Rectangle`, `Polygon`, `Picture`, `Text`, `Sprite`, dazu `Tools` |
| `jltk.struc` | Datenstrukturen des NRW-Zentralabiturs: `List`, `Queue`, `Stack`, `BinaryTree`, `BinarySearchTree`, `ComparableContent`, `Graph`, `Vertex`, `Edge` |
| `jltk.net` | Netzwerkklassen des NRW-Zentralabiturs: `Connection`, `Client`, `Server` |
| `jltk.db` | Datenbankklassen des NRW-Zentralabiturs: `DatabaseConnector`, `QueryResult` (SQLite, MySQL, MariaDB) |
| `jltk.examples` | Beispielprogramme, z. B. ein Echo-Server mit Client |
| `jltk.util` | Hilfsklassen, z. B. `StringFileTools` zum Lesen und Schreiben von Textdateien |

## Voraussetzungen und Einrichtung

Für die Verwendung benötigt man Java und JavaFX.

Am einfachsten gelingt der Start mit [BlueJ](https://www.bluej.org) ab Version 5. BlueJ bringt Java und JavaFX mit, weiter muss nichts installiert werden.

*jltk* lässt sich in BlueJ auf zwei Arten einbinden:

1. Dieses Repository herunterladen und den Ordner in BlueJ als Projekt öffnen. Eigene Klassen legt man im obersten Paket an.
2. jltk als jar-Datei in den Ordner `+libs` des eigenen BlueJ-Projekts legen. Dann steht jltk in diesem Projekt zur Verfügung. Das fertige Archiv gibt es unter <https://lib.jltk.org>. Man kann die jar-Datei auch selbst erzeugen (BlueJ: *Projekt → Als jar-Datei exportieren*).

Für `jltk.db` muss außerdem der passende JDBC-Treiber als jar-Datei in `+libs` liegen:

- SQLite: `sqlite-jdbc`, Download unter [github.com/xerial/sqlite-jdbc/releases](https://github.com/xerial/sqlite-jdbc/releases)
- MySQL: `mysql-connector-j`, Download unter [dev.mysql.com/downloads/connector/j](https://dev.mysql.com/downloads/connector/j/) (als Betriebssystem „Platform Independent“ wählen; die jar-Datei liegt im heruntergeladenen Archiv)
- MariaDB: `mariadb-java-client`, Download unter [mariadb.com/kb/en/library/java](https://mariadb.com/kb/en/library/java)

## Erstes Programm

```java
import jltk.*;
import jltk.gui.*;

public class MeineApp extends App
{
    private Pen stift;
    private Button knopf;

    public MeineApp()
    {
        super(400, 300);                      // Fenster mit Breite 400 und Höhe 300
        this.stift = new Pen();
        this.knopf = new Button(10, 10, 100, 25, "Zeichnen");
        this.knopf.setOnButtonClicked("zeichnen");
    }

    public void zeichnen()
    {
        this.stift.setPosition(200, 150);
        this.stift.drawCircle(50);
    }

    public void onKeyPressed(String pKey)    // wird bei jedem Tastendruck aufgerufen
    {
        if(pKey.equals("c")){
            this.window.clear();
        }
    }
}
```

Erzeugt man in BlueJ ein Objekt von `MeineApp`, öffnet sich das Fenster. Ein Klick auf „Zeichnen“ zeichnet einen Kreis, die Taste `c` löscht die Zeichnung.

Der Ursprung des Koordinatensystems ist die linke obere Ecke des Fensters. Die x-Achse zeigt nach rechts, die y-Achse nach unten.

## Beispiel mit Formen

```java
import jltk.*;
import jltk.shape.*;

public class Ballwurf extends App
{
    private Circle ball;
    private Rectangle boden;

    public Ballwurf()
    {
        super(400, 300);
        this.boden = new Rectangle(0, 280, 400, 20);   // linke obere Ecke (0|280), Breite 400, Höhe 20
        this.boden.setColor("green");
        this.ball = new Circle(180, 20, 20);           // linke obere Ecke (180|20), Radius 20
        this.ball.setColor("red");
    }

    public void fallenLassen()
    {
        while(!this.ball.intersects(this.boden)){
            this.ball.move(0, 2);                      // 2 Pixel nach unten
            this.window.delay(10);
        }
    }

    public void onMouseClicked(int pX, int pY)
    {
        this.ball.moveTo(pX, pY);
    }
}
```

Die Formen werden ohne Fenster-Parameter erzeugt und erscheinen auf dem Fenster der App. Ruft man in BlueJ die Methode `fallenLassen()` auf, fällt der Ball, bis er den Boden berührt. Ein Mausklick setzt ihn an eine neue Stelle. Farben kann man wie in SaS als `java.awt.Color` oder mit `setColor` als Namen angeben.

## Umstieg von *Shapes and Sprites*

Die Klassen in `jltk.shape` verhalten sich wie die gleichnamigen Klassen von SaS. Meist reicht es, die Importe zu ändern:

| SaS | jltk |
|---|---|
| `import sas.*;` | `import jltk.shape.*;` |
| `View` | `Window` (bzw. `App`) |

Einige Dinge sind bewusst anders:

- `Text` verwendet die Schriften *SansSerif*, *Serif* und *Monospaced*, die es auf jedem Rechner gibt (SaS: Arial, Times New Roman).
- Die Dialoge von `Tools` sind JavaFX-Dialoge.
- `Tools.getDirection` liefert für zwei gleiche Punkte 0 (SaS: NaN).
- Zusätzlich gibt es `toFront()`, `toBack()` und `setOpacity(double)`.

### Ein- und Ausgabe (Vergleich zu *sasio*)

Ein eigenes Paket für *sasio* gibt es in jltk nicht. Stattdessen verwendet man die Klassen aus `jltk.gui`. Wie bei SaS kann man sie in einer Schleife abfragen: `clicked()` meldet, ob ein Element seit der letzten Abfrage angeklickt wurde, `enterPressed()`, ob in einem Textfeld Enter gedrückt wurde. Die Schnittstellen passen nicht ganz genau:

| SaS (`sasio`) | jltk |
|---|---|
| `import sasio.*;` | `import jltk.gui.*;` |
| `new Button(x, y, b, h, text, farbe)` | `new Button(x, y, b, h, text)`, Farbe mit `setColor(...)` |
| `new Textfield(x, y, b, h, text, view)` | `new TextField(window, x, y, b, h, text)` |
| `new Label(x, y, b, h, text, farbe)` | `new Label(x, y, b, h, text)`, Farbe mit `setColor(...)` |
| `getButtonText()` | `getText()` |
| `deleteText()` | `clear()` |
| `setLabelText(...)`, `getLabelText()` | `setText(...)`, `getText()` |
| `clicked()`, `enterPressed()`, `getText()` | gleich |
| `setHidden(...)`, `setActivated(...)` | gleich |
| `StringFileTools` | `jltk.util.StringFileTools` |

Anders als bei SaS passt `Label` die Schriftgröße nicht automatisch an die Größe an.

## Unterschiede zu den Originalklassen des NRW-Zentralabiturs

Die Methoden der Vorgaben verhalten sich wie im Original. Ergänzt oder geändert ist Folgendes:

- `List`, `Queue` und `Stack` haben eine Methode `toString()`, die die Elemente durch `;` getrennt ausgibt. Mit `setSeparator(String)` lässt sich das Trennzeichen ändern.
- `Graph.addVertex` ignoriert Knoten ohne ID.
- `DatabaseConnector` wählt die Datenbank selbst: SQLite, wenn keine IP angegeben ist oder der Dateiname auf `.db`, `.db3`, `.sqlite` oder `.sqlite3` endet, sonst MySQL bzw. MariaDB.
- `Client` und `Server` senden und empfangen in UTF-8, damit Umlaute auf allen Rechnern ankommen.

## Dokumentation

Die API-Dokumentation (Javadoc, auf Englisch) liegt im Ordner [`doc`](doc/index.html) und als `doc.zip`. Neu erzeugen lässt sie sich mit `makedoc.sh`, dafür wird ein JavaFX-SDK von <https://openjfx.io> gebraucht:

```sh
./makedoc.sh /pfad/zum/javafx-sdk/lib
```

Meldungen der Bibliothek an ihre Nutzer sind auf Deutsch und beginnen mit `jltk:`.

## Sonstiges

Mit der Entwicklung habe ich im Jahr 2016 begonnen. Das von mir bis dahin im Unterricht verwendete Paket [SuM (Stifte und Mäuse)](https://www.mg-werl.de/sum/) führte nach einem Java-Update zu Grafikfehlern und Fehldarstellungen. In der Corona-Zeit und dem damit verbundenen Distanzunterricht kam die Library *shapes* hinzu. Im Mai 2022 habe ich alles in dem Projekt *jltk* gebündelt und im Schuljahr 2022/23 erstmalig im Unterricht eingesetzt.

## Lizenz

Copyright (C) 2022-2026 Martin Schulte

jltk ist freie Software unter der GNU General Public License, Version 3 oder (nach Wahl) jeder späteren Version. Den vollständigen Text enthält [`LICENSE.txt`](LICENSE.txt).
