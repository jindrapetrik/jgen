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

// * * FOP Imports
import org.apache.fop.layout.*;
import org.apache.fop.layout.inline.*;
import org.apache.fop.messaging.MessageHandler;
import org.apache.fop.datatypes.*;
import org.apache.fop.image.*;
import org.apache.fop.svg.*;
import org.apache.fop.render.pdf.*;
import org.apache.fop.viewer.*;
import org.apache.fop.apps.*;

// * * Java Imports
import java.io.*;
import java.util.*;

/**
 * This is a implementation of the FOP Renderer interface that places Flash objects
 * based on FOP data.
 *
 * @author  Johan "Spocke" Sörlin
 * @version 1.0b
 */
public class SWFRenderer implements org.apache.fop.render.Renderer {
	/**
	 * Constructs a new SWFRenderer
	 */
	public SWFRenderer( ) {
		// * * Initialize data members
		this.currentPosX	= 0;
		this.currentPosY	= 0;
		this.currentACPosX	= 0;
		this.currentPage	= 0;
		this.movieWidth		= 0;
		this.movieHeight	= 0;
		this.flashMovie		= null;
		this.tree			= null;
		this.fontNames		= null;
		this.fontStyles		= null;
		this.debugMode		= false;
	}

	/**
	 * set up the given FontInfo
	 *
	 * @param font_info font info passed from FOP framework
	 */
	public void setupFontInfo( FontInfo font_info ) {
		FontSetup.setup( font_info );
  
		// * * Setup matrics for all default fonts
		font_info.addMetrics( "F1", new SWFFontMetric( "Arial.fft" ) );  // (SansSerif - normal)
		font_info.addMetrics( "F2", new SWFFontMetric( "Arial.fft" ) );  // (SansSerif - italic)
		font_info.addMetrics( "F3", new SWFFontMetric( "Arial.fft" ) );  // (SansSerif - bold)
		font_info.addMetrics( "F4", new SWFFontMetric( "Arial.fft" ) );  // (SansSerif - bolditalic)
		font_info.addMetrics( "F5", new SWFFontMetric( "Arial.fft" ) );  // (Serif - normal)
		font_info.addMetrics( "F6", new SWFFontMetric( "Arial.fft" ) );  // (Serif - italic)
		font_info.addMetrics( "F7", new SWFFontMetric( "Arial.fft" ) );  // (Serif - bold)
		font_info.addMetrics( "F8", new SWFFontMetric( "Arial.fft" ) );  // (Serif - bolditalic)
		font_info.addMetrics( "F5", new SWFFontMetric( "Arial.fft" ) );  // (Serif - normal)
		font_info.addMetrics( "F6", new SWFFontMetric( "Arial.fft" ) );  // (Serif - italic)
		font_info.addMetrics( "F7", new SWFFontMetric( "Arial.fft" ) );  // (Serif - bold)
		font_info.addMetrics( "F8", new SWFFontMetric( "Arial.fft" ) );  // (Serif - bolditalic)
		font_info.addMetrics( "F9", new SWFFontMetric( "Arial.fft" ) );  // (MonoSpaced - normal)
		font_info.addMetrics( "F10", new SWFFontMetric( "Arial.fft" ) ); // (MonoSpaced - italic)
		font_info.addMetrics( "F11", new SWFFontMetric( "Arial.fft" ) ); // (MonoSpaced - bold)
		font_info.addMetrics( "F12", new SWFFontMetric( "Arial.fft" ) ); // (MonoSpaced - bolditalic)
		font_info.addMetrics( "F13", new SWFFontMetric( "Arial.fft" ) ); // (Symbol - bolditalic)
		font_info.addMetrics( "F14", new SWFFontMetric( "Arial.fft" ) ); // (Symbol - bolditalic)

		// * * Add fonts properties, seems to be a lookup table for XSL-FO fonts
        font_info.addFontProperties( "F5", "any", "normal", "normal" );
        font_info.addFontProperties( "F6", "any", "italic", "normal" );
        font_info.addFontProperties( "F6", "any", "oblique", "normal" );
        font_info.addFontProperties( "F7", "any", "normal", "bold" );
        font_info.addFontProperties( "F8", "any", "italic", "bold" );
        font_info.addFontProperties( "F8", "any", "oblique", "bold" );
        font_info.addFontProperties( "F1", "sans-serif", "normal", "normal" );
        font_info.addFontProperties( "F2", "sans-serif", "oblique", "normal" );
        font_info.addFontProperties( "F2", "sans-serif", "italic", "normal" );
        font_info.addFontProperties( "F3", "sans-serif", "normal", "bold" );
        font_info.addFontProperties( "F4", "sans-serif", "oblique", "bold" );
        font_info.addFontProperties( "F4", "sans-serif", "italic", "bold" );
        font_info.addFontProperties( "F5", "serif", "normal", "normal" );
        font_info.addFontProperties( "F6", "serif", "oblique", "normal" );
        font_info.addFontProperties( "F6", "serif", "italic", "normal" );
        font_info.addFontProperties( "F7", "serif", "normal", "bold" );
        font_info.addFontProperties( "F8", "serif", "oblique", "bold" );
        font_info.addFontProperties( "F8", "serif", "italic", "bold" );
        font_info.addFontProperties( "F9", "monospace", "normal", "normal" );
        font_info.addFontProperties( "F10", "monospace", "oblique", "normal" );
        font_info.addFontProperties( "F10", "monospace", "italic", "normal" );
        font_info.addFontProperties( "F11", "monospace", "normal", "bold" );
        font_info.addFontProperties( "F12", "monospace", "oblique", "bold" );
        font_info.addFontProperties( "F12", "monospace", "italic", "bold" );
        font_info.addFontProperties( "F1", "Helvetica", "normal", "normal" );
        font_info.addFontProperties( "F2", "Helvetica", "oblique", "normal" );
        font_info.addFontProperties( "F2", "Helvetica", "italic", "normal" );
        font_info.addFontProperties( "F3", "Helvetica", "normal", "bold" );
        font_info.addFontProperties( "F4", "Helvetica", "oblique", "bold" );
        font_info.addFontProperties( "F4", "Helvetica", "italic", "bold" );
        font_info.addFontProperties( "F5", "Times", "normal", "normal" );
        font_info.addFontProperties( "F6", "Times", "oblique", "normal" );
        font_info.addFontProperties( "F6", "Times", "italic", "normal" );
        font_info.addFontProperties( "F7", "Times", "normal", "bold" );
        font_info.addFontProperties( "F8", "Times", "oblique", "bold" );
        font_info.addFontProperties( "F8", "Times", "italic", "bold" );
        font_info.addFontProperties( "F9", "Courier", "normal", "normal" );
        font_info.addFontProperties( "F10", "Courier", "oblique", "normal" );
        font_info.addFontProperties( "F10", "Courier", "italic", "normal" );
        font_info.addFontProperties( "F11", "Courier", "normal", "bold" );
        font_info.addFontProperties( "F12", "Courier", "oblique", "bold" );
        font_info.addFontProperties( "F12", "Courier", "italic", "bold" );
        font_info.addFontProperties( "F13", "Symbol", "normal", "normal" );
        font_info.addFontProperties( "F14", "ZapfDingbats", "normal", "normal" );
        font_info.addFontProperties( "F5", "Times-Roman", "normal", "normal" );
        font_info.addFontProperties( "F6", "Times-Roman", "oblique", "normal" );
        font_info.addFontProperties( "F6", "Times-Roman", "italic", "normal" );
        font_info.addFontProperties( "F7", "Times-Roman", "normal", "bold" );
        font_info.addFontProperties( "F8", "Times-Roman", "oblique", "bold" );
        font_info.addFontProperties( "F8", "Times-Roman", "italic", "bold" );
        font_info.addFontProperties( "F5", "Times Roman", "normal", "normal" );
        font_info.addFontProperties( "F6", "Times Roman", "oblique", "normal" );
        font_info.addFontProperties( "F6", "Times Roman", "italic", "normal" );
        font_info.addFontProperties( "F7", "Times Roman", "normal", "bold" );
        font_info.addFontProperties( "F8", "Times Roman", "oblique", "bold" );
        font_info.addFontProperties( "F8", "Times Roman", "italic", "bold" );
        font_info.addFontProperties( "F9", "Computer-Modern-Typewriter", "normal", "normal" );
	}

