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

public class InsertGifFileCommand extends GenericCommand {

    public InsertGifFileCommand() {}

    public void doCommand( FlashFile file, Context context, Script parent, int frame ) throws IVException {
        String filename = getParameter( context, "filename", "" );
        boolean scale = getBoolParameter( context, "scale", false );
        //    String export = context.apply( getParameter("export","JPEG") );
        //    String quality = context.apply( getParameter("quality","80") );
        boolean cache = getBoolParameter( context, "cache", false );
        String insertAllFrames = getParameter( context, "frames");
        String instancename = getParameter( context, "instancename" );

        Instance inst = getInstance();

        FlashOutputBuffer fob;
        InputStream is = null;
        try {
            IVUrl url = IVUrl.newUrl(filename, file);
            fob = (FlashOutputBuffer) MediaCache.getMedia( url );
            if( fob == null ) {
                is = url.getInputStream();
                fob = new FlashOutputBuffer(10000);
                int size;
                byte[] buffer = new byte[4096];
                while( (size=is.read(buffer, 0, buffer.length))>0 ) fob.writeArray(buffer, 0, size);
                // cache media
                MediaCache.addMedia( url, fob, fob.getSize(), cache );
            }
        } catch( IOException e ) {
            throw new IVException( e, "errCmdFileRead", filename, "InsertGIF" );
        } finally {
            try {
                if( is != null ) is.close();
            } catch( Exception ee ) {}
        }

        LLBitmap bitmap = new LLBitmap();
        try {
            GIFHelper gh = new GIFHelper();
            gh.doRead(fob.getBuf(), 0, fob.getSize());
            bitmap.setWidth(gh.getWidth());
            bitmap.setHeight(gh.getHeight());
            bitmap.setFormat(3); // GIF image are always 8 bits
            bitmap.setAlpha(gh.isAlpha()); // but can have transparency
            bitmap.setColorTableSize(gh.getColorTableSize());
            bitmap.setZLibData(gh.getZlibData());
        } catch (IOException e) {
            throw new IVException( e, "errReadingFile", filename, "InsertGIF" );
        }
        Rect r = bitmap.getBounds();
        int bmWidth = r.getXMax()*20;
        int bmHeight = r.getYMax()*20;

        Shape shape = new Shape();
        shape.setFillStyle0( 0 );
        shape.setFillStyle1( FillStyle.newClippedBitmap(bitmap) );
        shape.rectangle(0, 0, bmWidth, bmHeight);
        shape.setBounds( new Rect(0, 0, bmWidth, bmHeight) );

        Script script = inst.setScript( new Script(1) );
        Matrix myMatrix = new Matrix();
        if( scale ) {
            myMatrix.scale( 2048.0/bmWidth, 2048.0/bmHeight );
        }
        myMatrix.translate( -(myMatrix.getScaleX()*bmWidth)/2, -(myMatrix.getScaleY()*bmHeight)/2 );

        Frame myFrame = script.newFrame();
        Instance myInst = myFrame.addInstance(shape, 1, myMatrix, null);
        
        // because of some stupid bug? in flash player we have to add this 
        // dummy move into second frame
        script.newFrame().addInstance(1, null);

        if( instancename != null ) {
            myInst.name = instancename;
        }
    }

}
