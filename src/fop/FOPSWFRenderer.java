/*
 * $Id$
 *
 * ==========================================================================
 *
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

import org.apache.fop.layout.*;
import org.apache.fop.layout.inline.*;
import org.apache.fop.messaging.MessageHandler;
import org.apache.fop.datatypes.*;
import org.apache.fop.image.*;
import org.apache.fop.svg.*;
import org.apache.fop.render.pdf.*;
import org.apache.fop.viewer.*;
import org.apache.fop.apps.*;

import java.io.*;
import java.util.*;

/**
 * This is a implementation of the FOP Renderer interface that places Flash objects
 * based on FOP data.
 *
 * @author Johan "Spocke" Sörlin
 * @author James Taylor
 */

public class FOPSWFRenderer implements org.apache.fop.render.Renderer 
{
	private int	currentPosX = 0; 
    private int currentPosY = 0;
	private int	currentACPosX = 0;
	private int	currentPage = 0;
	private int	movieWidth = 0; 
    private int movieHeight = 0;
	private AreaTree tree;
    private Hashtable fontNames;
    private Hashtable fontStyles;

	private FOPScriptBuilder flashMovie = new FOPScriptBuilder();

	/**
	 * Constructs a new FOPSWFRenderer
	 */
     
	public FOPSWFRenderer( ) { }

    /**
     * Get the script this renderer is drawing into
     */
    
    public FOPScriptBuilder getScriptBuilder()
    {
        return flashMovie;
    }

	/**
	 * set up the given FontInfo
	 *
	 * @param font_info font info passed from FOP framework
	 */
     
