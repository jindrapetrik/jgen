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

import com.iv.flash.api.*;
import com.iv.flash.api.shape.*;
import com.iv.flash.api.image.*;
import com.iv.flash.parser.*;
import com.iv.flash.util.*;
import com.iv.flash.log.*;

/**
 * Draws a bitmap in the center of a movie
 *
 * Steps:
 *  - create file and main script
 *  - add first frame to the script
 *  - create bitmap from file
 *  - add instance (placeobject) of the bitmap to the frame
 *  - generate the file
 *
 */
public class JGExample2 extends JGExample {

    public JGExample2( String imagefile ) throws Exception {
        // create default flash file
        FlashFile file = FlashFile.newFlashFile();

        Script script = new Script(1);      // create main script with 1 frame
        script.setMain();
        file.setMainScript( script );       // set main script for the file

        Frame frame = script.newFrame();        // create new frame and add to the end of the timeline

        Bitmap bitmap;

        if( imagefile.toLowerCase().endsWith( ".gif" ) ) {
            bitmap = LLBitmap.newGIFBitmap(imagefile, true);
        } else if( imagefile.toLowerCase().endsWith( ".png" ) ) {
			bitmap = LLBitmap.newPNGBitmap(imagefile, true);
		} else {
            bitmap = JPEGBitmap.newJPEGBitmap(imagefile, true);
        }

        // create bitmap instance
        Instance inst = bitmap.newInstance();

        // move bitmap to the center of the movie
        Rect br = inst.getBounds();
        Rect fr = file.getFrameSize();
        inst.matrix.translate( (fr.getWidth()-br.getWidth())/2, (fr.getHeight()-br.getHeight())/2 );

        // add instance to layer 1
        frame.addInstance( inst, 1 );

        // generate swf
        generate( "example2.swf", file );
    }

    public static void main( String[] args ) {
        init();
        try {
			String filename = "test.jpg";
			if (args.length > 0)
				filename = args[0];
            JGExample ex = new JGExample2( filename );
        } catch( Exception e ) {
            Log.log(e);
        }
    }
}
