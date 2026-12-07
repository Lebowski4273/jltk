package jltk.gui;
import jltk.*;

/**
 * A object of this class is used to show an image.
 * 
 * @author M. Schulte
 * @version 07.12.2026
 */
public class Image extends Control
{
    protected javafx.scene.image.ImageView fxImageView;
    protected javafx.scene.image.Image fxImage;
     protected javafx.scene.control.Label fxLabel;
      private String onImageClicked ="";
    
     
      /**
     * Loads the image from the specified file. The image is scaled to the specified width and height.
     * 
     * @param pLeft The horizontal coordinate
     * @param pTop The vertical coordinate
     * @param pWidth The width of the label
     * @param pHeight The height of the image
     * @param pImage The filename of the image. 
     */
    public Image(double pLeft, double pTop, double pWidth, double pHeight, String pFile)
    {
        this(Window.getDefaultWindow(), pLeft, pTop, pWidth, pHeight, pFile); //default/first window 
 
    }
    
      /**
     * Loads the image from the specified file. The image is scaled to the specified width. The height is scaled to 
     * preserve ratio.
     * 
     * @param pLeft The horizontal coordinate
     * @param pTop The vertical coordinate
     * @param pWidth The width of the label
     * @param pImage The filename of the image. 
     */
    public Image(double pLeft, double pTop, double pWidth, String pFile)
    {
        this(Window.getDefaultWindow(), pLeft, pTop, pWidth, -1, pFile); //default/first window 
 
    }
    
      /**
     * Loads the image from the specified file. The image is scaled to the specified width. The height is scaled to 
     * preserve ratio. The image is placed on the specified window.
     * 
     * @param pWindow The window, the image should be place
     * @param pLeft The horizontal coordinate
     * @param pTop The vertical coordinate
     * @param pWidth The width of the label
     * @param pImage The filename of the image. 
     */
    public Image(Window pWindow, double pLeft, double pTop, double pWidth, String pFile)
    {
        this(pWindow, pLeft, pTop, pWidth, -1, pFile); 
 
    }
    
    
    /**
     * Loads the image from a file. The image is scaled to the specified width and height and placed on the 
     * specified window
     * 
     * @param pWindow The window, the image should be placed
     * @param pLeft The horizontal coordinate
     * @param pTop The vertical coordinate
     * @param pWidth The width of the label
     * @param pHeight The height of the image
     * @param pImage The filename of the image. 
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
     * Sets a new image and scales it to the width and height of the old image
     *
     * @param pFile The filename of the new image.
     */
    public void setImage(String pFile){
        this.fxImage = new javafx.scene.image.Image(jltk.util.Misc.toUrl(pFile));
        this.checkImage(pFile);
        this.fxImageView.setImage(this.fxImage);
        this.fxImageView.setFitWidth(this.getWidth());
        if(!this.fxImageView.isPreserveRatio()){
            this.fxImageView.setFitHeight(this.getHeight());
        }
    }
    
     /**
     * Set the name of the method, which will be invoked,
     * if the image is clicked.
     */
    public void setOnImageClicked(String pMethodName){
        this.onImageClicked = pMethodName;
    }
    // Prints a message, if the image could not be loaded (e.g. file not found or unknown format).
    private void checkImage(String pFile){
        if(this.fxImage.isError()){
            System.out.println("jltk: Image \"" + pFile + "\" could not be loaded.");
        }
    }
}
