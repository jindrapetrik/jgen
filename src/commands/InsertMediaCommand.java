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

package com.iv.flash.commands;

import com.iv.flash.parser.*;
import com.iv.flash.api.*;
import com.iv.flash.api.image.*;
import com.iv.flash.api.shape.*;
import com.iv.flash.util.*;
import com.iv.flash.cache.*;
import com.iv.flash.url.*;
import com.iv.flash.log.*;
import java.io.*;

public class InsertMediaCommand extends GenericCommand {

    public InsertMediaCommand() {}

    public void doCommand( FlashFile file, Context context, Script parent, int frame ) throws IVException {
        String filename = getParameter( context, "filename", "" );
        boolean cache   = getBoolParameter( context, "cache", false );
        boolean scale   = getBoolParameter( context, "scale", false );
        boolean expand  = getBoolParameter( context, "expand", false );
        int scaletox    = getIntParameter( context, "scalex", -1 );
        int scaletoy    = getIntParameter( context, "scaley", -1 );
        String halign   = getParameter( context, "halign", "left" );
        String valign   = getParameter( context, "valign", "top" );
        boolean mask    = getBoolParameter( context, "mask", false );
        //    String export = context.apply( getParameter("export","JPEG") );
        //    String quality = context.apply( getParameter("quality","80") );
        String instancename = getParameter( context, "instancename" );

        Instance inst = getInstance();

        IVUrl url = IVUrl.newUrl(filename, file);
        filename = url.getName();
        
        Object media = null;
        
        // check in cache first
        if( cache ) {
            media = MediaCache.getMedia( filename );
        }

        // check may be it's in external files 
        if( media == null ) {
            media = file.getExternalFile( filename );
        }
        
        // read from url
        if( media == null ) {
            InputStream is = null;
            FlashBuffer fb = null;
            try {
                is = url.getInputStream();
                fb = new FlashBuffer(is);
            } catch( IOException e ) {
                throw new IVException( e, "errCmdFileRead", filename, getCommandName() );
            } finally {
                try {
                    if( is != null ) is.close();
                } catch( IOException e ) {}
            }
            
            // determine media type
            if( fb.getUByte() == 'F' ) {    // check for swf format
                if( fb.getUByte() == 'W' && fb.getUByte() == 'S' ) {
                    media = FlashFile.parse(filename, fb);
                } else {
                    throw new IVException( "unsupMedia", filename );
                }
            } else {
                media = Bitmap.newBitmap(fb);
                if( media == null ) {
                    throw new IVException( "unsupMedia", filename );
                }
            }
        }
        
        if( media instanceof FlashFile ) {
            FlashFile flashFile = (FlashFile) media;
            Script script = flashFile.getMainScript();
            script.resetMain();
            if( flashFile.isTemplate() ) {
                script = script.copyScript();
                file.processScript(script, context);
            }
            inst.setScript( script );

            Rect r = flashFile.getFrameSize();  // script.getBounds();
            int width = r.getWidth();
            int height = r.getHeight();

            Matrix my = new Matrix();
            if( scale ) {
                my.setScaleX( 2048.0/width );
                my.setScaleY( 2048.0/height );
            }
            my.setTranslateX( -(my.getScaleX()*width)/2 );
            my.setTranslateY( -(my.getScaleY()*height)/2 );

            inst.matrix = inst.matrix.multiply(my);

            if( expand ) {
                int total = parent.getFrameCount();
                int myTotal = script.getFrameCount();
                if( total-frame < myTotal ) {
                    int numberToAdd = (frame+myTotal) - total;
                    for( int i=0; i<numberToAdd; i++ ) parent.newFrame();
                }
            }
            
        } else {
            Bitmap bitmap = (Bitmap) media;
            Instance myInst = bitmap.newInstance( 2048, 2048, scale, true );

            Script script = inst.copyScript();
            Frame myFrame = script.newFrame();
            myFrame.addInstance( myInst, 1 );
        }

        if( instancename != null ) {
            inst.name = instancename;
        }
    }

}
