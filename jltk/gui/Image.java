package jltk.gui;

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
import jltk.*;

/**
 * Shows an image from a file or from the web (e.g. png, jpg, gif).
 * <p>Events (see the set-methods): clicked (setOnImageClicked).</p>
 *
 * @author M. Schulte
 * @version 09.12.2026
 */
public class Image extends Control
{
    protected javafx.scene.image.ImageView fxImageView;
    protected javafx.scene.image.Image fxImage;
     protected javafx.scene.control.Label fxLabel;
      private String onImageClicked ="";
    
     
      /**
     * Shows an image on the default window (see Window.getDefaultWindow()). The image is scaled to
     * the specified width and height.
     *
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the image
     * @param pHeight The height of the image
     * @param pFile The file name (relative to the project folder or absolute) or web address of the image
     */
    public Image(double pLeft, double pTop, double pWidth, double pHeight, String pFile)
    {
        this(Window.getDefaultWindow(), pLeft, pTop, pWidth, pHeight, pFile); //default/first window 
 
    }
    
      /**
     * Shows an image on the default window (see Window.getDefaultWindow()). The image is scaled to
     * the specified width, the height keeps the aspect ratio.
     *
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the image
     * @param pFile The file name (relative to the project folder or absolute) or web address of the image
     */
    public Image(double pLeft, double pTop, double pWidth, String pFile)
    {
        this(Window.getDefaultWindow(), pLeft, pTop, pWidth, -1, pFile); //default/first window 
 
    }
    
      /**
     * Shows an image on the specified window. The image is scaled to the specified width, the height
     * keeps the aspect ratio.
     *
     * @param pWindow The window, on which the image is placed
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the image
     * @param pFile The file name (relative to the project folder or absolute) or web address of the image
     */
    public Image(Window pWindow, double pLeft, double pTop, double pWidth, String pFile)
    {
        this(pWindow, pLeft, pTop, pWidth, -1, pFile); 
 
    }
    
    
    /**
     * Shows an image on the specified window. The image is scaled to the specified width and height.
     *
     * @param pWindow The window, on which the image is placed
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the image
     * @param pHeight The height of the image
     * @param pFile The file name (relative to the project folder or absolute) or web address of the image
     */
    public Image(Window pWindow, double pLeft, double pTop, double pWidth, double pHeight, String pFile)
    {
        pFile = jltk.util.Misc.toUrl(pFile); // file path or web address
        this.fxImage = new javafx.scene.image.Image(pFile);
        this.checkImage(pFile);
        this.fxImageView = new javafx.scene.image.ImageView(this.fxImage);
        this.fxImageView.setCache(true);
        this.fxImageView.setFitWidth(pWidth);
        if(pHeight == -1){// preserve ratio and scale
            this.fxImageView.setPreserveRatio(true);
            pHeight = this.fxImageView.getBoundsInParent().getHeight();
        }else{
             this.fxImageView.setFitHeight(pHeight);   
        }
        this.fxLabel = new javafx.scene.control.Label();
        this.fxLabel.setGraphic(this.fxImageView);
        this.fxLabel.setOnMouseClicked((event) -> {
                this.runMethodByName(this.onImageClicked);
            });
        this.init(pLeft, pTop, pWidth, pHeight, pWindow, this.fxLabel);
 
    }
    
    
    /**
     * Replaces the image. The new image gets the width and height of the old image.
     *
     * @param pFile The file name (relative to the project folder or absolute) or web address of the image
     */
    public void setImage(String pFile){
        jltk.util.FxThread.run(() -> {
            this.fxImage = new javafx.scene.image.Image(jltk.util.Misc.toUrl(pFile));
            this.checkImage(pFile);
            this.fxImageView.setImage(this.fxImage);
            this.fxImageView.setFitWidth(this.getWidth());
            if(!this.fxImageView.isPreserveRatio()){
                this.fxImageView.setFitHeight(this.getHeight());
            }
            });
    }
    
     /**
     * Sets the name of the method, which is invoked when the image is clicked.
     *
     * @param pMethodName The name of a method without parameters in the subclass of App
     */
    public void setOnImageClicked(String pMethodName){
        this.onImageClicked = pMethodName;
    }
    // Prints a message, if the image could not be loaded (e.g. file not found or unknown format).
    private void checkImage(String pFile){
        if(this.fxImage.isError()){
            System.out.println("jltk: Das Bild \"" + pFile + "\" konnte nicht geladen werden.");
        }
    }
}