	public void setupFontInfo( FontInfo font_info ) 
    {
		FontSetup.setup( font_info );

        // Setup metrics for flash fonts
        //
        // FIXME: This could be done in a more lazy fashion

        // SansSerif == Arial

		font_info.addMetrics( "Arial.fft", new SWFFontMetric( "Arial.fft" ) );
		font_info.addMetrics( "IArial.fft", new SWFFontMetric( "IArial.fft" ) );
		font_info.addMetrics( "BArial.fft", new SWFFontMetric( "BArial.fft" ) );
		font_info.addMetrics( "BIArial.fft", new SWFFontMetric( "BIArial.fft" ) );

        // Serif == Times New Roman
        
		font_info.addMetrics( "TimesGNewGRoman.fft", new SWFFontMetric( "TimesGNewGRoman.fft" ) ); 
		font_info.addMetrics( "ITimesGNewGRoman.fft", new SWFFontMetric( "ITimesGNewGRoman.fft" ) );
		font_info.addMetrics( "BTimesGNewGRoman.fft", new SWFFontMetric( "BTimesGNewGRoman.fft" ) );
		font_info.addMetrics( "BITimesGNewGRoman.fft", new SWFFontMetric( "BITimesGNewGRoman.fft" ) );

        // MonoSpace == Courier New
        
		font_info.addMetrics( "CourierGNew.fft", new SWFFontMetric( "CourierGNew.fft" ) );
		font_info.addMetrics( "ICourierGNew.fft", new SWFFontMetric( "ICourierGNew.fft" ) );
		font_info.addMetrics( "BCourierGNew.fft", new SWFFontMetric( "BCourierGNew.fft" ) );
		font_info.addMetrics( "BICourierGNew.fft", new SWFFontMetric( "BICourierGNew.fft" ) );

        // FIXME: No symbol fonts yet

		// font_info.addMetrics( "F13", new SWFFontMetric( "Arial.fft" ) ); // (Symbol - bolditalic)
		// font_info.addMetrics( "F14", new SWFFontMetric( "Arial.fft" ) ); // (Symbol - bolditalic)

		// Associate font triples with metrics

        font_info.addFontProperties( "Arial.fft", "sans-serif", "normal", "normal" );
        font_info.addFontProperties( "IArial.fft", "sans-serif", "oblique", "normal" );
        font_info.addFontProperties( "IArial.fft", "sans-serif", "italic", "normal" );
        font_info.addFontProperties( "BArial.fft", "sans-serif", "normal", "bold" );
        font_info.addFontProperties( "BIArial.fft", "sans-serif", "oblique", "bold" );
        font_info.addFontProperties( "BIArial.fft", "sans-serif", "italic", "bold" );
        
        font_info.addFontProperties( "TimesGNewGRoman.fft", "any", "normal", "normal" );
        font_info.addFontProperties( "ITimesGNewGRoman.fft", "any", "italic", "normal" );
        font_info.addFontProperties( "ITimesGNewGRoman.fft", "any", "oblique", "normal" );
        font_info.addFontProperties( "BTimesGNewGRoman.fft", "any", "normal", "bold" );
        font_info.addFontProperties( "BITimesGNewGRoman.fft", "any", "italic", "bold" );
        font_info.addFontProperties( "BITimesGNewGRoman.fft", "any", "oblique", "bold" );

        font_info.addFontProperties( "TimesGNewGRoman.fft", "serif", "normal", "normal" );
        font_info.addFontProperties( "ITimesGNewGRoman.fft", "serif", "oblique", "normal" );
        font_info.addFontProperties( "ITimesGNewGRoman.fft", "serif", "italic", "normal" );
        font_info.addFontProperties( "BTimesGNewGRoman.fft", "serif", "normal", "bold" );
        font_info.addFontProperties( "BITimesGNewGRoman.fft", "serif", "oblique", "bold" );
        font_info.addFontProperties( "BITimesGNewGRoman.fft", "serif", "italic", "bold" );
        
        font_info.addFontProperties( "CourierGNew.fft", "monospace", "normal", "normal" );
        font_info.addFontProperties( "ICourierGNew.fft", "monospace", "oblique", "normal" );
        font_info.addFontProperties( "ICourierGNew.fft", "monospace", "italic", "normal" );
        font_info.addFontProperties( "BCourierGNew.fft", "monospace", "normal", "bold" );
        font_info.addFontProperties( "BICourierGNew.fft", "monospace", "oblique", "bold" );
        font_info.addFontProperties( "BICourierGNew.fft", "monospace", "italic", "bold" );
        
        font_info.addFontProperties( "Arial.fft", "Helvetica", "normal", "normal" );
        font_info.addFontProperties( "IArial.fft", "Helvetica", "oblique", "normal" );
        font_info.addFontProperties( "IArial.fft", "Helvetica", "italic", "normal" );
        font_info.addFontProperties( "BArial.fft", "Helvetica", "normal", "bold" );
        font_info.addFontProperties( "BIArial.fft", "Helvetica", "oblique", "bold" );
        font_info.addFontProperties( "BIArial.fft", "Helvetica", "italic", "bold" );
        
        font_info.addFontProperties( "TimesGNewGRoman.fft", "Times", "normal", "normal" );
        font_info.addFontProperties( "ITimesGNewGRoman.fft", "Times", "oblique", "normal" );
        font_info.addFontProperties( "ITimesGNewGRoman.fft", "Times", "italic", "normal" );
        font_info.addFontProperties( "BTimesGNewGRoman.fft", "Times", "normal", "bold" );
        font_info.addFontProperties( "BITimesGNewGRoman.fft", "Times", "oblique", "bold" );
        font_info.addFontProperties( "BITimesGNewGRoman.fft", "Times", "italic", "bold" );
        
        font_info.addFontProperties( "CourierGNew.fft", "Courier", "normal", "normal" );
        font_info.addFontProperties( "ICourierGNew.fft", "Courier", "oblique", "normal" );
        font_info.addFontProperties( "ICourierGNew.fft", "Courier", "italic", "normal" );
        font_info.addFontProperties( "BCourierGNew.fft", "Courier", "normal", "bold" );
        font_info.addFontProperties( "BICourierGNew.fft", "Courier", "oblique", "bold" );
        font_info.addFontProperties( "BICourierGNew.fft", "Courier", "italic", "bold" );
        
        font_info.addFontProperties( "ITimesGNewGRoman.fft", "Times-Roman", "oblique", "normal" );
        font_info.addFontProperties( "ITimesGNewGRoman.fft", "Times-Roman", "italic", "normal" );
        font_info.addFontProperties( "BTimesGNewGRoman.fft", "Times-Roman", "normal", "bold" );
        font_info.addFontProperties( "BITimesGNewGRoman.fft", "Times-Roman", "oblique", "bold" );
        font_info.addFontProperties( "BITimesGNewGRoman.fft", "Times-Roman", "italic", "bold" );
        font_info.addFontProperties( "TimesGNewGRoman.fft", "Times Roman", "normal", "normal" );
        font_info.addFontProperties( "ITimesGNewGRoman.fft", "Times Roman", "oblique", "normal" );
        font_info.addFontProperties( "ITimesGNewGRoman.fft", "Times Roman", "italic", "normal" );
        font_info.addFontProperties( "BTimesGNewGRoman.fft", "Times Roman", "normal", "bold" );
        font_info.addFontProperties( "BITimesGNewGRoman.fft", "Times Roman", "oblique", "bold" );
        font_info.addFontProperties( "BITimesGNewGRoman.fft", "Times Roman", "italic", "bold" );
        
        font_info.addFontProperties( "CourierGNew.fft", "Computer-Modern-Typewriter", "normal", "normal" );
        
        // No symbol fonts, link these to Arial for now.
        
        font_info.addFontProperties( "Arial.ttf", "Symbol", "normal", "normal" );
        font_info.addFontProperties( "Arial.ttf", "ZapfDingbats", "normal", "normal" );
    }

