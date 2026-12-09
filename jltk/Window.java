
package jltk;

/*
This file is part of jltk (java learning toolkit). 
Copyright (C) 2022-2026 Martin Schulte

This program is free software; you can redistribute it and/or 
modify it under the terms of the GNU General Public License 
as published by the Free Software Foundation; either version 2 
of the License, or (at your option) any later version. 

This program is distributed in the hope that it will be useful, 
but WITHOUT ANY WARRANTY; without even the implied warranty of 
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the 
GNU General Public License for more details. 

You should have received a copy of the GNU General Public License 
along with this program; if not, write to the Free Software 
Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301, USA. 

This file is subject to the Classpath exception as provided in the  
LICENSE.txt file that accompanied this code.
 */
// Swing (we need a JFrame) to avoid to run this as JavaFx application
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.Dimension;

// Everything inside the JFrame is JavaFX
import javax.swing.JPanel;
import javafx.collections.ObservableList;
import javafx.application.Platform;
import java.util.concurrent.CountDownLatch;
import javafx.embed.swing.JFXPanel;
import javafx.scene.layout.Pane;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.shape.*;
import javafx.scene.Group;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;
import javafx.scene.paint.*;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.geometry.Insets;
// JavaFX events
import javafx.event.*;
import javafx.beans.value.*;
import javafx.scene.input.*;
import javafx.animation.*;

// Utils

/**
 * An object of this class is a window of a graphical user interface (gui). On this window you can draw
 * with a pen or place gui elements like buttons, text fields, ... (see the class App for more information
 * on how to use gui elements).
 * <p>The window uses a coordinate system: the origin is the upper left corner of the window, the x-axis
 * points to the right, the y-axis points down.</p>
 *
 * @author M. Schulte
 * @version 09.12.2026
 */
public class Window
{
    // Attribute
    // volatile: these attributes are written by the JavaFX thread or the main thread and read by the other one
    /** The first created window. */
    public static volatile Window firstWindow;
    /** The window, which was created or focused last (used by Mouse). */
    public static volatile Window topWindow;
    protected volatile App appInstance;
    protected static int windowID;

    private JFrame jFrame ;
    private JPanel jPanel;

    private Scene scene;
    /** The canvas, on which the pens draw. */
    public Canvas canvas;
    private Pane rootPane;

    protected static String defaultFrameTitle = "jltk-window";

    // Mouse, Keyboard
    protected volatile double mouseX, mouseY;
    protected volatile boolean isMouseButtonDown = false;
    protected volatile int buttonNumber;
    protected volatile boolean wasDoubleClick = false;

    protected volatile boolean hasFocus = false;

    private AnimationTimer timer;

    private volatile Color bgColor = Color.WHITE;

    //Grid
    /** The horizontal distance between two lines of the grid (see showGrid()). */
    public int gridXTicks = 25;
    /** The vertical distance between two lines of the grid (see showGrid()). */
    public int gridYTicks = 25;
    private Group grid; // all lines and labels of the grid (null, if the grid was never shown)

    /**
     * Creates a window that fills the entire screen.
     */
    public Window()
    {
        this(0, 0, -1, -1, defaultFrameTitle+" " + (windowID + 1));
    }

    /**
     * Creates a window with the specified size and the specified position.
     *
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the window
     * @param pHeight The height of the window
     */
    public Window(int pLeft, int pTop, int pWidth, int pHeight){
        this(pLeft, pTop, pWidth, pHeight, defaultFrameTitle+" " + (windowID + 1));
    }

    /**
     * Creates a window with the specified size.
     *
     * @param pWidth The width of the window
     * @param pHeight The height of the window
     */
    public Window(int pWidth, int pHeight){
        this(0, 0, pWidth, pHeight, defaultFrameTitle+" " + (windowID + 1));
    }

    /**
     * Creates a window with the specified size, the specified position and the specified title.
     *
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the window
     * @param pHeight The height of the window
     * @param pName The window title
     */
    public  Window(int pLeft, int pTop, int pWidth, int pHeight, String pName){
        Platform.setImplicitExit(false);
        if (Window.firstWindow == null){
            Window.firstWindow = this; 
        }
        // Init JFrame, then init FX
        this.initSwing(pLeft, pTop, pWidth, pHeight, pName);
        windowID++;
        Window.topWindow = this;
    }

