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
 * Shows and plays a video (e.g. mp4) or plays a sound (e.g. mp3) from a file or from the web.
 * <pre>
 * Video video = new Video(10, 10, 320, "film.mp4");
 * video.play();
 * </pre>
 * <p>Events: <i>none</i></p>
 *
 * @author M. Schulte
 * @version 09.12.2026
 */
public class Video extends Component
{
    private javafx.scene.media.Media fxMedia;
    private javafx.scene.media.MediaPlayer fxMediaPlayer;
    private javafx.scene.media.MediaView fxMediaView;
    private double width, height;

    /**
     * Creates a video with the specified size on the default window (see Window.getDefaultWindow()).
     *
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the video
     * @param pHeight The height of the video
     * @param pVideoPath The file name (relative to the project folder or absolute) or web address of the video (e.g. mp4)
     */
    public Video(double pLeft, double pTop, double pWidth, double pHeight, String pVideoPath)
    {
        this(Window.getDefaultWindow(), pLeft, pTop, pWidth, pHeight, pVideoPath);
    }

    /**
     * Creates a video with the specified width on the default window (see Window.getDefaultWindow()).
     * The height keeps the aspect ratio.
     *
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the video
     * @param pVideoPath The file name (relative to the project folder or absolute) or web address of the video (e.g. mp4)
     */
    public Video(double pLeft, double pTop, double pWidth, String pVideoPath)
    {
        this(Window.getDefaultWindow(), pLeft, pTop, pWidth, -1, pVideoPath);
    }

     /**
     * Creates a video with the specified width on the specified window. The height keeps the aspect ratio.
     *
     * @param pWindow The window, on which the video is placed
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the video
     * @param pVideoPath The file name (relative to the project folder or absolute) or web address of the video (e.g. mp4)
     */
    public Video(Window pWindow, double pLeft, double pTop, double pWidth, String pVideoPath)
    {
        this(pWindow, pLeft, pTop, pWidth, -1, pVideoPath);
    }

    /**
     * Creates a video with the specified size on the specified window.
     *
     * @param pWindow The window, on which the video is placed
     * @param pLeft The x-coordinate of the upper left corner
     * @param pTop The y-coordinate of the upper left corner
     * @param pWidth The width of the video
     * @param pHeight The height of the video
     * @param pVideoPath The file name (relative to the project folder or absolute) or web address of the video (e.g. mp4)
     */
    public Video(Window pWindow, double pLeft, double pTop, double pWidth, double pHeight, String pVideoPath)
    {
        this.myWindow = pWindow;    
        pVideoPath = jltk.util.Misc.toUrl(pVideoPath); // file path or web address
        this.fxMedia = new javafx.scene.media.Media(pVideoPath); 
        this.fxMediaPlayer = new javafx.scene.media.MediaPlayer(this.fxMedia);  
        this.fxMediaView = new javafx.scene.media.MediaView(this.fxMediaPlayer);
        super.init(this.fxMediaView);
        this.myWindow.addComponent(this.fxMediaView);
        this.setPosition(pLeft,pTop);
        if(pHeight == -1){// preserve ratio and scale
            this.fxMediaView.setPreserveRatio(true);
            this.setWidth(pWidth);
            pHeight = this.fxMediaView.getBoundsInParent().getHeight();
        }else{
            this.fxMediaView.setPreserveRatio(false);
            this.setSize(pWidth, pHeight);
        }
        

    }
    /**
     * Sets the width of the video.
     *
     * @param pWidth The new width
     */
    public void setWidth(double pWidth){
        jltk.util.FxThread.run(() -> {
            this.fxMediaView.setFitWidth(pWidth);
            this.width= pWidth;
            });
    }

    /**
     * Sets the height of the video.
     *
     * @param pHeight The new height
     */
    public void setHeight(double pHeight){
        jltk.util.FxThread.run(() -> {
            this.fxMediaView.setFitHeight(pHeight);
            this.height = pHeight;
            });
    }

    /**
     * Sets the size of the video.
     *
     * @param pWidth The new width
     * @param pHeight The new height
     */
    public void setSize(double pWidth, double pHeight)
    {
        jltk.util.FxThread.run(() -> {
            this.setWidth(pWidth);
            this.setHeight(pHeight);
            this.width = pWidth;
            this.height = pHeight;
            });
    }
    
    
    /**
     * Returns the duration of the video in seconds. While the video is still loading, the value may be unknown (NaN).
     *
     * @return The duration in seconds
     */
    public double getDuration(){
        return jltk.util.FxThread.get(() -> this.fxMedia.getDuration().toSeconds());
    }
    
    /**
     * Returns the current playing position in seconds.
     *
     * @return The current time in seconds
     */
    public double getCurrentTime(){
        return jltk.util.FxThread.get(() -> this.fxMediaPlayer.getCurrentTime().toSeconds());
    }
    
    /**
     * Returns the volume (between 0 and 1).
     *
     * @return The volume
     */
    public double getVolume(){
        return jltk.util.FxThread.get(() -> this.fxMediaPlayer.getVolume());
    }
    
    /**
     * Starts or continues playing the video.
     */
    public void play(){
        jltk.util.FxThread.run(() -> this.fxMediaPlayer.play());
    }
    
    /**
     * The video starts playing automatically as soon as it is loaded.
     */
    public void autoplay(){
        jltk.util.FxThread.run(() -> this.fxMediaPlayer.setAutoPlay(true));
    }
    
     /**
     * Stops the video and goes back to the beginning.
     */
    public void stop(){
        jltk.util.FxThread.run(() -> this.fxMediaPlayer.stop());
    }
    
     /**
     * Pauses the video. play() continues at the same position.
     */
    public void pause(){
        jltk.util.FxThread.run(() -> this.fxMediaPlayer.pause());
    }
    
    /**
     * Jumps to the specified time of the video.
     *
     * @param pSeconds The time in seconds from the beginning of the video
     */
    public void setCurrentTime(double pSeconds){
        jltk.util.FxThread.run(() -> this.fxMediaPlayer.seek(javafx.util.Duration.seconds(Math.max(0, pSeconds))));
    }

    /**
     * Sets the volume between 0 (silent) and 1 (maximum, default).
     *
     * @param pVolume The volume
     */
    public void setVolume(double pVolume){
        jltk.util.FxThread.run(() -> this.fxMediaPlayer.setVolume(pVolume));
    }
    
    

}
