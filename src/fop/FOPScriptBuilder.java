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

package com.iv.flash.fop;

import com.iv.flash.api.*;
import com.iv.flash.api.shape.*;
import com.iv.flash.api.action.*;
import com.iv.flash.api.button.*;
import com.iv.flash.api.text.*;
import com.iv.flash.parser.*;
import com.iv.flash.util.*;
import com.iv.flash.log.*;

import java.io.*;
import java.util.*;

/**
 * This is a helper class for the SWFRenderer, this does all
 * JGen specific calls, like drawing lines etc etc.
 *
 * @author  Johan "Spocke" Sörlin
 * @version 1.0b
 */

public class FOPScriptBuilder
{
	private Script script;
	private Frame currentFrame;

    private Font currentFont;
   
	private int	layerCount = 2;

    // Dimensions of the current page

    private int pageWidth = 0;
    private int pageHeight = 0;
    
    // Dimensions of the largest page

    private int maxPageWidth = 0;
    private int maxPageHeight = 0;
    
    // TEMPORARY

    FlashFile flashFile = new FlashFile();

	/**
	 * Constructs a new FOPScriptBuilder
	 *
	 */

	public FOPScriptBuilder() 
    {
        script = new Script( 0 );

		loadFont( "Arial.fft" );
	}

    public void startPage( int width, int height )
    {
        pageWidth = millipointsToTwixels( width );
        pageHeight = millipointsToTwixels( height );

        maxPageWidth = ( pageWidth > maxPageWidth ) ? pageWidth : maxPageWidth;
        maxPageHeight = ( pageHeight > maxPageHeight ) ? pageHeight : maxPageHeight;

        currentFrame = script.newFrame();

        // Start with a blank frame

        script.removeAllInstances( currentFrame );
    }

    public Script getScript()
    {
        return script;
    }

    public Rect getMaxPageBounds()
    {
        return new Rect( 0, 0, maxPageWidth, maxPageHeight );
    }

	/**
	 * Adds a new line shape to the FlashMovie.
	 *
	 * @param x1 x1 position in FOP points
	 * @param y1 y1 position in FOP points
	 * @param x2 x2 position in FOP points
	 * @param y1 y1 position in FOP points
	 * @param th thickness in FOP points
	 * @param r red color channel
	 * @param g green color channel
	 * @param b blue color channel
	 */
     
    public void addLine( int x1, int y1, int x2, int y2, int th, float r, float g, float b ) 
    {
		x1 = millipointsToTwixels( x1 );
		y1 = millipointsToTwixels( y1 );
		x2 = millipointsToTwixels( x2 );
		y2 = millipointsToTwixels( y2 );

		th = millipointsToTwixels( th );

        // Translate y axis geometry
        
        y1 = pageHeight - y1;
        y2 = pageHeight - y2;
       
        // Build shape
        
		Shape shape = new Shape();
        
		shape.setLineStyle( new LineStyle( th, new AlphaColor( r, g, b ) ) );
        shape.line( x1, y2, x2, y2 );
		shape.setBounds( new Rect( x1, y1, x2, y2 ) );

		currentFrame.addInstance( shape, layerCount++, new Matrix(), null );
	}

	/**
	 * Adds a new filled rectangle shape to the FlashMovie.
	 *
	 * @param x x position in FOP points
	 * @param y y position in FOP points
	 * @param w width in FOP points
	 * @param h height in FOP points
	 * @param r red color channel
	 * @param g green color channel
	 * @param b blue color channel
	 */

	public void addRect( int x, int y, int w, int h, float r, float g, float b ) 
    {
		x = millipointsToTwixels( x );
		y = millipointsToTwixels( y );
		w = millipointsToTwixels( w );
		h = millipointsToTwixels( h );
        
		// Translate y axis geometry
        
        h = - h;
        y = pageHeight - y;

        // Build shape

		Shape shape = new Shape();
        
		shape.setFillStyle0( FillStyle.newSolid( new AlphaColor( r, g, b ) ) );
        
		Rect movieRect = new Rect( x, y, x + w, y + h );
        shape.rectangle( movieRect );
        shape.setBounds( movieRect );
        
		currentFrame.addInstance( shape, layerCount++, new Matrix(), null );
	}

	/**
	 * Adds a new text element to the FlashMovie.
	 *
	 * @param string String to place in text element
	 * @param pos_x x position in FOP points
	 * @param pos_y y position in FOP points
	 * @param r red color channel
	 * @param g green color channel
	 * @param b blue color channel
	 * @param name font name
	 * @param size font size in FOP points
	 * @param underlined underlined text element
	 */

	public void addText( String string, 
                         int x, int y, 
                         float r, float g, float b, 
                         String name, int size, boolean underlined ) 
    {
		x = millipointsToTwixels( x );
		y = millipointsToTwixels( y );
        
        size = millipointsToTwixels( size ); 

        // Translate y axis geometry

        y = pageHeight - y;

        // Build text

        // FIXME: Does this need to be smarter about determining whether the
        //        font is already loaded? It seems that the file doesn't have
        //        a bunch of extra fontdefs in it, so probably not. Should
        //        investigate.

        loadFont( name );

		Text text = Text.newText( );
        
		TextItem item = new TextItem( string, currentFont, size, new AlphaColor( r, g, b ) );
        
        if ( underlined ) 
        {
            // FIXME: Do we need to draw a line here or is there a way to
            //        set the text to be underlined?
        }
        
		text.addTextItem( item );

        // FIXME: The width bound is completely arbitrary!
        
		text.setBounds( new Rect( 0, 0, ( 10000 ), size ) );

        Matrix position = new Matrix();
        position.translate( x, y - size );

		currentFrame.addInstance( text, layerCount++, position, null );
	}

	/**
	 * Loads a specific font by name fron the JGen fonts directory and sets it as the
	 * current font.
     *
	 * @param fontName font to load
	 */

	private void loadFont( String fontName ) 
    {
        this.currentFont = FontDef.load( fontName );
	}

    /**
     * Convert millipoints ( unit of formatting used by most parts of FOP ) to
     * twixels ( unit used by flash ).
     *
     * 1000 points = 1 pixel = 20 twixels, thus 1 point = .02 twixels
     */

    private int millipointsToTwixels( int points )
    {
        return Math.round( points * 0.02f );
    }

}
