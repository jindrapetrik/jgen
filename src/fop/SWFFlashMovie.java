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

// * * JGenerator Imports
import com.iv.flash.api.*;
import com.iv.flash.api.shape.*;
import com.iv.flash.api.action.*;
import com.iv.flash.api.button.*;
import com.iv.flash.api.text.*;
import com.iv.flash.parser.*;
import com.iv.flash.util.*;
import com.iv.flash.log.*;

// * * Java Imports
import java.io.*;
import java.util.*;

/**
 * This is a helper class for the SWFRenderer, this does all
 * JGen specific calls, like drawing lines etc etc.
 *
 * @author  Johan "Spocke" Sörlin
 * @version 1.0b
 */
public class SWFFlashMovie {
	/**
	 * Constructs a new SWFFlashMovie with a specific size.
	 *
	 * @param movie_width width in pixels
	 * @param movie_height height in pixels
	 * @param debug_state debug state
	 */
	public SWFFlashMovie( int movie_width, int movie_height, boolean debug_state ) {
		// * * Calculate movie size
		this.movieWidth = movie_width * 20;
		this.movieHeight = movie_height * 20;

		// * * Setup flash file
		this.flashFile = FlashFile.newFlashFile( );

		// * * Setup main script
        com.iv.flash.api.Script script = new com.iv.flash.api.Script( 1 );
        script.setMain( );
        flashFile.setMainScript( script );
		this.currentFrame = script.newFrame( );

		// * * Set movie size
		Rect movieRect = new Rect( 0, 0, movie_width * 20, movie_height * 20 );
		flashFile.setFrameSize( movieRect );

		// * * Make debug rect, if debug is set to true
		if( debug_state == true ) {
			Shape shape = new Shape( );
			shape.setLineStyle( new LineStyle( 1*20, AlphaColor.black ) );
			shape.rectangle( movieRect );
			shape.setBounds( movieRect );

			currentFrame.addInstance( shape, 1, new Matrix( ), null );
		}

		// * * Load default font
		loadFont( "Arial.fft" );

		// * * Setup some data
		this.debugMode = debug_state;
		this.layerCount = 2;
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
    public void addLine( int x1, int y1, int x2, int y2, int th, float r, float g, float b ) {
		x1 = (int) (x1 / 1000f) * 20;
		y1 = (int) (y1 / 1000f) * 20;
		x2 = (int) (x2 / 1000f) * 20;
		y2 = (int) (y2 / 1000f) * 20;
		th = (int) (th / 1000f) * 20;
		y1 = movieHeight - y1;
		y2 = movieHeight - y2;

		Shape shape = new Shape( );
		shape.setLineStyle( new LineStyle( th, new AlphaColor( r, g, b ) ) );
        shape.line( x1, y2, x2, y2 );
		Rect movieRect = new Rect( x1, y1, x2, y2 );
		shape.setBounds( movieRect );

		currentFrame.addInstance( shape, layerCount++, new Matrix( ), null );

		if( this.debugMode ) {
			System.out.println( "<line layer=" + layerCount + ">" );
			System.out.println( "  x1=" + x1 );
			System.out.println( "  y1=" + y1 );
			System.out.println( "  x2=" + x2 );
			System.out.println( "  y2=" + y2 );
			System.out.println( "  r=" + r );
			System.out.println( "  g=" + g );
			System.out.println( "  b=" + b );
			System.out.println( "</line>\n" );
		}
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
	public void addRect( int x, int y, int w, int h, float r, float g, float b ) {
		x = (int) (x / 1000f) * 20;
		y = (int) (y / 1000f) * 20;
		w = (int) (w / 1000f) * 20;
		h = (int) (-h / 1000f) * 20;
		y = movieHeight - y;

		Shape shape = new Shape( );
		shape.setFillStyle0( FillStyle.newSolid( new AlphaColor( r, g, b ) ) );
		Rect movieRect = new Rect( x, y, x + w, y + h );
        shape.rectangle( movieRect );
        shape.setBounds( movieRect );
		currentFrame.addInstance( shape, layerCount++, new Matrix( ), null );

		if( this.debugMode ) {
			System.out.println( "<rectangle layer=" + layerCount + ">" );
			System.out.println( "  x=" + x );
			System.out.println( "  y=" + y );
			System.out.println( "  w=" + w );
			System.out.println( "  h=" + h );
			System.out.println( "  r=" + r );
			System.out.println( "  g=" + g );
			System.out.println( "  b=" + b );
			System.out.println( "</rectangle>\n" );
		}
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
                         int pos_x, int pos_y, 
                         float r, float g, float b, 
                         String name, int size, boolean underlined ) {
		pos_x = (int) (pos_x / 1000f) * 20;
		pos_y = (int) (pos_y / 1000f) * 20;
		pos_y = movieHeight - pos_y;

        int height = ( size / 1000 ) * 20; 

        // FIXME: Does this need to be smarter about determining whether the
        //        font is already loaded? It seems that the file doesn't have
        //        a bunch of extra fontdefs in it, so probably not. Should
        //        investigate.

        loadFont( name );

		Text text = Text.newText( );
        
		TextItem item = new TextItem( string, currentFont, height, new AlphaColor( r, g, b ) );
        
        if ( underlined ) 
        {
            // FIXME: Do we need to draw a line here or is there a way to
            //        set the text to be underlined?
        }
        
		text.addTextItem( item );

        // FIXME: The width bound is completely arbitrary!
        
		text.setBounds( new Rect( 0, 0, ( 10000 ), height ) );

        Matrix position = new Matrix();
        position.translate( pos_x, pos_y - height );
		currentFrame.addInstance( text, layerCount++, position, null );

		if( this.debugMode ) {
			System.out.println( "<statictext layer=" + layerCount + ">" );
			System.out.println( "  string=" + string );
			System.out.println( "  pos_x=" + pos_x );
			System.out.println( "  pos_y=" + pos_y );
			System.out.println( "  r=" + r );
			System.out.println( "  g=" + g );
			System.out.println( "  b=" + b );
			System.out.println( "  name=" + name );
			System.out.println( "  size=" + size );
			System.out.println( "  underlined=" + underlined );
			System.out.println( "</statictext>\n" );
		}
	}

	/**
	 * Generates the Flash movie to the specified stream
	 *
	 * @param output_stream stream to write finished flash movie to
	 */
    public void generate( OutputStream output_stream ) throws IVException, IOException {
		FlashOutput fob = flashFile.generate( );
		BufferedOutputStream bos = new BufferedOutputStream( output_stream );
		bos.write( fob.getBuf( ), 0, fob.getSize( ) );
		bos.flush( );
		bos.close( );

		if( this.debugMode ) {
			System.out.println( "<movie>" );
			System.out.println( "  width=" + (movieWidth / 20) + "px" );
			System.out.println( "  height=" + (movieHeight / 20) + "px" );
			System.out.println( "  layers=" + layerCount );
			System.out.println( "</movie>\n" );
		}
    }

	/**
	 * Changes the debug state of the FlashMovie.
	 * If this is set to true, debug data will be written to console (System.out).
	 *
	 * @param debug_mode debug state
	 */
	public void setDebug( boolean debug_mode ) {
		this.debugMode = debug_mode;
	}

	/**
	 * Loads a specific font by name fron the JGen fonts directory and sets it as the
	 * current font.
	 *
	 * @param font_name font to load
	 */
	private void loadFont( String font_name ) {
		String path;

		// * * Setup fonts path using OS specific separators
		path = this.getInstallDir( );
		path += java.io.File.separator;
		path += "fonts";
		path += java.io.File.separator;
		path += font_name;

		// * * Load and set the font as the current font
		this.currentFont = FontDef.load( path, this.flashFile );
	}

	/**
	 * Returns the JGen installation directory.
	 *
	 * @return JGen home 
	 */
	private String getInstallDir( ) {
		if( this.installDir == null ) {
			this.installDir = System.getProperty( "com.iv.flash.installDir" );

			if( this.installDir == null )
				this.installDir = System.getProperty( "iv.flash.installDir" );

			if( this.installDir == null )
				System.out.println( "Please set property 'com.iv.flash.installDir' to the directory where the JGenerator is installed" );
		}

		return this.installDir;
	}


	// * * Private class data
	private FlashFile	flashFile;
	private Frame		currentFrame;
	private Font		currentFont;
	private int			movieWidth, movieHeight;
	private String		installDir;
	private int			layerCount;
	private boolean		debugMode;
}
