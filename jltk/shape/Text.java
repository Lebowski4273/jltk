package jltk.shape;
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
import jltk.Window;
import jltk.util.FxThread;

/**
 * A text on the window, which can be moved, turned and scaled like every other shape.
 * The position (pX, pY) is the upper left corner of the text.
 * <p>
 * Like in the library "Shapes and Sprites" (SaS) the text lies on a rectangle (the shape).
 * Its color (setColor) and transparency (setTransparency) belong to this rectangle, which is
 * completely transparent at the beginning. The text itself is always opaque and has its own
 * color (setFontColor). The default font is a bold serif font with size 24.
 * </p>
 * <p>Example:</p>
 * <pre>
 * Text points = new Text(10, 10, "Punkte: 0");
 * points.setFontSansSerif(true, 18);
 * points.setText("Punkte: 5");
 * </pre>
 * <p>The behaviour corresponds to the class Text of the library "Shapes and Sprites" (SaS).
 * SaS uses the fonts Arial and Times New Roman, jltk uses the fonts SansSerif and Serif of
 * JavaFX, which exist on every computer.</p>
 *
 * @author M. Schulte
 * @version 08.12.2026
 */
public class Text extends Shapes
{
    private String text;
    private java.awt.Color fontColor;
    private String fontFamily;
    private boolean fontBold;
    private double fontSize;

    private javafx.scene.shape.Path background;    // the rectangle (shape)
    private javafx.scene.text.Text fxText;        // the text

    /**
     * Creates a black text at the specified position on the default window.
     *
     * @param pX The x-coordinate of the upper left corner
     * @param pY The y-coordinate of the upper left corner
     * @param pText The text
     */
    public Text(double pX, double pY, String pText)
    {
        this(Window.getDefaultWindow(), pX, pY, pText, java.awt.Color.BLACK);
    }

    /**
     * Creates a text with the specified font color at the specified position on the default window.
     *
     * @param pX The x-coordinate of the upper left corner
     * @param pY The y-coordinate of the upper left corner
     * @param pText The text
     * @param pFontColor The color of the text
     */
    public Text(double pX, double pY, String pText, java.awt.Color pFontColor)
    {
        this(Window.getDefaultWindow(), pX, pY, pText, pFontColor);
    }

    /**
     * Creates a text with the specified font color at the specified position on the default window.
     *
     * @param pX The x-coordinate of the upper left corner
     * @param pY The y-coordinate of the upper left corner
     * @param pText The text
     * @param pFontColor The color of the text
     */
    public Text(double pX, double pY, String pText, javafx.scene.paint.Color pFontColor)
    {
        this(Window.getDefaultWindow(), pX, pY, pText, toAwtColor(pFontColor));
    }

    /**
     * Creates a black text at the specified position on the specified window.
     *
     * @param pWindow The window for this text
     * @param pX The x-coordinate of the upper left corner
     * @param pY The y-coordinate of the upper left corner
     * @param pText The text
     */
    public Text(Window pWindow, double pX, double pY, String pText)
    {
        this(pWindow, pX, pY, pText, java.awt.Color.BLACK);
    }

    /**
     * Creates a text with the specified font color at the specified position on the specified window.
     *
     * @param pWindow The window for this text
     * @param pX The x-coordinate of the upper left corner
     * @param pY The y-coordinate of the upper left corner
     * @param pText The text
     * @param pFontColor The color of the text
     */
    public Text(Window pWindow, double pX, double pY, String pText, java.awt.Color pFontColor)
    {
        super(pWindow, java.awt.Color.WHITE);
        this.transparency = 0f;
        this.text = (pText == null) ? "" : pText;
        this.fontColor = (pFontColor != null) ? pFontColor : java.awt.Color.BLACK;
        this.fontFamily = "Serif";
        this.fontBold = true;
        this.fontSize = 24;
        double[] size = this.measure(this.text);
        this.baseShape = new java.awt.geom.Rectangle2D.Double(pX, pY, size[0], size[1]);
        this.background = toFxPath(this.baseShape);
        javafx.scene.Group group = FxThread.get(() -> {
            this.fxText = new javafx.scene.text.Text(pX, pY, this.text);
            this.fxText.setTextOrigin(javafx.geometry.VPos.TOP);
            this.fxText.setFont(this.fxFont());
            return new javafx.scene.Group(this.background, this.fxText);
        });
        this.finishInit(group);
    }

    /**
     * Returns the text.
     *
     * @return The text
     */
    public String getText()
    {
        synchronized(LOCK){
            return this.text;
        }
    }

    /**
     * Changes the text. The upper left corner stays at its position, the width of the
     * rectangle fits to the new text.
     *
     * @param pText The new text
     */
    public void setText(String pText)
    {
        synchronized(LOCK){
            this.text = (pText == null) ? "" : pText;
        }
        this.resize();
    }

    /**
     * Sets a font without serifs (like Arial).
     *
     * @param pBold true for a bold font
     * @param pSize The size of the font
     */
    public void setFontSansSerif(boolean pBold, int pSize)
    {
        this.setFont("SansSerif", pBold, pSize);
    }

