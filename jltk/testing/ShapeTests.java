package jltk.testing;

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

import jltk.App;
import jltk.shape.*;

/**
 * Test for the package jltk.shape (Shapes and Sprites).
 * <ul>
 * <li>The constructor shows all kinds of shapes: Rectangle, Circle, Ellipse, Polygon, Picture
 * (with and without transparency, and one with a missing file) and a sprite (car).</li>
 * <li>checkGeometry() checks positions, sizes, directions and collisions automatically and prints
 * the results on the console. The expected values were measured with the original sas.jar (except
 * the direction of the parts of a turned sprite: SaS sets it to the angle of the turn).</li>
 * <li>start() lets the car drive. It turns around when it touches a wall. stop() stops it.</li>
 * <li>Click the yellow ball to change its color, drag the green triangle with the mouse.</li>
 * </ul>
 *
 * @author M. Schulte
 * @version 07.12.2026
 */
public class ShapeTests extends App
{
    private Rectangle leftWall, rightWall;
    private Sprite car;
    private Circle ball;
    private Ellipse egg;
    private Polygon triangle;
    private Picture picture, scaledPicture, missingPicture;
    private boolean running;
    private int errors;

    /**
     * Creates the window with all shapes.
     */
    public ShapeTests()
    {
        super(800, 500);
        this.window.showGrid();

        this.leftWall = new Rectangle(20, 300, 20, 150, java.awt.Color.GRAY);
        this.rightWall = new Rectangle(760, 300, 20, 150, javafx.scene.paint.Color.GRAY);

        // car: body, roof and two wheels
        this.car = new Sprite(new Rectangle(100, 380, 120, 40, java.awt.Color.RED));
        this.car.add(new Rectangle(130, 350, 60, 30, java.awt.Color.ORANGE));
        this.car.add(new Circle(115, 405, 15));
        this.car.add(new Circle(175, 405, 15));

        this.ball = new Circle(50, 50, 30, java.awt.Color.YELLOW);
        this.egg = new Ellipse(150, 40, 50, 80);
        this.egg.setColor("cornflowerblue");
        this.egg.turn(30);

        this.triangle = new Polygon(250, 120, javafx.scene.paint.Color.GREEN);
        this.triangle.add(80, 0);
        this.triangle.add(40, -70);

        this.picture = new Picture(400, 40, "jltk/testing/ball.png");
        this.scaledPicture = new Picture(480, 40, 120, 60, "jltk/testing/ball.png");
        this.scaledPicture.setTransparency(0.5f);
        // file does not exist: a message is printed and a red rectangle is shown
        this.missingPicture = new Picture(630, 40, "jltk/testing/missing.png");
        this.running = false;
    }

    /**
     * The car drives, if start() was called. The ball reacts to clicks, the triangle can be dragged.
     */
    public void act()
    {
        if(this.running){
            this.car.move(3);
            if(this.car.intersects(this.leftWall) || this.car.intersects(this.rightWall)){
                this.car.turn(180);
                this.car.move(3);
            }
        }
        if(this.ball.mouseClicked()){
            this.ball.setColor(new java.awt.Color((int) (Math.random() * 256), (int) (Math.random() * 256), (int) (Math.random() * 256)));
        }
        if(this.triangle.mouseDragged()){
            this.triangle.moveTo(this.triangle.getMouseX() - this.triangle.getShapeWidth() / 2,
                this.triangle.getMouseY() - this.triangle.getShapeHeight() / 2);
        }
    }

    /**
     * The car starts driving.
     */
    public void start()
    {
        this.running = true;
    }

    /**
     * The car stops.
     */
    public void stop()
    {
        this.running = false;
    }

    /**
     * Turns the egg by 15 degrees and the car by pAngle degrees.
     *
     * @param pAngle The angle for the car
     */
    public void turnCar(double pAngle)
    {
        this.egg.turn(15);
        this.car.turn(pAngle);
    }

    /**
     * Hides or shows the car.
     */
    public void toggleCar()
    {
        this.car.setHidden(!this.car.getHidden());
    }