    // 
    /**
     * Creates a JFrame with the specified position, size and title. The frame holds the JavaFX
     * content of the window. So the window can be created like every other object (new Window())
     * and the program does not have to be a JavaFX application. (For internal use)
     */
    private void initSwing(int pLeft, int pTop, int pWidth, int pHeight, String pName){
        jFrame = new JFrame(pName);
        Dimension dimension;
        // Fullscreen
        if (pWidth == -1){
            dimension = jFrame.getToolkit().getScreenSize();
            pWidth = dimension.width;
            pHeight = dimension.height;
        }else{
            dimension = new Dimension(pWidth, pHeight);
        }
        this.jPanel = (JPanel) jFrame.getContentPane();
        //Fix Panel to correct width and height

        this.jPanel.setPreferredSize(dimension);

        this.jFrame.pack();
        //this.jFrame.setLayout(null);
        this.jFrame.setLocation(pLeft,pTop);

        this.jFrame.setVisible(true);
        //jFrame.setSize(this.getWidth() - panel.getVisibleRect().width + pWidth, this.getHeight() - panel.getVisibleRect().height + pHeight);
        this.jFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE );
        // set JFrame events
        this.jFrame.addWindowListener(new java.awt.event.WindowAdapter(){
                @Override
                public void windowClosing(java.awt.event.WindowEvent e)
                {
                    closeWindow();
                }
            });  
        JFXPanel jFXPanel = new JFXPanel();
        jFXPanel.setOpaque(true);
        this.jFrame.add(jFXPanel);
        jFXPanel.addFocusListener(new java.awt.event.FocusAdapter() {
                /**
                 * {@inheritDoc}
                 */
                @Override
                public void focusGained(java.awt.event.FocusEvent e) {
                    Window.topWindow = Window.this;
                    Window.this.hasFocus = true;
                    // Like all other events, onFocusGained runs on the JavaFX thread.
                    App app = Window.this.appInstance;
                    if(app != null){
                        jltk.util.FxThread.run(() -> app.onFocusGained());
                    }
                }

                public void focusLost(java.awt.event.FocusEvent e)
                {
                    Window.topWindow = Window.this;
                    Window.this.hasFocus = false;
                    App app = Window.this.appInstance;
                    if(app != null){
                        jltk.util.FxThread.run(() -> app.onFocusLost());
                    }
                }
            });
        // Start init for fx components and wait until ready. FxThread.runAndWait also works,
        // if the window is created inside an event method (JavaFX application thread).
        jltk.util.FxThread.runAndWait(() -> this.initFx(jFXPanel));
    }

    /**
     * Creates the JavaFX components of the window. (For internal use)
     */
    private void initFx(JFXPanel pPanel){
        pPanel.setOpaque(false); //non Transparent
        this.rootPane = new Pane();
        this.canvas = new Canvas(this.jFrame.getWidth(), this.jFrame.getHeight());
        this.scene = new Scene(this.rootPane, this.jFrame.getWidth(), this.jFrame.getHeight());
        // The canvas (drawings of the pens) always has the size of the inner area of the window.
        this.canvas.widthProperty().bind(this.scene.widthProperty());
        this.canvas.heightProperty().bind(this.scene.heightProperty());
        // A visible grid is rebuilt, if the size of the window changes.
        this.scene.widthProperty().addListener((observable, oldValue, newValue) -> this.rebuildGridIfVisible());
        this.scene.heightProperty().addListener((observable, oldValue, newValue) -> this.rebuildGridIfVisible());
        this.setColor(this.bgColor);
        // set JavaFX events
        // Mouse: Set Mouse properties and invoke methods, if there is an object of a subclass of
        // app class.
        this.scene.setOnMousePressed(new EventHandler<MouseEvent>(){
                public void handle (MouseEvent mouseEvent) {
                    Window.this.setMousePosition(mouseEvent);
                    Window.this.setMouseButton(mouseEvent);
                    Window.this.isMouseButtonDown = true;
                    App app = Window.this.appInstance;
                    if(app != null){
                        app.onMousePressed((int) mouseEvent.getX(), (int) mouseEvent.getY());
                    }
                }
            });
        this.scene.setOnMouseReleased(new EventHandler<MouseEvent>(){
                public void handle (MouseEvent mouseEvent) {
                    Window.this.setMousePosition(mouseEvent);   
                    Window.this.isMouseButtonDown = false;
                    App app = Window.this.appInstance;
                    if(app != null){
                        app.onMouseReleased((int) mouseEvent.getX(), (int) mouseEvent.getY());
                    }
                }
            });
        this.scene.setOnMouseClicked(new EventHandler<MouseEvent>(){
                public void handle (MouseEvent mouseEvent) {
                    if (mouseEvent.getClickCount()%2 == 0) {
                        Window.this.wasDoubleClick = true;
                        App app = Window.this.appInstance;
                        if(app != null){
                            app.onMouseDoubleClicked((int) mouseEvent.getX(), (int) mouseEvent.getY());
                        }
                    }else{
                        Window.this.wasDoubleClick = false;
                        App app = Window.this.appInstance;
                        if(app != null){
                            app.onMouseClicked((int) mouseEvent.getX(), (int) mouseEvent.getY());
                        }
                    }
                    Window.this.setMousePosition(mouseEvent);
                    Window.this.setMouseButton(mouseEvent);
                    Window.this.isMouseButtonDown = false;  
                }
            });
        this.scene.setOnMouseDragged(new EventHandler<MouseEvent>(){
                public void handle (MouseEvent mouseEvent) {
                    Window.this.setMousePosition(mouseEvent);
                    Window.this.setMouseButton(mouseEvent);
                    Window.this.isMouseButtonDown = true;
                    App app = Window.this.appInstance;
                    if(app != null){
                        app.onMouseDragged((int) mouseEvent.getX(), (int) mouseEvent.getY());
                    }
                }
            });
        this.scene.setOnMouseMoved(new EventHandler<MouseEvent>(){
                public void handle (MouseEvent mouseEvent) {
                    Window.this.setMousePosition(mouseEvent);
                    Window.this.isMouseButtonDown = false;
                    App app = Window.this.appInstance;
                    if(app != null){
                        app.onMouseMoved((int) mouseEvent.getX(), (int) mouseEvent.getY());
                    }
                }
            });
        // Keyboard
        this.scene.setOnKeyPressed(new EventHandler<KeyEvent>(){
                public void handle(KeyEvent keyEvent){
                    String key = Keyboard.keyPressed(keyEvent.getCode());
                    App app = Window.this.appInstance;
                    if(app != null){
                        app.onKeyPressed(key);
                    }
                }
            });
        this.scene.setOnKeyReleased(new EventHandler<KeyEvent>(){
                public void handle(KeyEvent keyEvent){
                    String key = Keyboard.keyReleased(keyEvent.getCode());
                    if(Window.this.appInstance != null){
                        Window.this.appInstance.onKeyReleased(key);
                    }
                }
            });
        // The AnimationTimer calls act() of the app once per frame (about 60 times per second).
        // Everything drawn inside act() becomes visible together at the end of act() ("buffered drawing").
        this.timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                // Only the window of an app has an appInstance, so act() runs once per frame,
                // no matter how many windows were created before.
                if(Window.this.appInstance != null){
                    Window.this.appInstance.act();
                }

            }
        };
        this.timer.start();
        // Put all together
        this.rootPane.getChildren().add(this.canvas);
        pPanel.setScene(scene);
        pPanel.requestFocusInWindow();
    }

    /**
     * Pauses the program for the specified number of milliseconds.
     *
     * @param pMilliseconds The duration of the pause in milliseconds
     */
    public void delay(long pMilliseconds)
    {
        try
        {
            Thread.sleep(pMilliseconds);
        }
        catch (InterruptedException e)
        {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Adds a JavaFX node to the window. This method is mainly for internal use, but you can add
     * any javafx.scene.Node object to the window.
     *
     * @param pComponent The node to be placed on the window
     */
    public void addComponent(Node pComponent){
        jltk.util.FxThread.run(() -> this.rootPane.getChildren().add(pComponent));
    }

    /**
     * Removes a JavaFX node from the window. This method is mainly for internal use (e.g. by the
     * shapes of the package jltk.shape). If the node is not on the window, nothing happens.
     *
     * @param pComponent The node to be removed from the window
     */
    public void removeComponent(Node pComponent){
        jltk.util.FxThread.run(() -> this.rootPane.getChildren().remove(pComponent));
    }

    //////////////////////////////////
    //// called from Eventhandler ////
    //////////////////////////////////

    // close window
    private void closeWindow()
    {
        this.jFrame.dispose();
        if(this.timer != null){
            this.timer.stop();
        }
        // The program ends, if the window of the app is closed. Without an app
        // the program ends, if the first window is closed.
        if (this.appInstance != null || (App.theApp == null && this == Window.firstWindow)){
            System.exit(0);
        }
    }

    ///////////////////////////////
    //// set- and get-methods /////
    ///////////////////////////////   

    /**
     * Returns the height of this window.
     *
     * @return The height of this window
     */
    public int getHeight(){
        //return jFrame.getHeight();
        return this.jPanel.getHeight();
    }

    /**
     * Returns the width of this window.
     *
     * @return The width of this window
     */
    public int getWidth(){
        //return jFrame.getWidth();
        return this.jPanel.getWidth();
    }

    /**
     * Returns the current x-coordinate of the mouse.
     *
     * @return The x-coordinate of the mouse
     */
    protected double getMouseX(){
        return this.mouseX;
    }

    /**
     * Returns the current y-coordinate of the mouse.
     *
     * @return The y-coordinate of the mouse
     */
    protected double getMouseY(){
        return this.mouseY;
    }

    // Called by a mouse event. Sets the instance variable to the current mouse position.
    private void setMousePosition(MouseEvent pMouseEvent){
        this.mouseX = pMouseEvent.getX();
        this.mouseY = pMouseEvent.getY();

    }

    // Called by a mouse event. Sets the used mouse button of the specified event.
    private void setMouseButton(MouseEvent pMouseEvent){
        this.buttonNumber = 1;
        if(pMouseEvent.getButton() == MouseButton.MIDDLE) this.buttonNumber = 2;
        if(pMouseEvent.getButton() == MouseButton.SECONDARY) this.buttonNumber = 3;
    }

    /**
     * Changes the background color of the window to the specified color.
     *
     * @param pColor The new background color
     */
    public void setColor(Color pColor){
        if(pColor == null){
            return;
        }
        this.bgColor = pColor;
        jltk.util.FxThread.run(() -> this.rootPane.setBackground(new Background(new BackgroundFill(pColor, CornerRadii.EMPTY, Insets.EMPTY))));
    }

    /**
     * Changes the background color of the window to the specified RGB color.
     *
     * @param pRed The red part (between 0 and 1)
     * @param pGreen The green part (between 0 and 1)
     * @param pBlue The blue part (between 0 and 1)
     */
    public void setColor(double pRed, double pGreen, double pBlue)
    {
        this.setColor(Color.color(pRed, pGreen, pBlue));
    }

    /**
     * Changes the background color of the window. As parameter you can use the name of a color, e.g. "blue", "red", "lightgreen" or "aliceblue"
     * (all color names of the JavaFX class javafx.scene.paint.Color), or a web color like "#ff8800".
     *
     * @param pColor The new background color
     */
    public void setColor(String pColor)
    {
        try{ 
            Color lColor = javafx.scene.paint.Color.web(pColor.trim()); // color name or web color like "#ff8800"
            if(lColor != null){
                this.setColor(lColor);

            }
        }catch(Exception e){
            System.out.println("jltk: \"" + pColor + "\" ist keine gültige Farbe (setColor).");
        }
    }

    /**
     * Returns the current background color of this window.
     *
     * @return The background color
     */
    public Color getColor(){
        return this.bgColor;
    }

    // For internal use
    private Pane getRootPane(){
        return rootPane;
    }

    /**
     * Returns true, if this window currently has the focus.
     *
     * @return true, if this window has the focus
     */
    public boolean hasFocus(){
        return this.hasFocus;
    }

    /**
     * Specifies whether this window always stays in front of all other windows.
     *
     * @param pOnTop true: the window always stays in front, false: normal behaviour
     */
    public void alwaysOnTop(boolean pOnTop){
        SwingUtilities.invokeLater(() -> this.jFrame.setAlwaysOnTop(pOnTop));
    }

    /**
     * Moves this window to the front of all other windows.
     *
     */
    public void toFront(){
        SwingUtilities.invokeLater(() -> {
                this.jFrame.toFront();
                this.jFrame.repaint();
            });
    }

    /**
     * Removes all drawings made by a pen from this window.
     *
     */
    public void clear(){
        jltk.util.FxThread.run(() -> this.canvas.getGraphicsContext2D().clearRect(0, 0, this.canvas.getWidth(), this.canvas.getHeight()));
    }

    /**
     * Returns the GraphicsContext of the canvas. Used by the pens. (For internal use)
     *
     */
    protected GraphicsContext g(){
        return canvas.getGraphicsContext2D();
    }  

    /**
     * Sets the app (object of a subclass of App), which uses this window. (For internal use)
     *
     * @param pInstance The app
     */
    protected void setAppInstance(App pInstance){
        this.appInstance = pInstance;
    }

    /**
     * Returns the window, which is used by the constructors of the gui elements without a window parameter.
     * If there is an instance of a subclass of App, this is the window of this app. Otherwise it is
     * the last created window.
     *
     * @return The default window
     * @throws IllegalStateException If there is no window yet.
     */
    public static Window getDefaultWindow(){
        if(App.theApp != null && App.theApp.window != null){
            return App.theApp.window;
        }
        if(Window.topWindow != null){
            return Window.topWindow;
        }
        throw new IllegalStateException("jltk: Es gibt noch kein Fenster. Erzeuge zuerst ein Window oder eine Unterklasse von App.");
    }

    /**
     * Shows a grid with labeled lines on this window, which helps to find coordinates. You can change
     * the distance between two lines with the attributes gridXTicks and gridYTicks (before calling
     * this method). The grid does not react to the mouse, so gui elements below it can still be used.
     *
     */
    public void showGrid(){
        jltk.util.FxThread.run(() -> {
                if(this.grid == null){
                    this.grid = new Group();
                    this.grid.setMouseTransparent(true);
                    this.rootPane.getChildren().add(this.grid);
                }
                this.buildGrid();
                this.grid.setVisible(true);
                this.grid.toFront();
            });
    }

    /**
     * Hides the grid.
     *
     */
    public void hideGrid(){
        jltk.util.FxThread.run(() -> {
                if(this.grid != null){
                    this.grid.setVisible(false);
                }
            });
    }

    /**
     * Puts the grid in the foreground. (For internal use)
     *
     */
    protected void gridToFront(){
        jltk.util.FxThread.run(() -> {
                if(this.grid != null){
                    this.grid.toFront();
                }
            });
    }

    /**
     * Creates the lines and labels of the grid for the current size of the window.
     * Must be called on the JavaFX thread. (For internal use)
     */
    private void buildGrid(){
        this.grid.getChildren().clear();
        double width = this.scene.getWidth();
        double height = this.scene.getHeight();
        int xTicks = Math.max(5, this.gridXTicks);
        int yTicks = Math.max(5, this.gridYTicks);
        Font font = Font.font(Font.getDefault().getFamily(), FontWeight.LIGHT, 10);
        for(int i = 0; i < width; i = i + xTicks){
            Line vLine = new Line(i, 0, i, height);
            vLine.setStroke(Color.GRAY);
            Text label = new Text(i + 1, 10, i + "");
            label.setFont(font);
            this.grid.getChildren().addAll(vLine, label);
        }
        for(int i = yTicks; i < height; i = i + yTicks){
            Line hLine = new Line(0, i, width, i);
            hLine.setStroke(Color.GRAY);
            Text label = new Text(0, i + 10, i + "");
            label.setFont(font);
            this.grid.getChildren().addAll(hLine, label);
        }
    }

    /**
     * Rebuilds the grid after the size of the window has changed, if it is visible. (For internal use)
     */
    private void rebuildGridIfVisible(){
        if(this.grid != null && this.grid.isVisible()){
            this.buildGrid();
        }
    }

    /**
     * Sets the title of this window.
     *
     * @param pTitle The new window title
     */
    public void setTitle(String pTitle){
        SwingUtilities.invokeLater(() -> this.jFrame.setTitle(pTitle));
    }

}