	/**
	 * set up renderer options
	 *
	 * @param options options passed from FOP framework
	 */
	public void setOptions( java.util.Hashtable options ) {
	}

	/**
	 * set the producer of the rendering
	 *
	 * @param producer producer passed from FOP framework
	 */
	public void setProducer( String producer ) {
	}

	/**
	 * render the given area tree to the given stream.
	 * The stream parameter does nothing at this time.
	 *
	 * @param area_tree area tree passed from FOP framework
	 * @param stream stream to write to, this parameter does nothing at this time.
	 */
	public void render( AreaTree area_tree, OutputStream stream ) throws IOException, FOPException {
		render( area_tree, 0 );
	}

	/**
	 * render the given area container
	 *
	 * @param area area passed from FOP framework
	 */
	public void renderAreaContainer( AreaContainer area ) {
		int oldX = this.currentACPosX;
		int oldY = this.currentPosY;

		if( area.getPosition( ) == org.apache.fop.fo.properties.Position.ABSOLUTE ) {
			this.currentPosY = area.getYPosition( ) - 2 * area.getPaddingTop( ) - 2 * area.getBorderTopWidth( );
			this.currentACPosX = area.getXPosition( );
		} else if( area.getPosition( ) == org.apache.fop.fo.properties.Position.RELATIVE ) {
			this.currentPosY -= area.getYPosition( );
			this.currentACPosX += area.getXPosition( );
		} else if( area.getPosition( ) == org.apache.fop.fo.properties.Position.STATIC ) {
			this.currentPosY -= area.getPaddingTop() + area.getBorderTopWidth( );
			this.currentACPosX += area.getPaddingLeft() + area.getBorderLeftWidth( );
		}

		drawFrame( area );
		renderChildren( area );

		if( area.getPosition( ) != org.apache.fop.fo.properties.Position.STATIC ) {
			this.currentPosY	= oldX;
			this.currentACPosX	= oldY;
		} else
			this.currentPosY -= area.getHeight( );
	}