    /**
     * Checks positions, sizes, directions and collisions and prints the results on the console.
     * The expected values were measured with the original library sas.jar. The test shapes are
     * removed afterwards.
     */
    public void checkGeometry()
    {
        this.errors = 0;
        System.out.println("--- jltk.shape: checkGeometry ---");
        Rectangle r = new Rectangle(100, 100, 40, 20);
        this.check("Rectangle new", r, 100, 100, 40, 20, 120, 110, 90);
        r.move(10);
        this.check("move(10) with direction 90", r, 110, 100, 40, 20, 130, 110, 90);
        r.turn(90);
        this.check("turn(90)", r, 120, 90, 20, 40, 130, 110, 180);
        r.move(10);
        this.check("move(10) with direction 180", r, 120, 100, 20, 40, 130, 120, 180);
        r.turnTo(0);
        r.move(10);
        this.check("turnTo(0), move(10)", r, 120, 90, 20, 40, 130, 110, 0);
        r.moveTo(0, 0);
        this.check("moveTo(0, 0)", r, 0, 0, 20, 40, 10, 20, 0);
        r.scale(2, 0.5);
        this.check("scale(2, 0.5)", r, -10, 10, 40, 20, 10, 20, 0);
        r.scaleTo(100, 100);
        this.check("scaleTo(100, 100)", r, -40, -30, 100, 100, 10, 20, 0);
        r.reset();
        this.check("reset()", r, 100, 100, 40, 20, 120, 110, 90);
        r.setDirection(-30);
        this.check("setDirection(-30)", r, 100, 100, 40, 20, 120, 110, 330);

        Circle c = new Circle(10, 10, 20);
        this.check("Circle(10, 10, 20)", c, 10, 10, 40, 40, 30, 30, 90);
        Polygon p = new Polygon(200, 200);
        p.add(50, 0);
        p.add(0, 40);
        this.check("Polygon with 3 points", p, 200, 200, 50, 40, 225, 220, 90);

        Rectangle a = new Rectangle(0, 0, 10, 10);
        Rectangle b = new Rectangle(5, 5, 10, 10);
        Rectangle d = new Rectangle(2, 2, 3, 3);
        Rectangle e = new Rectangle(10, 0, 10, 10);
        this.check("intersects (overlapping)", a.intersects(b), true);
        this.check("intersects (touching border only)", a.intersects(e), false);
        this.check("contains (inside)", a.contains(d), true);
        this.check("contains (overlapping)", a.contains(b), false);
        this.check("contains(5, 5)", a.contains(5, 5), true);
        b.setHidden(true);
        this.check("intersects (hidden)", a.intersects(b), false);

        Sprite s = new Sprite();
        Rectangle part1 = new Rectangle(100, 100, 20, 20);
        Circle part2 = new Circle(130, 100, 10);
        s.add(part1);
        s.add(part2);
        this.check("Sprite with 2 parts", s, 100, 100, 50, 20, 125, 110, 90);
        s.move(10, 5);
        this.check("Sprite move(10, 5)", s, 110, 105, 50, 20, 135, 115, 90);
        s.turn(90);
        this.check("Sprite turn(90)", s, 125, 90, 20, 50, 135, 115, 180);
        this.check("  part 1 after turn", part1, 125, 90, 20, 20, 135, 100, 180);
        this.check("  part 2 after turn", part2, 125, 120, 20, 20, 135, 130, 180);
        this.check("Sprite intersects its part", s.intersects(part1), true);

        Rectangle original = new Rectangle(10, 10, 30, 30);
        Rectangle copy = original.clone();
        copy.move(5, 5);
        this.check("clone is independent", original, 10, 10, 30, 30, 25, 25, 90);

        Shapes[] testShapes = {r, c, p, a, b, d, e, s, original, copy};
        for(Shapes shape : testShapes){
            shape.remove();
        }
        if(this.errors == 0){
            System.out.println("All checks passed.");
        }else{
            System.out.println(this.errors + " checks FAILED.");
        }
    }

    /**
     * Compares the geometry of pShape with the expected values. (For internal use)
     */
    private void check(String pName, Shapes pShape, double pX, double pY, double pWidth, double pHeight,
                       double pCenterX, double pCenterY, double pDirection)
    {
        boolean ok = near(pShape.getShapeX(), pX) && near(pShape.getShapeY(), pY)
            && near(pShape.getShapeWidth(), pWidth) && near(pShape.getShapeHeight(), pHeight)
            && near(pShape.getCenterX(), pCenterX) && near(pShape.getCenterY(), pCenterY)
            && near(pShape.getDirection(), pDirection);
        if(ok){
            System.out.println("ok      " + pName);
        }else{
            this.errors++;
            System.out.println("FAILED  " + pName + ": x=" + pShape.getShapeX() + " y=" + pShape.getShapeY()
                + " width=" + pShape.getShapeWidth() + " height=" + pShape.getShapeHeight()
                + " center=(" + pShape.getCenterX() + "|" + pShape.getCenterY() + ") direction=" + pShape.getDirection());
        }
    }

    /**
     * Compares a boolean result with the expected value. (For internal use)
     */
    private void check(String pName, boolean pResult, boolean pExpected)
    {
        if(pResult == pExpected){
            System.out.println("ok      " + pName);
        }else{
            this.errors++;
            System.out.println("FAILED  " + pName + ": " + pResult);
        }
    }

    /**
     * Returns true, if the two values differ by less than 0.001. (For internal use)
     */
    private static boolean near(double pValue, double pExpected)
    {
        return Math.abs(pValue - pExpected) < 0.001;
    }
}
