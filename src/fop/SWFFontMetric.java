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
 * Implementation of the FOP FontMetric interface. This class
 * returns information about Flash fonts to the FOP Framework.
 *
 * @author  Johan "Spocke" Sörlin
 * @version 1.0b
 */
public class SWFFontMetric implements org.apache.fop.layout.FontMetric {
	/**
	 * 
	 */
	public SWFFontMetric( String font_name ) {
		this.fontName = font_name;
		this.flashFont = null;
		this.widths = null;
	}

	public int getAscender( int size ) {
		Font	font = getFont( );
		int		realAscent;

		realAscent = font.ascent - (font.descent + font.leading);

		return size * realAscent;
	}

	public int getCapHeight( int size ) {
		return this.getAscender( size );
	}

	public int getDescender( int size ) {
		Font font = getFont( );

		return (-1 * size * font.descent);
	}

	public int getFirstChar( )  {
		return 0;
	}

	public int getLastChar( ) {
		return 255;
	}

	public int[] getWidths( int size ) {
		Font font = getFont( );

		if( this.widths == null ) {
			this.widths = new int[255];

			for( int i=0; i<this.widths.length; i++ ) {
				int code = font.getIndex( (char) i );
				this.widths[i] = size * (font.getAdvanceValue( code )*2);
			}
		}

		return this.widths;
	}

	public int getXHeight( int size ) {
		Font font = getFont( );

		return (size + (font.ascent*1000) + (font.descent*1000)) * 1000;
	}

	public int width( int i, int size ) {
		Font font = getFont( );
		int width, code;

		code = font.getIndex( (char) i );
		width = font.getAdvanceValue( code );

		// * * If space divide?
		if (i <= 32)
			width = (int) (width / 1.4f);

		return width * size;
	}

	private Font getFont( ) {
		if( this.flashFont == null )
			this.flashFont = loadFont( this.fontName );

		return this.flashFont;
	}

	/**
	 * Returns the JGen installation directory.
	 *
	 * @return  Flash AlphaColor instance
	 */
	private String getInstallDir( ) {
		if( installDir == null ) {
			installDir = System.getProperty( "com.iv.flash.installDir" );

			if( installDir == null )
				installDir = System.getProperty( "iv.flash.installDir" );

			if( installDir == null )
				System.out.println( "Please set property 'com.iv.flash.installDir' to the directory where the JGenerator is installed" );
		}

		return this.installDir;
	}

	/**
	 * Returns a specific font by name from the JGen fonts directory.
	 *
	 * @param font_name font to load
	 * @return font loaded from "fonts" in the JGen directory.
	 */
	private Font loadFont( String font_name ) {
		String path;

		// * * Setup fonts path using OS specific separators
		path = this.getInstallDir( );
		path += java.io.File.separator;
		path += "fonts";
		path += java.io.File.separator;
		path += font_name;

		// * * Load and set the font as the current font
		return FontDef.load( path, FlashFile.newFlashFile( ) );
	}

	// * * Private class methods
	private String				fontName;
	private Font				flashFont;
	private int					widths[];
	private static String		installDir = null;
}
