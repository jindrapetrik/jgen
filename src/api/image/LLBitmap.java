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
import com.iv.flash.util.*;
import com.iv.flash.url.*;
import com.iv.flash.parser.*;
import com.iv.flash.api.*;

public class LLBitmap extends Bitmap {

    protected DataMarker zlibData;
    protected Rect bounds;
    protected int format;           // 3 - 8 bit, 4 - 16 bit, 5 - 32 bit
    protected int colorTableSize;   // This value is one less than the actual size of the color table

    public LLBitmap() {}

    public static Bitmap parse( Parser p ) {
        LLBitmap o = new LLBitmap();
        o.setID( p.getUWord() );
        o.tagCode = p.getTagCode();
        o.format = p.getUByte();
        int width = p.getUWord();
        int height = p.getUWord();
        o.bounds = new Rect(0, 0, width, height);
        switch( o.format ) {
            case 3:
                o.colorTableSize = p.getUByte();
                break;
            /* in those case there is no color table, thus no color table size !
            case 4:
                //o.colorTableSize = p.getUWord();
                break;
            case 5:
                //o.colorTableSize = p.getUDWord();
                break;
            */
        }
        o.zlibData = new DataMarker( p.getBuf(), p.getPos(), p.getTagEndPos() );
        return o;
    }

    public void write( FlashOutput fob ) {

		int tagSize = 2+1+4+((colorTableSize<0)?0:(format==3?1:(format==4?2:4)))+zlibData.length();
		// following is a workaround for special less than 8 bits images :
		if (format == 3)
		{
			if (tagSize >= 0x3f)
				fob.writeLongTag( tagCode, tagSize );
			else
			{
				fob.writeByte( 0x3f ); // does apparently mean reverse order ?
				int tg = ( tagSize | (tagCode<<6) );
				fob.writeByte( (byte) (tg>>8) ); // MSB first
				fob.writeByte( (byte) (tg) ); // LSB then
				// 3 bytes padding
				fob.writeWord( 0 );
				fob.writeByte( 0x00 );
			}
		}
		else
        	fob.writeTag(tagCode, tagSize);
        fob.writeDefID( this );
        fob.writeByte(format);
        fob.writeWord(getWidth());
        fob.writeWord(getHeight());
        if (colorTableSize>=0) // the colorTableSize should not be written if the color table is empty !
        {
			switch( format ) {
				case 3:
					fob.writeByte( colorTableSize );
					break;
				/*
				case 4:
					fob.writeWord( colorTableSize );
					break;
				case 5:
					fob.writeDWord( colorTableSize );
					break;
				*/
			}
		}
        zlibData.write(fob);
    }

    public Rect getBounds() { return bounds; }
    public void setBounds( Rect rect ) { this.bounds = rect; }

    public void setWidth( int width ) {
        if( bounds == null ) bounds = new Rect();
        bounds.setXMin( 0 );
        bounds.setXMax( width );
    }

    public void setHeight( int height ) {
        if( bounds == null ) bounds = new Rect();
        bounds.setYMin( 0 );
        bounds.setYMax( height );
    }

    public int getFormat() { return format; }
    public void setFormat( int format ) { this.format = format; }

    public int getColorTableSize() { return colorTableSize; }
    public void setColorTableSize( int colorTableSize ) { this.colorTableSize = colorTableSize; }

    public DataMarker getZLibData() { return zlibData; }
    public void setZLibData( DataMarker data ) { this.zlibData = data; }

    public void setAlpha( boolean withAlpha ) {
        if( withAlpha ) {
            tagCode = Tag.DEFINEBITSLOSSLESS2;
        } else {
            tagCode = Tag.DEFINEBITSLOSSLESS;
        }
    }

    public static LLBitmap newGIFBitmap( IVUrl url )
        throws IVException, IOException
    {
        return newGIFBitmap( url, false );
    }

    public static LLBitmap newGIFBitmap( IVUrl url, boolean cache )
        throws IVException, IOException
    {
        return newGIFBitmap( Util.readUrl(url, cache) );
    }

    public static LLBitmap newGIFBitmap( String fileName )
        throws IVException, IOException
    {
        return newGIFBitmap( fileName, false );
    }

    public static LLBitmap newGIFBitmap( String fileName, boolean cache )
        throws IVException, IOException
    {
        return newGIFBitmap( Util.readUrl( IVUrl.newUrl(fileName), cache) );
    }

    public static LLBitmap newGIFBitmap( FlashOutputBuffer fob ) throws IVException {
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
        } catch( IOException e ) {
            throw new IVException( e, "errReadingGif" );
        }
        return bitmap;
    }

    public static LLBitmap newPNGBitmap( IVUrl url )
        throws IVException, IOException
    {
        return newPNGBitmap( url, false );
    }

    public static LLBitmap newPNGBitmap( IVUrl url, boolean cache )
        throws IVException, IOException
    {
        return newPNGBitmap( Util.readUrl(url, cache) );
    }

    public static LLBitmap newPNGBitmap( String fileName )
        throws IVException, IOException
    {
        return newPNGBitmap( fileName, false );
    }

    public static LLBitmap newPNGBitmap( String fileName, boolean cache )
        throws IVException, IOException
    {
        return newPNGBitmap( Util.readUrl( IVUrl.newUrl(fileName), cache) );
    }

    public static LLBitmap newPNGBitmap( FlashOutputBuffer fob ) throws IVException {
        LLBitmap bitmap = new LLBitmap();
        try {
            PNGHelper pnh = new PNGHelper();
            pnh.setInputBuffer(fob.getBuf());
            bitmap.setZLibData(pnh.getZlibData());
            bitmap.setWidth(pnh.getWidth());
            bitmap.setHeight(pnh.getHeight());
            bitmap.setFormat(pnh.getFormat());
            bitmap.setAlpha(pnh.hasTransparency());
            bitmap.setColorTableSize(pnh.getColorTableSize());
        } catch( IOException e ) {
            throw new IVException( e, "errReadingPng" );
        }
        return bitmap;
    }

    public void printContent( PrintStream out, String indent ) {
        out.println( indent+"LossLessBitmap("+Tag.tagNames[tagCode]+"): id="+getID()+" name='"+getName()+"'");
    }

    protected FlashItem copyInto( FlashItem item, ScriptCopier copier ) {
        super.copyInto( item, copier );
        ((LLBitmap)item).zlibData = (DataMarker) zlibData.getCopy();
        ((LLBitmap)item).bounds = (Rect) bounds.getCopy(copier);
        ((LLBitmap)item).format = format;
        ((LLBitmap)item).colorTableSize = colorTableSize;
        return item;
    }

    public FlashItem getCopy( ScriptCopier copier ) {
        return copyInto( new LLBitmap(), copier );
    }
}

