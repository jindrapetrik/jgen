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

package com.iv.flash.api.image;

import java.io.*;
import com.iv.flash.url.*;
import com.iv.flash.util.*;
import com.iv.flash.parser.*;
import com.iv.flash.api.*;
//import com.sun.image.codec.jpeg.*;

public class JPEGBitmap extends Bitmap {

    private static final String jpegTablesName = "%JPEGTABLES$JPEGTABLES%";
    private DataMarker data;
    private FlashItem jpegTables;
    private Rect bounds;

    private static class JPEGTables extends FlashDef {
        DataMarker data;
        public JPEGTables() {}
        public int getTag() { return Tag.JPEGTABLES; }
        public void setData( DataMarker data ) { this.data = data; }
        public void write( FlashOutput fob ) {
            fob.writeTag(Tag.JPEGTABLES, data.length());
            data.write(fob);
        }
    }
    
    public JPEGBitmap() {}

    public void setData( DataMarker data ) {
        this.data = data;
        this.bounds = null;
    }

    public static Bitmap parse( Parser p ) {
        JPEGBitmap o = new JPEGBitmap();
        o.setID( p.getUWord() );
        o.data = new DataMarker( p.getBuf(), p.getPos(), p.getTagEndPos() );
        o.tagCode = p.getTagCode();
        if( o.tagCode == Tag.DEFINEBITS ) {
            o.jpegTables = p.getDefFromLibrary(jpegTablesName);
        }
        return o;
    }

    public static void parseJPegTables( Parser p ) {
        JPEGTables tables = new JPEGTables();
        tables.setData( new DataMarker( p.getBuf(), p.getPos(), p.getTagEndPos() ) );   // 02/09/01 by sd
        tables.setName( jpegTablesName );
        p.addDefToLibrary( jpegTablesName, tables );
    }

    public Rect getBounds() {
        if( bounds != null ) return bounds;
        try {
            parseData();
        } catch( IVException e ) {
            // it should not normally happen
        }
        return bounds;
    }

    public void collectDeps( DepsCollector dc ) {
        if( jpegTables != null ) {
            dc.addDep(jpegTables);
        }
    }

    public static JPEGBitmap newJPEGBitmap( IVUrl url ) 
        throws IVException, IOException 
    {
        return newJPEGBitmap( url, false );
    }
    
    public static JPEGBitmap newJPEGBitmap( IVUrl url, boolean cache ) 
        throws IVException, IOException 
    {
        return newJPEGBitmap( Util.readUrl(url, cache) );
    }
    
    public static JPEGBitmap newJPEGBitmap( String fileName ) 
        throws IVException, IOException 
    {
        return newJPEGBitmap( fileName, false );
    }
    
    public static JPEGBitmap newJPEGBitmap( String fileName, boolean cache ) 
        throws IVException, IOException 
    {
        return newJPEGBitmap( Util.readUrl( IVUrl.newUrl(fileName), cache) );
    }
    
    public static JPEGBitmap newJPEGBitmap( FlashOutputBuffer fob ) throws IVException {
        JPEGBitmap bitmap = new JPEGBitmap();
        bitmap.setTag( Tag.DEFINEBITSJPEG2 );
        DataMarker data = new DataMarker(fob.getBuf(), 0, fob.getSize());
        bitmap.setData(data);
        bitmap.parseData();
        return bitmap;
    }
    
    private void parseData() throws IVException {
        bounds = new Rect();
        int id = JPEGHelper.getBounds(data.buffer, data.start, data.end, bounds);
        
        // check if it's not progressive jpeg
        if( id == JPEGHelper.M_SOF0 ) return;
        
        throw new IVException( "jpegProgrNotSup" );
        
/*      try {
            JPEGImageDecoder decoder = JPEGCodec.createJPEGDecoder( new ByteArrayInputStream(data.buffer, data.start, data.end-data.start) );
            decoder.decodeAsRaster();
            JPEGDecodeParam parms = decoder.getJPEGDecodeParam();
            Rect rect = new Rect(0, 0, parms.getWidth(), parms.getHeight());
            return rect;
        } catch( Exception e ) {
            System.err.println( e.getMessage() );
            return null;
        }
*/
    }
    
    public void write( FlashOutput fob ) {
        fob.writeTag(tagCode, 2+data.length());
        fob.writeDefID( this );
        data.write(fob);
    }

    public void printContent( PrintStream out, String indent ) {
        out.println( indent+"JPEGBitmap("+Tag.tagNames[tagCode]+"): id="+getID()+" size="+data.length()+" name='"+getName()+"'" );
    }

    protected FlashItem copyInto( FlashItem item, ScriptCopier copier ) {
        super.copyInto( item, copier );
        ((JPEGBitmap)item).data = (DataMarker) data.getCopy();
        ((JPEGBitmap)item).jpegTables = jpegTables;
        ((JPEGBitmap)item).bounds = (Rect) bounds.getCopy(copier);
        return item;
    }

    public FlashItem getCopy( ScriptCopier copier ) {
        return copyInto( new JPEGBitmap(), copier );
    }
}

