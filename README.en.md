# jltk (java learning toolkit)

[Deutsch](README.md) | **English**

jltk stands for **J**AVA **L**earning **T**ool**k**it. It is a Java library for teaching computer science. It offers many possibilities:

- **Turtle graphics** in Java: On a window (class *Window*) a pen (class *Pen*) moves and performs actions, so you can draw.
- **GUI library**: You can create graphical user interfaces quickly and easily. The elements of the GUI are objects of the classes *Button*, *Label*, *Table* and so on. They are placed on a window (*Window*) without a complex layout manager.
- **Event handling**: Events such as a mouse click, a key press or a clicked button are bound to methods without parameters whose names you specify. You need neither listeners nor anonymous classes.
- **Data structures**: There are dynamic data structures such as *List*, *Queue* or *Graph*. Their interfaces follow the specifications for the [computer science Abitur in North Rhine-Westphalia (NRW)](https://www.standardsicherung.schulministerium.nrw.de/zentralabitur-gost/faecher/informatik-gost).
- **Network** and **database classes**: The packages *net* and *db* contain classes for connecting to databases and for communicating over a network. They also have the interfaces required for the [computer science Abitur in NRW](https://www.standardsicherung.schulministerium.nrw.de/zentralabitur-gost/faecher/informatik-gost).
- **Shapes** and **sprites**: Similar to the library [Shapes and Sprites (SaS)](http://www.dingemann.de/sas/DokumentationSaS.5.7.pdf) you can create, move and animate shapes and sprites. Since the version of 8 December 2026 the interfaces are the same. Instead of an object of the class *sas.View* you need an object of the class *jltk.Window*.

More detailed information, examples, exercises, animations and teaching units are available at [jltk.org](https://jltk.org) (in German).

The current jar file is available at [lib.jltk.org](https://lib.jltk.org).

The documentation is available at [doc.jltk.org](https://doc.jltk.org).

You can use this library with [BlueJ](https://www.bluej.org).

The basic idea for *jltk* comes from the project [SuM (Stifte und Mäuse)](https://www.mg-werl.de/sum/), which I used in my lessons for many years. It is no longer actively developed.

## Packages

| Package | Content |
|---|---|
| `jltk` | `App` (base for programs with a window and events), `Window`, `Pen`, `ColoredPen`, `Keyboard`, `Mouse` |
| `jltk.gui` | `Button`, `Label`, `TextField`, `TextArea`, `PasswordField`, `CheckBox`, `RadioButton`, `ComboBox`, `ListView`, `Table`, `Slider`, `Spinner`, `ProgressBar`, `ProgressIndicator`, `Image`, `Video`, `Separator` |
| `jltk.shape` | Shapes like in *Shapes and Sprites*: `Circle`, `Ellipse`, `Rectangle`, `Polygon`, `Picture`, `Text`, `Sprite`, and `Tools` |
| `jltk.struc` | Data structures of the NRW Zentralabitur: `List`, `Queue`, `Stack`, `BinaryTree`, `BinarySearchTree`, `ComparableContent`, `Graph`, `Vertex`, `Edge` |
| `jltk.net` | Network classes of the NRW Zentralabitur: `Connection`, `Client`, `Server` |
| `jltk.db` | Database classes of the NRW Zentralabitur: `DatabaseConnector`, `QueryResult` (SQLite, MySQL, MariaDB) |
| `jltk.examples` | Example programs, e.g. an echo server with a client |
| `jltk.util` | Helper classes, e.g. `StringFileTools` for reading and writing text files |

## Requirements and setup

You need Java and JavaFX.

The easiest way to start is [BlueJ](https://www.bluej.org) version 5 or later. BlueJ includes Java and JavaFX, so nothing else has to be installed.

There are two ways to use *jltk* in BlueJ:

1. Download this repository and open the folder as a project in BlueJ. Create your own classes in the top-level package.
2. Put jltk as a jar file into the folder `+libs` of your BlueJ project. Then jltk is available in this project. The ready-made archive is available at <https://lib.jltk.org>. You can also create the jar file yourself (BlueJ: *Project → Export as jar file*).

For `jltk.db` the matching JDBC driver also has to be in `+libs` as a jar file:

- SQLite: `sqlite-jdbc`, download at [github.com/xerial/sqlite-jdbc/releases](https://github.com/xerial/sqlite-jdbc/releases)
- MySQL: `mysql-connector-j`, download at [dev.mysql.com/downloads/connector/j](https://dev.mysql.com/downloads/connector/j/) (choose "Platform Independent" as operating system; the jar file is inside the downloaded archive)
- MariaDB: `mariadb-java-client`, download at [mariadb.com/kb/en/library/java](https://mariadb.com/kb/en/library/java)

## A first program

```java
import jltk.*;
import jltk.gui.*;

public class MyApp extends App
{
    private Pen pen;
    private Button button;

    public MyApp()
    {
        super(400, 300);                      // window with width 400 and height 300
        this.pen = new Pen();
        this.button = new Button(10, 10, 100, 25, "Draw");
        this.button.setOnButtonClicked("draw");
    }

    public void draw()
    {
        this.pen.setPosition(200, 150);
        this.pen.drawCircle(50);
    }

    public void onKeyPressed(String pKey)    // is called whenever a key is pressed
    {
        if(pKey.equals("c")){
            this.window.clear();
        }
    }
}
```

When you create an object of `MyApp` in BlueJ, the window opens. A click on "Draw" draws a circle, and the key `c` clears the drawing.

The origin of the coordinate system is the upper left corner of the window. The x-axis points to the right, the y-axis points down.

## Example with shapes

```java
import jltk.*;
import jltk.shape.*;

public class BallDrop extends App
{
    private Circle ball;
    private Rectangle ground;

    public BallDrop()
    {
        super(400, 300);
        this.ground = new Rectangle(0, 280, 400, 20);  // upper left corner (0|280), width 400, height 20
        this.ground.setColor("green");
        this.ball = new Circle(180, 20, 20);           // upper left corner (180|20), radius 20
        this.ball.setColor("red");
    }

    public void drop()
    {
        while(!this.ball.intersects(this.ground)){
            this.ball.move(0, 2);                      // 2 pixels down
            this.window.delay(10);
        }
    }

    public void onMouseClicked(int pX, int pY)
    {
        this.ball.moveTo(pX, pY);
    }
}
```

The shapes are created without a window parameter and appear on the window of the app. If you call the method `drop()` in BlueJ, the ball falls until it touches the ground. A mouse click puts it at a new position. As in SaS, colors can be given as `java.awt.Color` or as names with `setColor`.

## Switching from *Shapes and Sprites*

The classes in `jltk.shape` behave like the SaS classes with the same names. Usually you only have to change the imports:

| SaS | jltk |
|---|---|
| `import sas.*;` | `import jltk.shape.*;` |
| `View` | `Window` (or `App`) |

A few things are different on purpose:

- `Text` uses the fonts *SansSerif*, *Serif* and *Monospaced*, which exist on every computer (SaS: Arial, Times New Roman).
- The dialogs of `Tools` are JavaFX dialogs.
- `Tools.getDirection` returns 0 for two equal points (SaS: NaN).
- There are additional methods `toFront()`, `toBack()` and `setOpacity(double)`.

### Input and output (*sasio*)

jltk has no separate package for *sasio*. Instead you use the classes of `jltk.gui`. As in SaS, you can check them in a loop: `clicked()` tells whether an element was clicked since the last call, `enterPressed()` whether enter was pressed in a text field. The interfaces do not match exactly:

| SaS (`sasio`) | jltk |
|---|---|
| `import sasio.*;` | `import jltk.gui.*;` |
| `new Button(x, y, w, h, text, color)` | `new Button(x, y, w, h, text)`, color with `setColor(...)` |
| `new Textfield(x, y, w, h, text, view)` | `new TextField(window, x, y, w, h, text)` |
| `new Label(x, y, w, h, text, color)` | `new Label(x, y, w, h, text)`, color with `setColor(...)` |
| `getButtonText()` | `getText()` |
| `deleteText()` | `clear()` |
| `setLabelText(...)`, `getLabelText()` | `setText(...)`, `getText()` |
| `clicked()`, `enterPressed()`, `getText()` | the same |
| `setHidden(...)`, `setActivated(...)` | the same |
| `StringFileTools` | `jltk.util.StringFileTools` |

Unlike in SaS, `Label` does not adjust its font size to its size automatically.

## Differences to the original classes of the NRW Zentralabitur

The methods of the specification behave like the originals. These things are added or changed:

- `List`, `Queue` and `Stack` have a method `toString()` that lists the elements separated by `;`. `setSeparator(String)` changes the separator.
- `Graph.addVertex` ignores vertices without an ID.
- `DatabaseConnector` picks the database itself: SQLite if no IP is given or the file name ends with `.db`, `.db3`, `.sqlite` or `.sqlite3`, otherwise MySQL or MariaDB.
- `Client` and `Server` send and receive in UTF-8, so umlauts arrive correctly on every computer.

## Documentation

The API documentation (Javadoc) is in the folder [`doc`](doc/index.html) and in `doc.zip`. You can rebuild it with `makedoc.sh`, which needs a JavaFX SDK from <https://openjfx.io>:

```sh
./makedoc.sh /path/to/javafx-sdk/lib
```

The library's messages to its users are in German and start with `jltk:`.

## Miscellaneous

I started the first development in 2016. The package I had been using in lessons, [SuM (Stifte und Mäuse)](https://www.mg-werl.de/sum/), caused graphics errors and display problems after a Java update. During the Covid period and the remote teaching that came with it, the library *shapes* was added. In May 2022 I combined everything in the project *jltk* and used it in class for the first time in the school year 2022/23.

## License

Copyright (C) 2022-2026 Martin Schulte

jltk is free software under the GNU General Public License, version 3 or (at your option) any later version. The full text is in [`LICENSE.txt`](LICENSE.txt).