	/**
	 * render the given body area container
	 *
	 * @param area body area container passed from FOP framework
	 */
	public void renderBodyAreaContainer( BodyAreaContainer area ) {
		renderAreaContainer( area.getBeforeFloatReferenceArea( ) );
		renderAreaContainer( area.getFootnoteReferenceArea( ) );

		renderChildren( area );
	}

	/**
	 * render the given span area
	 *
	 * @param area span area passed from FOP framework
	 */
	public void renderSpanArea( SpanArea area ) {
		renderChildren( area );
	}

	/**
	 * render the given block area
	 *
	 * @param area span block passed from FOP framework
	 */
	public void renderBlockArea( BlockArea area ) {
		this.currentPosY -= ( area.getPaddingTop( ) + area.getBorderTopWidth( ) );

		drawFrame( area );
		renderChildren( area );

		this.currentPosY -= ( area.getPaddingBottom( ) + area.getBorderBottomWidth( ) );
	}

	/**
	 * render the display space area
	 *
	 * @param space display space passed from FOP framework
	 */
	public void renderDisplaySpace( DisplaySpace space ) {
		this.currentPosY -= space.getSize( );
	}

	/**
	 * render the given SVG area
	 *
	 * @param area area passed from FOP framework
	 */
	public void renderSVGArea( SVGArea area ) {
	}