	/**
	 * Set up renderer options -- Empty
	 *
	 * @param options options passed from FOP framework
	 */

	public void setOptions( java.util.Hashtable options ) { }

	/**
	 * Set the producer of the rendering -- Empty
	 *
	 * @param producer producer passed from FOP framework
	 */

	public void setProducer( String producer ) { }

	/**
	 * render the given area tree to the given stream.
	 * The stream parameter does nothing at this time.
	 *
	 * @param area_tree area tree passed from FOP framework
	 * @param stream stream to write to, ignored
	 */
     
	public void render( AreaTree areaTree, OutputStream stream ) 
        throws IOException, FOPException 
    {
        Enumeration e = areaTree.getPages().elements();
        
        while ( e.hasMoreElements() ) 
        {
            this.renderPage( ( Page ) e.nextElement() );
        }
	}

	/**
	 * render the given area container
	 *
	 * @param area area passed from FOP framework
	 */
     
	public void renderAreaContainer( AreaContainer area ) 
    {
		int oldX = this.currentACPosX;
		int oldY = this.currentPosY;

		if( area.getPosition() == org.apache.fop.fo.properties.Position.ABSOLUTE ) 
        {
			this.currentPosY = area.getYPosition() - 2 * area.getPaddingTop() - 2 * area.getBorderTopWidth();
			this.currentACPosX = area.getXPosition();
		} 
        else if( area.getPosition() == org.apache.fop.fo.properties.Position.RELATIVE ) 
        {
			this.currentPosY -= area.getYPosition();
			this.currentACPosX += area.getXPosition();
		} 
        else if( area.getPosition() == org.apache.fop.fo.properties.Position.STATIC ) 
        {
			this.currentPosY -= area.getPaddingTop() + area.getBorderTopWidth();
			this.currentACPosX += area.getPaddingLeft() + area.getBorderLeftWidth();
		}

		drawFrame( area );
		renderChildren( area );

		if( area.getPosition() != org.apache.fop.fo.properties.Position.STATIC ) 
        {
			this.currentPosY	= oldX;
			this.currentACPosX	= oldY;
		} 
        else
        {
			this.currentPosY -= area.getHeight();
        }
	}

	/**
	 * render the given body area container
	 *
	 * @param area body area container passed from FOP framework
	 */
     
	public void renderBodyAreaContainer( BodyAreaContainer area ) 
    {
		renderAreaContainer( area.getBeforeFloatReferenceArea( ) );
		renderAreaContainer( area.getFootnoteReferenceArea( ) );

		renderChildren( area );
	}

	/**
	 * render the given span area
	 *
	 * @param area span area passed from FOP framework
	 */
     
	public void renderSpanArea( SpanArea area ) 
    {
		renderChildren( area );
	}