    /**
     * Sets a font with serifs (like Times New Roman).
     *
     * @param pBold true for a bold font
     * @param pSize The size of the font
     */
    public void setFontSerif(boolean pBold, int pSize)
    {
        this.setFont("Serif", pBold, pSize);
    }

    /**
     * Sets a font, in which every character has the same width (like Courier).
     *
     * @param pBold true for a bold font
     * @param pSize The size of the font
     */
    public void setFontMonospaced(boolean pBold, int pSize)
    {
        this.setFont("Monospaced", pBold, pSize);
    }

    /**
     * Sets the color of the text. If pColor is null, nothing happens.
     *
     * @param pColor The new color of the text, e.g. java.awt.Color.RED
     */
    public void setFontColor(java.awt.Color pColor)
    {
        if(pColor != null){
            synchronized(LOCK){
                this.fontColor = pColor;
            }
            this.requestUpdate();
        }
    }

    /**
     * Sets the color of the text. If pColor is null, nothing happens.
     *
     * @param pColor The new color of the text, e.g. javafx.scene.paint.Color.RED
     */
    public void setFontColor(javafx.scene.paint.Color pColor)
    {
        if(pColor != null){
            this.setFontColor(toAwtColor(pColor));
        }
    }

    /**
     * Returns the color of the text.
     *
     * @return The color of the text as java.awt.Color
     */
    public java.awt.Color getFontColor()
    {
        synchronized(LOCK){
            return this.fontColor;
        }
    }

    /**
     * Returns a copy of this text. The copy is shown at the same position and can be changed
     * independently.
     *
     * @return The copy
     */
    public Text clone()
    {
        java.awt.geom.Rectangle2D bounds;
        synchronized(LOCK){
            bounds = this.baseShape.getBounds2D();
        }
        Text copy = new Text(this.window, bounds.getX(), bounds.getY(), this.getText(), this.getFontColor());
        copy.setFont(this.fontFamily, this.fontBold, this.fontSize);
        this.copyStateTo(copy);
        return copy;
    }

    // ------------------------------------------------------------------
    // Internal
    // ------------------------------------------------------------------

    /**
     * Changes the font and adapts the size of the rectangle. (For internal use)
     */
    private void setFont(String pFamily, boolean pBold, double pSize)
    {
        synchronized(LOCK){
            this.fontFamily = pFamily;
            this.fontBold = pBold;
            this.fontSize = (pSize > 0) ? pSize : 1;
        }
        this.resize();
    }

    /**
     * Returns the current font as JavaFX font. (For internal use)
     */
    private javafx.scene.text.Font fxFont()
    {
        synchronized(LOCK){
            return javafx.scene.text.Font.font(this.fontFamily,
                this.fontBold ? javafx.scene.text.FontWeight.BOLD : javafx.scene.text.FontWeight.NORMAL,
                this.fontSize);
        }
    }

    /**
     * Returns width and height of pText in the current font. (For internal use)
     */
    private double[] measure(String pText)
    {
        javafx.scene.text.Font font = this.fxFont();
        return FxThread.get(() -> {
            javafx.scene.text.Text helper = new javafx.scene.text.Text(pText);
            helper.setFont(font);
            javafx.geometry.Bounds bounds = helper.getLayoutBounds();
            return new double[]{bounds.getWidth(), bounds.getHeight()};
        });
    }

    /**
     * Fits the rectangle to the text and font. The upper left corner (without transformation)
     * stays at its position. (For internal use)
     */
    private void resize()
    {
        double[] size = this.measure(this.getText());
        java.awt.Shape shape;
        synchronized(LOCK){
            java.awt.geom.Rectangle2D old = this.baseShape.getBounds2D();
            this.baseShape = new java.awt.geom.Rectangle2D.Double(old.getX(), old.getY(), size[0], size[1]);
            // the center is the center of the new rectangle
            this.initialCenter = new java.awt.geom.Point2D.Double(old.getX() + size[0] / 2, old.getY() + size[1] / 2);
            this.transform.transform(this.initialCenter, this.center);
            shape = this.baseShape;
        }
        FxThread.run(() -> setPathElements(this.background, shape));
        this.requestUpdate();
    }

    /**
     * Transfers position, colors, text and font to the nodes. Only the rectangle is transparent,
     * the text is always opaque (like SaS). (For internal use)
     */
    protected void updateNodeNow()
    {
        super.updateNodeNow();
        float alpha;
        String content;
        java.awt.Color textColor;
        synchronized(LOCK){
            alpha = this.transparency;
            content = this.text;
            textColor = this.fontColor;
        }
        this.fxNode.setOpacity(1);
        this.background.setOpacity(alpha);
        this.fxText.setText(content);
        this.fxText.setFont(this.fxFont());
        this.fxText.setFill(toFxColor(textColor));
    }

    /**
     * Sets the color of the rectangle. (For internal use)
     */
    protected void updateAppearance(java.awt.Color pColor, java.awt.geom.AffineTransform pTransform)
    {
        javafx.scene.paint.Paint paint;
        javafx.scene.image.Image image = this.texture;
        if(image != null){
            paint = new javafx.scene.paint.ImagePattern(image, 0, 0, image.getWidth(), image.getHeight(), false);
        }else{
            paint = toFxColor(pColor);
        }
        this.background.setFill(paint);
        this.background.setStroke(null);
    }
}