	/**
	 * render a foreign object area
	 *
	 * @param area area passed from FOP framework
	 */
	public void renderForeignObjectArea( ForeignObjectArea area ) {
	}

	/**
	 * render the given image area
	 *
	 * @param area area passed from FOP framework
	 */
	public void renderImageArea( ImageArea area ) {
	}

	/**
	 * render the given word area
	 *
	 * @param area word area passed from FOP framework
	 */
	public void renderWordArea( WordArea area ) {
		String	fontName;
		int		fontSize;
		float	r, g, b;
		boolean	underlined;

		fontName = area.getFontState( ).getFontName( );
		fontSize = area.getFontState( ).getFontSize( );
		underlined = area.getUnderlined( );

		r = area.getRed( );
		g = area.getGreen( );
		b = area.getBlue( );

		flashMovie.addText( area.getText( ), this.currentPosX, this.currentPosY, r, g, b, fontName, fontSize, underlined );

		this.currentPosX += area.getContentWidth( );
	}

	/**
	 * render the given inline space
	 *
	 * @param space inline space passed from FOP framework
	 */
	public void renderInlineSpace( InlineSpace space ) {
		this.currentPosX += space.getSize( );
	}

	/**
	 * render the given line area
	 *
	 * @param area line area passed from FOP framework
	 */
	public void renderLineArea( LineArea area ) {
		int x = this.currentACPosX + area.getStartIndent( );
		int y = this.currentPosY;
		int w = area.getContentWidth();
		int h = area.getHeight();

		this.currentPosY -= area.getPlacementOffset( );
		this.currentPosX = x;

		Enumeration e = area.getChildren( ).elements( );
		while( e.hasMoreElements( ) ) {
			org.apache.fop.layout.Box box = (org.apache.fop.layout.Box) e.nextElement( );

			if( box instanceof InlineArea ) {
				InlineArea inlineArea = (InlineArea) box;
				this.currentPosY = y - inlineArea.getYOffset( );
			} else
				this.currentPosY = y - area.getPlacementOffset( );

			box.render( this );
		}

		this.currentPosY = y - h;
	}

	/**
	 * render the given page
	 *
	 * @param page page passed from FOP framework
	 */
	public void renderPage( Page page ) {
		BodyAreaContainer		body;
		AreaContainer			before, after;

		body	= page.getBody( );
		before	= page.getBefore( );
		after	= page.getAfter( );

		renderBodyAreaContainer( body );

		if( before != null )
			renderAreaContainer( before );

		if( after != null )
			renderAreaContainer( after );
	}

	/**
	 * render the leader area
	 *
	 * @param area leader area passed from FOP framework
	 */
	public void renderLeaderArea( LeaderArea area ) {
		this.currentPosX += area.getContentWidth( );
	}

	/**
	 * Changes the debug mode state, if this is set to true debug data
	 * will be written to console (System.out).
	 *
	 * @param debug_mode debug mode state
	 */
	public void setDebug( boolean debug_mode ) {
		this.debugMode = debug_mode;
	}

	/**
	 * Generates the Flash movie to the given output stream.
	 *
	 * @param output_stream stream to write finished Flash movie to
	 */
	public void generate( OutputStream output_stream ) throws com.iv.flash.util.IVException, java.io.IOException {
		if( flashMovie != null )
			this.flashMovie.generate( output_stream );
	}

	/**
	 * Renders all child objects of an area.
	 *
	 * @param area area to render children on
	 */
	protected void renderChildren( Area area ) {
		Enumeration e = area.getChildren( ).elements( );

		while( e.hasMoreElements( ) ) {
			org.apache.fop.layout.Box box = (org.apache.fop.layout.Box) e.nextElement( );
			box.render( this );
		}
	}