	/**
	 * render the given block area
	 *
	 * @param area span block passed from FOP framework
	 */
     
	public void renderBlockArea( BlockArea area ) 
    {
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
     
	public void renderDisplaySpace( DisplaySpace space ) 
    {
		this.currentPosY -= space.getSize( );
	}

	/**
	 * render the given SVG area -- Empty
	 *
	 * @param area area passed from FOP framework
	 */

	public void renderSVGArea( SVGArea area ) { }

	/**
	 * render a foreign object area -- Empty
	 *
	 * @param area area passed from FOP framework
	 */
     
	public void renderForeignObjectArea( ForeignObjectArea area ) { }

	/**
	 * render the given image area -- Empty
	 *
	 * @param area area passed from FOP framework
	 */

	public void renderImageArea( ImageArea area ) { }

	/**
	 * render the given word area
	 *
	 * @param area word area passed from FOP framework
	 */
     
	public void renderWordArea( WordArea area ) 
    {
		flashMovie.addText( area.getText(), 
                            this.currentPosX,  
                            this.currentPosY, 
                            area.getRed(), 
                            area.getGreen(),
                            area.getBlue(),
                            area.getFontState().getFontName(),
                            area.getFontState().getFontSize(),
                            area.getUnderlined() );

		this.currentPosX += area.getContentWidth();
	}

	/**
	 * render the given inline space
	 *
	 * @param space inline space passed from FOP framework
	 */
     
	public void renderInlineSpace( InlineSpace space ) 
    {
		this.currentPosX += space.getSize();
	}

	/**
	 * render the given line area
	 *
	 * @param area line area passed from FOP framework
	 */
     
	public void renderLineArea( LineArea area ) 
    {
		int x = this.currentACPosX + area.getStartIndent();
		int y = this.currentPosY;
		int w = area.getContentWidth();
		int h = area.getHeight();

		this.currentPosY -= area.getPlacementOffset();
		this.currentPosX = x;

		Enumeration e = area.getChildren().elements();
        
		while( e.hasMoreElements() ) 
        {
			org.apache.fop.layout.Box box = (org.apache.fop.layout.Box) e.nextElement();

			if ( box instanceof InlineArea ) 
            {
				InlineArea inlineArea = ( InlineArea ) box;
				this.currentPosY = y - inlineArea.getYOffset();
			} 
            else
            {
				this.currentPosY = y - area.getPlacementOffset();
            }

			box.render( this );
		}

		this.currentPosY = y - h;
	}

	/**
	 * render the given page
	 *
	 * @param page page passed from FOP framework
	 */
     
	public void renderPage( Page page ) 
    {
		BodyAreaContainer body;
		AreaContainer before, after;

        flashMovie.startPage( page.getWidth(), page.getHeight() );

		body = page.getBody();
		before = page.getBefore();
		after = page.getAfter();

		renderBodyAreaContainer( body );

		if ( before != null )
        {
			renderAreaContainer( before );
        }

		if ( after != null )
        {
			renderAreaContainer( after );
        }
	}

	/**
	 * render the leader area
	 *
	 * @param area leader area passed from FOP framework
	 */
     
	public void renderLeaderArea( LeaderArea area ) 
    {
		this.currentPosX += area.getContentWidth( );
	}

	/**
	 * Renders all child objects of an area.
	 *
	 * @param area area to render children on
	 */
     
	protected void renderChildren( Area area ) 
    {
		Enumeration e = area.getChildren().elements();

		while( e.hasMoreElements() ) 
        {
			org.apache.fop.layout.Box box = (org.apache.fop.layout.Box) e.nextElement();
			box.render( this );
		}
	}

	/**
	 * Renders a specific page by page number.
	 *
	 * @param areaTree area tree instance
	 * @param pageNumber page number to render
	 */
     
	protected void render( AreaTree areaTree, int pageNumber ) throws IOException 
    {
		this.renderPage( ( Page ) areaTree.getPages().elementAt( pageNumber ) );
	}

	/**
	 * Draws a frame of a area, filled or outlined.
	 *
	 * @param area area to draw frame around
	 */
     
    private void drawFrame( Area area ) 
    {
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
}
