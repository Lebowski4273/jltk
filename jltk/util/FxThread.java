package jltk.util;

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

import javafx.application.Platform;
import java.util.concurrent.CountDownLatch;

/**
 * Helper functions to execute code on the JavaFX application thread. (For internal use)
 * <p>
 * Changes to visible JavaFX elements must be made on the JavaFX application thread. Code written
 * by students runs either on the main thread (e.g. a constructor called from BlueJ) or on the JavaFX
 * application thread (event methods like onMouseClicked(), act() or methods invoked by a button).
 * The methods of this class work correctly in both situations.
 * </p>
 *
 * @author M. Schulte
 * @version 09.12.2026
 */
public class FxThread
{
    private FxThread()
    {
    }

    /**
     * Executes pAction on the JavaFX application thread and waits until it is finished.
     * If this method is already called on the JavaFX application thread, pAction is executed
     * immediately. (Waiting there would block the thread forever.)
     *
     * @param pAction The code to execute
     */
    public static void runAndWait(Runnable pAction){
        if(Platform.isFxApplicationThread()){
            pAction.run();
            return;
        }
        final CountDownLatch done = new CountDownLatch(1);
        Platform.runLater(() -> {
                try{
                    pAction.run();
                }finally{
                    done.countDown(); // also release the waiting thread, if pAction throws an exception
                }
            });
        try{
            done.await();
        }catch(InterruptedException ie){
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Executes pSupplier on the JavaFX application thread, waits for it and returns its result.
     * Used by get methods, which read values of visible JavaFX elements. If this method is already
     * called on the JavaFX application thread, pSupplier is executed immediately. Because all actions
     * are executed in the order they were requested, a get method called after a set method returns
     * the new value. An exception thrown by pSupplier is thrown again in the calling thread.
     *
     * @param <T> The type of the value
     * @param pSupplier The code that computes the result
     * @return The result of pSupplier
     */
    public static <T> T get(java.util.function.Supplier<T> pSupplier){
        if(Platform.isFxApplicationThread()){
            return pSupplier.get();
        }
        final java.util.concurrent.atomic.AtomicReference<T> result = new java.util.concurrent.atomic.AtomicReference<T>();
        final java.util.concurrent.atomic.AtomicReference<RuntimeException> error = new java.util.concurrent.atomic.AtomicReference<RuntimeException>();
        runAndWait(() -> {
                try{
                    result.set(pSupplier.get());
                }catch(RuntimeException e){
                    error.set(e);
                }
            });
        if(error.get() != null){
            throw error.get();
        }
        return result.get();
    }

    /**
     * Executes pAction on the JavaFX application thread without waiting. If this method is already
     * called on the JavaFX application thread, pAction is executed immediately.
     *
     * @param pAction The code to execute
     */
    public static void run(Runnable pAction){
        if(Platform.isFxApplicationThread()){
            pAction.run();
        }else{
            Platform.runLater(pAction);
        }
    }
}