	/**
	 * Renders a specific page by page number.
	 *
	 * @param area_tree area tree instance
	 * @param page_num page number to render
	 */
	protected void render( AreaTree area_tree, int page_num ) throws IOException {
		Page page = (Page) area_tree.getPages( ).elementAt( page_num );

		// * * Initialize Flash movie if it is'nt initialized
		if( this.flashMovie == null ) {
			this.tree = area_tree;
			this.movieWidth  = 0;
			this.movieHeight = 0;

			// * * Calculate needed movie size
			Enumeration enumeration = area_tree.getPages( ).elements( );
			for( int i=0; enumeration.hasMoreElements( ); i++ ) {
				Page tmpPage = (Page) enumeration.nextElement( );

				int pageWidth  = (int) ( (float) tmpPage.getWidth( )  / 1000f );
				int pageHeight = (int) ( (float) tmpPage.getHeight( ) / 1000f );

				// * * If bigger page, then use width
				if( pageWidth > this.movieWidth )
					this.movieWidth = pageWidth;

				// * * Add the page size to the movie size
				this.movieHeight += pageHeight;
			}

			this.flashMovie = new SWFFlashMovie( this.movieWidth, this.movieHeight, this.debugMode );
		}

		this.renderPage( page );
	}

	/**
	 * Draws a frame of a area, filled or outlined.
	 *
	 * @param area area to draw frame around
	 */
    private void drawFrame( Area area ) {
		int x = this.currentACPosX;
		int h = area.getContentHeight( );
		int w = area.getContentWidth( );

		if( area instanceof BlockArea )
			x += ((BlockArea) area).getStartIndent( );

		int y = this.currentPosY;
		ColorType bg = area.getBackgroundColor( );

		x = x - area.getPaddingLeft( );
		y = y + area.getPaddingTop( );
		w = w + area.getPaddingLeft( ) + area.getPaddingRight( );
		h = h + area.getPaddingTop( ) + area.getPaddingBottom( );

		if( (bg != null) && (bg.alpha( ) == 0) )
			flashMovie.addRect( x, y, w, -h, bg.red( ), bg.green( ), bg.blue( ) );

		x = x - area.getBorderLeftWidth( );
		y = y + area.getBorderTopWidth( );
		w = w + area.getBorderLeftWidth( ) + area.getBorderRightWidth( );
		h = h + area.getBorderTopWidth( ) + area.getBorderBottomWidth( );

		BorderAndPadding bp = area.getBorderAndPadding( );
		ColorType borderColor;

		if( area.getBorderTopWidth() != 0 ) {
			borderColor = bp.getBorderColor( BorderAndPadding.TOP );
			flashMovie.addLine( x, y, x + w, y, area.getBorderTopWidth( ), borderColor.red( ), borderColor.green( ), borderColor.blue( ) );
		}

		if( area.getBorderLeftWidth() != 0 ) {
			borderColor = bp.getBorderColor( BorderAndPadding.LEFT );
			flashMovie.addLine( x, y, x, y - h, area.getBorderLeftWidth( ), borderColor.red( ), borderColor.green(), borderColor.blue( ) );
		}

		if( area.getBorderRightWidth( ) != 0 ) {
			borderColor = bp.getBorderColor( BorderAndPadding.RIGHT );
			flashMovie.addLine( x + w, y, x + w, y - h, area.getBorderRightWidth( ), borderColor.red( ), borderColor.green( ), borderColor.blue( ) );
		}

		if( area.getBorderBottomWidth( ) != 0 ) {
			borderColor = bp.getBorderColor( BorderAndPadding.BOTTOM );
			flashMovie.addLine( x, y - h, x + w, y - h, area.getBorderBottomWidth( ), borderColor.red( ), borderColor.green( ), borderColor.blue( ) );
		}
    }

	// * * Private class datamembers
	private int				currentPosX, currentPosY;
	private int				currentACPosX;
	private int				currentPage;
	private int				movieWidth, movieHeight;
	private AreaTree		tree;
	private SWFFlashMovie	flashMovie;
    private Hashtable		fontNames;
    private Hashtable		fontStyles;
	private boolean			debugMode;
}
