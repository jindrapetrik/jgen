/*
 * The JGenerator Software License, Version 1.0
 *
 * Copyright (c) 2000 Dmitry Skavish (skavish@usa.net). All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright
 *    notice, this list of conditions and the following disclaimer.
 *
 * 2. Redistributions in binary form must reproduce the above copyright
 *    notice, this list of conditions and the following disclaimer in
 *    the documentation and/or other materials provided with the
 *    distribution.
 *
 * 3. The end-user documentation included with the redistribution, if
 *    any, must include the following acknowlegement:
 *    "This product includes software developed by Dmitry Skavish
 *     (skavish@usa.net, http://www.flashgap.com/)."
 *    Alternately, this acknowlegement may appear in the software itself,
 *    if and wherever such third-party acknowlegements normally appear.
 *
 * 4. The name "The JGenerator" must not be used to endorse or promote
 *    products derived from this software without prior written permission.
 *    For written permission, please contact skavish@usa.net.
 *
 * 5. Products derived from this software may not be called "The JGenerator"
 *    nor may "The JGenerator" appear in their names without prior written
 *    permission of Dmitry Skavish.
 *
 * THIS SOFTWARE IS PROVIDED ``AS IS'' AND ANY EXPRESSED OR IMPLIED
 * WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED WARRANTIES
 * OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED.  IN NO EVENT SHALL DMITRY SKAVISH OR THE OTHER
 * CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
 * SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT
 * LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF
 * USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 * ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
 * OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT
 * OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF
 * SUCH DAMAGE.
 *
 */

import java.io.*;
import java.util.*;
import java.awt.geom.*;

import com.iv.flash.api.*;
import com.iv.flash.api.shape.*;
import com.iv.flash.parser.*;
import com.iv.flash.util.*;
import com.iv.flash.log.*;

/**
 * Draws a rectangle with a stroke
 *
 * Steps:
 *  - create file and main script
 *  - add first frame to the script
 *  - create shape
 *  - add fill and line styles to the shape
 *  - choose just added styles for drawing
 *  - draw rectangle
 *  - set bounding box
 *  - add instance (placeobject) of the shape to the frame
 *  - generate the file
 *
 */
public class JGExample7 extends JGExample {

    public JGExample7( int width1, int width2, AlphaColor color1, AlphaColor color2 ) {
        // create default flash file
        FlashFile file = FlashFile.newFlashFile();

        Script script = new Script(1);      // create main script with 1 frame
        script.setMain();
        file.setMainScript( script );       // set main script for the file

        MorphShape shape = new MorphShape();
        // set fill and line style
        shape.setLineStyle( new MorphLineStyle(width1, color1, width2, color2) );

        shape.movePenToStart(0,0);
        shape.drawLineToStart(50*20,50*20);
        shape.drawLineToStart(100*20,100*20);
        shape.drawLineToStart(150*20,150*20);
        shape.drawLineToStart(200*20,200*20);
        shape.setBoundsStart(0,0, 200*20, 200*20);

        shape.movePenToEnd(0,0);
        shape.drawLineToEnd(80*20,20*20);
        shape.drawLineToEnd(150*20,30*20);
        shape.drawLineToEnd(40*20,200*20);
        shape.drawLineToEnd(200*20,200*20);
        shape.setBoundsEnd(0,0, 300*20, 300*20);

        Frame frame0 = script.newFrame();
        Instance inst0 = frame0.addInstance(shape, 1, null, null);
        inst0.ratio = 0;

        int max = 12*30;
        for( int i=1; i<max; i++ ) {
            Frame frame = script.newFrame();
            Instance inst = frame.addInstance(1, null);
            inst.ratio = i*65535/(max-1);
        }

        // generate swf
        generate( "example7.swf", file );
    }

    public static void main( String[] args ) {
        init();
        JGExample ex = new JGExample7( 1*20, 60*20, AlphaColor.red, AlphaColor.blue );
    }
}


