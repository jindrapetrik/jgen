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

package com.iv.flash.api.shape;

import java.io.PrintStream;
import java.awt.geom.*;
import java.util.*;

import com.iv.flash.parser.*;
import com.iv.flash.util.*;
import com.iv.flash.api.*;

/**
 * Shape.
 * <P>
 * Shapes are defined by a list of edges called a path. A path may be closed - where the start
 * and end of the path meet to close the figure, or open - where the path forms an
 * open-ended stroke. A path may contain a mixture of straight edges, curved edges, and
 * "pen up and move" commands.  The latter allows multiple disconnected figures to be
 * described by a single shape structure. (see MoveTo flag)
 * <P>
 * A fill style defines the appearance of an area enclosed by a path. Fill styles supported
 * by SWF include a color, a gradient, or a bitmapped image.<BR>
 * A line style defines the appearance of the outline of a path. The line style may be a stroke
 * of any thickness and color.
 * <P>
 * SWF format allows each edge to have its own line and fill style.
 * This can have unpredictable results when fill styles change in the middle of a path.
 * <P>
 * Flash also supports two fill styles per edge, one for each side of the edge:
 * FillStyle0 and FillStyle1. FillStyle0 should always be used first and then
 * FillStyle1 if the shape is filled on both sides of the edge.
 * <P>
 * A shape is comprised of the following elements:
 * <UL>
 * <LI>CharacterId - A 16-bit value that uniquely identifies this shape as a
 *     'character' in the dictionary.  The CharacterId can be referred to in
 *     control tags such as PlaceObject. Characters can be re-used and combined
 *     with other characters to make more complex shapes.
 * <LI>Bounding box - The rectangle that completely encloses the shape.
 * <LI>Fill style array - A list of all the fill styles used in a shape.
 * <LI>Line style array - A list of all the line styles used in a shape.
 * <LI>Shape-record array - A list of shape-records.  Shape-records can define straight
 *     or curved edges, style changes, or move the drawing position.
 * </UL>
 * Note: Line and fill styles are defined once only, and may be used (and re-used) by
 * any of the edges in the shape.
 * <p>
 * Note that objects of this class will always be generated as DefineShape3 tags which
 * means that all the colors used in the shape (in line and fillstyles) have to be AlphaColors!
 *
 * @author Dmitry Skavish
 */
public final class Shape extends FlashDef {

    private StyleBlock style_block;
    private Rectangle2D bounds;                         // bounding box of this shape
    private int tagcode;                                // tag of this shape

    // temp variables used to track pen movement
    private int lastX = Integer.MAX_VALUE;
    private int lastY = Integer.MAX_VALUE;

    /**
     * Creates new empty shape (Shape3 - all colors with alpha)
     */
    public Shape() {
        this( Tag.DEFINESHAPE3 );
        newStyleBlock();
    }

    /**
     * Returns vector of shape records.
     *
     * @return vector of shape records
     */
    public IVVector getShapeRecords() {
        return style_block.shapeRecords;
    }

    /**
     * Returns array of shape styles
     *
     * @return object representing array of shape styles
     */
    public ShapeStyle getShapeStyle() {
        return style_block.shapeStyles;
    }

    /**
     * Adds specified fill style to the array of shape styles.
     * <p>
     * Note: colors used in the specified fillstyle have to be AlphaColors
     *
     * @param fillStyle specified fill style
     * @return index of added fill style in the array
     */
    public int addFillStyle( FillStyle fillStyle ) {
        return getShapeStyle().addFillStyle( fillStyle );
    }

    /**
     * Adds specified line style to the array of shape styles
     * <p>
     * Note: colors used in the specified linestyle have to be AlphaColors
     *
     * @param lineStyle specified line style
     * @return index of added line style in the array
     */
    public int addLineStyle( LineStyle lineStyle ) {
        return getShapeStyle().addLineStyle( lineStyle );
    }

    /**
     * Draws curve record.<p>
     * All coordinates are in twixels.
     *
     * @param cx     X control point
     * @param cy     Y control point
     * @param ax     X anchor point
     * @param ay     Y anchor point
     */
    public void drawCurveTo( int cx, int cy, int ax, int ay ) {
        getShapeRecords().addElement( new CurvedEdgeRecord(cx-lastX,cy-lastY,ax-cx,ay-cy) );
        lastX = ax;
        lastY = ay;
    }

    /**
     * Draws curve record.<p>
     * All coordinates are in twixels.
     *
     * @param ax1    X anchor point 1
     * @param ay1    Y anchor point 1
     * @param cx     X control point
     * @param cy     Y control point
     * @param ax2    X anchor point 2
     * @param ay2    Y anchor point 2
     */
    public void drawCurve( int ax1, int ay1, int cx, int cy, int ax2, int ay2 ) {
        movePenTo( ax1, ay1 );
        getShapeRecords().addElement( new CurvedEdgeRecord(cx-lastX,cy-lastY,ax2-cx,ay2-cy) );
        lastX = ax2;
        lastY = ay2;
    }

    /**
     * Draws a straight line from current position to the specified one.<p>
     * All coordinates are in twixels.
     *
     * @param x      X coordinate draw the line to
     * @param y      Y coordinate draw the line to
     */
    public void drawLineTo( int x, int y ) {
        int dx = x-lastX;
        int dy = y-lastY;
        if( dx == 0 ) {
            if( dy == 0 ) return;
            getShapeRecords().addElement( StrightEdgeRecord.newVLine(dy) );
        } else if( dy == 0 ) {
            if( dx == 0 ) return;
            getShapeRecords().addElement( StrightEdgeRecord.newHLine(dx) );
        } else {
            getShapeRecords().addElement( StrightEdgeRecord.newLine(dx,dy) );
        }
        lastX = x;
        lastY = y;
    }

    /**
     * Draws a straight line from current position to the specified one.<p>
     * All coordinates are in twixels!
     *
     * @param p     end point
     */
    public void drawLineTo( Point2D p ) {
        drawLineTo( (int) p.getX(), (int) p.getY() );
    }

    /**
     * Draws a straight line specified by its both ends.
     * <P>
     * Moves pen to start of the line (if needed) and draws
     * the line to its end.
     * All coordinates are in twixels.
     *
     * @param x1     X of the beginning of the line
     * @param y1     Y of the beginning of the line
     * @param x2     X of the end of the line
     * @param y2     Y of the end of the line
     */
    public void drawLine( int x1, int y1, int x2, int y2 ) {
        movePenTo( x1, y1 );
        drawLineTo( x2, y2 );
    }

    /**
     * Draws a rectangle specified by its top-left corner and width and height
     * <p>
     * All coordinates are in twixels.
     *
     * @param x      x coordinates of top-left corner of the rectangle
     * @param y      y coordinates of top-left corner of the rectangle
     * @param width  width of the rectangle
     * @param height height of the rectangle
     */
    public void drawRectangle( int x, int y, int width, int height ) {
        movePenTo( x, y );
        drawLineTo( x+width, y );
        drawLineTo( x+width, y+height );
        drawLineTo( x, y+height );
        drawLineTo( x, y );
    }

    /**
     * Draws a rectangle specified by {@link java.awt.geom.Rectangle2D}
     * <p>
     * All coordinates are in twixels.
     *
     * @param r      specified rectangle
     */
    public void drawRectangle( Rectangle2D r ) {
        drawRectangle( (int)r.getX(), (int)r.getY(), (int)r.getWidth(), (int)r.getHeight() );
    }

    /**
     * Moves pen to the specified position.<p>
     * All coordinates are in twixels.
     *
     * @param x      new current X
     * @param y      new current Y
     */
    public void movePenTo( int x, int y ) {
        if( lastX != x || lastY != y ) {
            StyleChangeRecord sc = getStyleChange();
            sc.addFlags( StyleChangeRecord.MOVETO );
            sc.setDeltaX(x);
            sc.setDeltaY(y);
            lastX = x;
            lastY = y;
        }
    }

    /**
     * Moves pen to the specified point.<p>
     * All coordinates are in twixels!
     *
     * @param p     new pen position
     */
    public void movePenTo( Point2D p ) {
        movePenTo( (int) p.getX(), (int) p.getY() );
    }

    /**
     * Draw AWT Shape
     * <P>
     * All shape coordinates are in twixels!
     *
     * @param shape  AWT shape
     */
    public void drawAWTShape( java.awt.Shape shape ) {
        PathIterator pi = shape.getPathIterator(null);
        drawAWTPathIterator(pi);
    }

    /**
     * Draw AWT Shape
     * <P>
     * All shape coordinates are in twixels!
     *
     * @param shape  AWT shape
     */
    public void drawAWTShape( java.awt.Shape shape, AffineTransform matrix ) {
        PathIterator pi = shape.getPathIterator(matrix);
        drawAWTPathIterator(pi);
    }

    /**
     * Draw AWT PathIterator
     * <P>
     * All coordinates are in twixels!
     *
     * @param pi   AWT PathIterator
     */
    public void drawAWTPathIterator( java.awt.geom.PathIterator pi ) {
        double[] coords = new double[6];

        int last_move_x = 0;
        int last_move_y = 0;

        Enumeration colors = null;
        if( GeomHelper.debug ) {
            colors = AlphaColor.getAllColors();
        }

        while( !pi.isDone() ) {
            int type = pi.currentSegment( coords );
            switch( type ) {
                case PathIterator.SEG_MOVETO: {
                    last_move_x = (int) coords[0];
                    last_move_y = (int) coords[1];
                    movePenTo( last_move_x, last_move_y );
                    if( GeomHelper.debug ) {
                        System.out.println( "SEG_MOVETO: ("+last_move_x+","+last_move_y+")" );
                    }
                    break;
                }
                case PathIterator.SEG_CLOSE: {
                    drawLineTo( last_move_x, last_move_y );
                    if( GeomHelper.debug ) {
                        System.out.println( "SEG_CLOSE: ("+last_move_x+","+last_move_y+")" );
                    }
                    break;
                }
                case PathIterator.SEG_LINETO: {
                    int x = (int) coords[0];
                    int y = (int) coords[1];
                    drawLineTo( x, y );
                    if( GeomHelper.debug ) {
                        System.out.println( "SEG_LINETO: ("+x+","+y+")" );
                    }
                    break;
                }
                case PathIterator.SEG_QUADTO: {
                    int cx = (int) coords[0];
                    int cy = (int) coords[1];
                    int ax = (int) coords[2];
                    int ay = (int) coords[3];
                    drawCurveTo( cx, cy, ax, ay );
                    if( GeomHelper.debug ) {
                        System.out.println( "SEG_QUADTO: ("+cx+","+cy+"), ("+ax+","+ay+")" );
                    }
                    break;
                }
                case PathIterator.SEG_CUBICTO: {
                    double c1x = coords[0];
                    double c1y = coords[1];
                    double c2x = coords[2];
                    double c2y = coords[3];
                    double ax  = coords[4];
                    double ay  = coords[5];
                    if( GeomHelper.debug ) {
                        System.out.println( "SEG_CUBICTO: ("+c1x+","+c1y+"), ("+c2x+","+c2y+"), ("+
                                            ax+","+ay+")" );
                    }

                    // construct coefficients of qubic curve
                    Point2D p0 = new Point2D.Double(lastX, lastY);
                    Point2D p1 = new Point2D.Double(c1x, c1y);
                    Point2D p2 = new Point2D.Double(c2x, c2y);
                    Point2D p3 = new Point2D.Double(ax, ay);

                    // break cubic curve into qudratic one
                    Point2D[] quad_curves = GeomHelper.CubicToQudratricBezier(p0, p1, p2, p3);

                    // draw resulting quadratic curves
                    for( int i=0; i<quad_curves.length; i+=3 ) {
                        int ax1 = (int) quad_curves[i].getX();
                        int ay1 = (int) quad_curves[i].getY();
                        int cx  = (int) quad_curves[i+1].getX();
                        int cy  = (int) quad_curves[i+1].getY();
                        int ax2 = (int) quad_curves[i+2].getX();
                        int ay2 = (int) quad_curves[i+2].getY();
                        drawCurve(ax1, ay1, cx, cy, ax2, ay2);
                    }

                    if( GeomHelper.debug ) {
                        int save_line_style = getLineStyleIndex();
                        IVVector debugData = GeomHelper.debugData;
                        for( int i=0; i<debugData.size(); ) {
                            Point2D q0 = (Point2D) debugData.elementAt(i++);
                            Point2D q1 = (Point2D) debugData.elementAt(i++);
                            Point2D q2 = (Point2D) debugData.elementAt(i++);
                            Point2D cmp = (Point2D) debugData.elementAt(i++);
                            Point2D qmp = (Point2D) debugData.elementAt(i++);

                            if( !colors.hasMoreElements() ) {
                                colors = AlphaColor.getAllColors();
                            }
                            AlphaColor color = (AlphaColor) colors.nextElement();
                            setLineStyle( new LineStyle(20,color) );
                            movePenTo( q0 );
                            drawLineTo( q1 );
                            drawLineTo( q2 );
                            Point2D cmp0 = new Point2D.Double( cmp.getX()-20, cmp.getY() );
                            Point2D cmp1 = new Point2D.Double( cmp.getX()+20, cmp.getY() );
                            movePenTo( cmp0 );
                            drawLineTo( cmp1 );
                            Point2D qmp0 = new Point2D.Double( qmp.getX(), qmp.getY()-20 );
                            Point2D qmp1 = new Point2D.Double( qmp.getX(), qmp.getY()+20 );
                            movePenTo( qmp0 );
                            drawLineTo( qmp1 );
                            if( i>=debugData.size() ) break;
                            Point2D dl = (Point2D) debugData.elementAt(i++);
                            if( dl == null ) continue;
                            movePenTo( dl );
                            drawLineTo( cmp );
                        }
                        setLineStyle(save_line_style);
                    }
                    break;
                }
            }
            pi.next();
        }
    }

    /**
     * Sets specified fillstyle as current fillstyle0.
     * <P>
     * If the specified fillstyle is not in the shapestyle array
     * then it's added, if it's already there it's reused.
     * <p>
     * Note: colors used in the specified fillstyle have to be AlphaColors
     *
     * @param fillStyle specified fillstyle
     * @return index of specified fillstyle in the shapestyle array
     */
    public int setFillStyle0( FillStyle fillStyle ) {
        int fs = getShapeStyle().getFillStyleIndex( fillStyle );
        if( fs == -1 ) fs = addFillStyle( fillStyle );
        setFillStyle0( fs );
        return fs;
    }

    /**
     * Sets specified fillstyle as current fillstyle1.
     * <P>
     * If the specified fillstyle is not in the shapestyle array
     * then it's added, if it's already there it's reused.
     * <p>
     * Note: colors used in the specified fillstyle have to be AlphaColors
     *
     * @param fillStyle specified fillstyle
     * @return index of specified fillstyle in the shapestyle array
     */
    public int setFillStyle1( FillStyle fillStyle ) {
        int fs = getShapeStyle().getFillStyleIndex( fillStyle );
        if( fs == -1 ) fs = addFillStyle( fillStyle );
        setFillStyle1( fs );
        return fs;
    }

    /**
     * Sets specified linestyle as current linestyle.
     * <P>
     * If the specified linestyle is not in the shapestyle array
     * then it's added, if it's already there it's reused.
     * <p>
     * Note: color used in the specified linestyle has to be AlphaColor
     *
     * @param lineStyle specified linestyle
     * @return index of specified linestyle in the shapestyle array
     */
    public int setLineStyle( LineStyle lineStyle ) {
        int ls = getShapeStyle().getLineStyleIndex( lineStyle );
        if( ls == -1 ) ls = addLineStyle( lineStyle );
        setLineStyle( ls );
        return ls;
    }

    /**
     * Sets current fillstyle0 by its index in shapestyle array.
     *
     * @param fillStyle index of fillstyle in shapestyle array to be set as current fillstyle0
     */
    public void setFillStyle0( int fillStyle ) {
        StyleChangeRecord sc = getStyleChange();
        sc.addFlags( StyleChangeRecord.FILLSTYLE0 );
        sc.setFillStyle0( fillStyle );
    }

    /**
     * Sets current fillstyle1 by its index in shapestyle array.
     *
     * @param fillStyle index of fillstyle in shapestyle array to be set as current fillstyle1
     */
    public void setFillStyle1( int fillStyle ) {
        StyleChangeRecord sc = getStyleChange();
        sc.addFlags( StyleChangeRecord.FILLSTYLE1 );
        sc.setFillStyle1( fillStyle );
    }

    /**
     * Sets current linestyle by its index in shapestyle array.
     *
     * @param lineStyle index of linestyle in shapestyle array to be set as current linestyle
     */
    public void setLineStyle( int lineStyle ) {
        StyleChangeRecord sc = getStyleChange();
        sc.addFlags( StyleChangeRecord.LINESTYLE );
        sc.setLineStyle( lineStyle );
    }

    /**
     * Returns index of current line style
     *
     * @return index of currently used line style
     */
    public int getLineStyleIndex() {
        StyleChangeRecord sc = getStyleChange();
        return sc.getLineStyle();
    }

    /**
     * Returns current line style
     *
     * @return currently used line style
     */
    public LineStyle getLineStyle() {
        int idx = getLineStyleIndex();
        return getShapeStyle().getLineStyle(idx);
    }

    /**
     * Returns index of current fill style 0
     *
     * @return index of currently used fill style 0
     */
    public int getFillStyle0Index() {
        StyleChangeRecord sc = getStyleChange();
        return sc.getFillStyle0();
    }

    /**
     * Returns current fill style 0
     *
     * @return currently used fill style 0
     */
    public FillStyle getFillStyle0() {
        int idx = getFillStyle0Index();
        return getShapeStyle().getFillStyle(idx);
    }

    /**
     * Returns index of current fill style 1
     *
     * @return index of currently used fill style 1
     */
    public int getFillStyle1Index() {
        StyleChangeRecord sc = getStyleChange();
        return sc.getFillStyle1();
    }

    /**
     * Returns current fill style 1
     *
     * @return currently used fill style 1
     */
    public FillStyle getFillStyle1() {
        int idx = getFillStyle1Index();
        return getShapeStyle().getFillStyle(idx);
    }

    /**
     * Creates new style block
     * <P>
     * Each style block contains styles and records which use
     * these styles. Records cannot use styles from different
     * style blocks. It means that after this call one cannot
     * use styles (and style indexes) from previous style blocks.
     */
    public void newStyleBlock() {
        StyleBlock sb = new StyleBlock();
        sb.prev = style_block;
        style_block = sb;
    }

   /**
     * Creates new Shape defined by tag DEFINESHAPE
     *
     * @return new Shape
     */
    public static Shape newShape1() {
        Shape shape = new Shape(Tag.DEFINESHAPE);
        shape.newStyleBlock();
        return shape;
    }

    /**
     * Creates new Shape defined by tag DEFINESHAPE2
     *
     * @return new Shape
     */
    public static Shape newShape2() {
        Shape shape = new Shape(Tag.DEFINESHAPE2);
        shape.newStyleBlock();
        return shape;
    }

    /**
     * Creates new Shape defined by tag DEFINESHAPE3
     *
     * @return new Shape
     */
    public static Shape newShape3() {
        Shape shape = new Shape(Tag.DEFINESHAPE3);
        shape.newStyleBlock();
        return shape;
    }

    /**
     * Creates empty Shape (DEFINESHAPE tag)
     *
     * @return empty shape
     */
    public static Shape newEmptyShape1() {
        Shape emptyShape = newShape1();
        emptyShape.setLineStyle( new LineStyle(1, new Color(0,0,0) ) );
        emptyShape.movePenTo(0,0);
        emptyShape.setBounds( GeomHelper.newRectangle(0,0,0,0) );
        return emptyShape;
    }

    private StyleChangeRecord getStyleChange() {
        IVVector shapeRecords = getShapeRecords();
        if( shapeRecords.size() > 0 ) {
            FlashItem item = (FlashItem) shapeRecords.elementAt( shapeRecords.size()-1 );
            if( item instanceof StyleChangeRecord ) return (StyleChangeRecord) item;
        }
        StyleChangeRecord sc = new StyleChangeRecord();
        shapeRecords.addElement(sc);
        return sc;
    }

    public int getTag() {
        return tagcode;
    }

    public void collectDeps( DepsCollector dc ) {
        StyleBlock sb = style_block;
        while( sb != null ) {
            sb.shapeStyles.collectDeps(dc);
            sb = sb.prev;
        }
    }

    /**
     * Parses shape styles
     *
     * @param p         parser
     * @param withAlpha true if parse RGBA
     * @return shape styles
     */
    private static ShapeStyle parseShapeStyles( Parser p, boolean withAlpha ) {

        // Get the number of fills.
        int nFills = p.getUByte();
        if( nFills == 255 ) {
            nFills = p.getUWord();
        }
        IVVector fillStyles = new IVVector( nFills );

        // Get each of the fill style.
        for( int i=0; i<nFills; i++ ) {
            fillStyles.addElement( FillStyle.parse(p, withAlpha) );
        }

        int nLines = p.getUByte();
        if( nLines == 255 ) {
            nLines = p.getUWord();
        }
        IVVector lineStyles = new IVVector( nLines );

        // Get each of the line styles.
        for( int i=0; i<nLines; i++ ) {
            lineStyles.addElement( LineStyle.parse(p, withAlpha) );
        }

        return new ShapeStyle(fillStyles, lineStyles);
    }

    /**
     * Parses Shape
     *
     * @param p      Parser
     * @return parsed shape
     */
    public static Shape parse( Parser p ) {

        int tagCode = p.getTagCode();
        Shape shape = new Shape( tagCode );
        shape.setID( p.getUWord() );
        shape.bounds = p.getRect();

        boolean withAlpha = tagCode == Tag.DEFINESHAPE3;

        // parse first styles
        ShapeStyle shape_styles = parseShapeStyles(p, withAlpha);

        IVVector shape_records = new IVVector();

        // parse shape records
        int nBits = p.getUByte();
        int nFillBits = (nBits&0xf0)>>4;
        int nLineBits = nBits&0x0f;
        p.initBits();
        for(;;) {
            if( p.getBool() ) { // edge record
                if( p.getBool() ) { // stright edge
                    int nb = p.getBits(4)+2;
                    if( p.getBool() ) { // general line
                        int deltaX = p.getSBits(nb);
                        int deltaY = p.getSBits(nb);
                        shape_records.addElement( StrightEdgeRecord.newLine(deltaX, deltaY) );
                    } else if( p.getBool() ) {  // vertical line
                        int deltaY = p.getSBits(nb);
                        shape_records.addElement( StrightEdgeRecord.newVLine(deltaY) );
                    } else {    // horizontal line
                        int deltaX = p.getSBits(nb);
                        shape_records.addElement( StrightEdgeRecord.newHLine(deltaX) );
                    }
                } else { // curved edge
                    int nb = p.getBits(4)+2;
                    int cx = p.getSBits(nb);
                    int cy = p.getSBits(nb);
                    int ax = p.getSBits(nb);
                    int ay = p.getSBits(nb);
                    shape_records.addElement( new CurvedEdgeRecord(cx, cy, ax, ay) );
                }
            } else { // style-change record (non-edge)
                int flags = p.getBits(5);
                if( flags == 0 ) break; // end record
                StyleChangeRecord scr = new StyleChangeRecord();
                scr.setFlags( flags );

                if( (flags & StyleChangeRecord.MOVETO) != 0 ) {
                    int nMoveBits = p.getBits(5);
                    scr.setDeltaX( p.getSBits(nMoveBits) );
                    scr.setDeltaY( p.getSBits(nMoveBits) );
                }

                if( (flags & StyleChangeRecord.FILLSTYLE0) != 0 ) {
                    scr.setFillStyle0( p.getBits(nFillBits) );
                }

                if( (flags & StyleChangeRecord.FILLSTYLE1) != 0 ) {
                    scr.setFillStyle1( p.getBits(nFillBits) );
                }

                if( (flags & StyleChangeRecord.LINESTYLE) != 0 ) {
                    scr.setLineStyle( p.getBits(nLineBits) );
                }

                if( (flags & StyleChangeRecord.NEW_STYLES) != 0 ) {

                    // new styles are to be defined
                    // save all already parsed records and styles in style block
                    // and reset data to parse next style blosk

                    StyleBlock new_style_block = new StyleBlock(shape_styles, shape_records);
                    new_style_block.prev = shape.style_block;
                    shape.style_block = new_style_block;

                    // parse new styles
                    shape_styles = parseShapeStyles(p, withAlpha);
                    // create new records vector
                    shape_records = new IVVector();
                    // add this style change as first record to new block
                    shape_records.addElement(scr);

                    // parse new fill and line number of bits
                    nBits = p.getUByte();
                    nFillBits = (nBits&0xf0)>>4;
                    nLineBits = nBits&0x0f;
                    p.initBits();

                } else {
                    shape_records.addElement(scr);
                }

                if( (flags&0x80) != 0 ) {
                    break;
                }
            }
        }

        // save parsed records in style block
        StyleBlock new_style_block = new StyleBlock(shape_styles, shape_records);
        new_style_block.prev = shape.style_block;
        shape.style_block = new_style_block;

        return shape;
    }

    /**
     * This class represents style block: set of styles and set of corresponding
     * records which use these styles. It also holds reference to previous
     * style block. Shape may contain several different style blocks.
     * This class is not supposed to be used externally and reflects inner
     * Shape structure.
     */
    private static class StyleBlock {

        StyleBlock prev;
        ShapeStyle shapeStyles;    // collection of fill and line styles
        IVVector shapeRecords;     // collection of shape records

        StyleBlock() {
            this.shapeStyles = new ShapeStyle();
            this.shapeRecords = new IVVector();
        }

        StyleBlock( ShapeStyle styles, IVVector records ) {
            this.shapeStyles = styles;
            this.shapeRecords = records;
        }

        private void write( FlashOutput fob, int idx ) {
            int nFillBits = shapeStyles.calcNFillBits();
            int nLineBits = shapeStyles.calcNLineBits();
            fob.writeByte( (nFillBits<<4) | nLineBits );
            fob.initBits();
            for( int i=idx; i<shapeRecords.size(); i++ ) {
                FlashItem item = (FlashItem) shapeRecords.elementAt(i);
                if( item instanceof StyleChangeRecord ) {
                    StyleChangeRecord scr = (StyleChangeRecord) item;
                    scr.write(fob, nFillBits, nLineBits);
                } else {
                    item.write(fob);
                }
            }
            fob.writeBits(0, 6);
            fob.flushBits();
        }

        void write( FlashOutput fob ) {
            if( prev != null ) {
                prev.write(fob);
                if( shapeRecords.size() > 0 ) {
                    int idx;
                    StyleChangeRecord scr;
                    Object o = shapeRecords.elementAt(0);
                    if( o instanceof StyleChangeRecord ) {
                        idx = 1;
                        scr = (StyleChangeRecord) o;
                    } else {
                        idx = 0;
                        scr = new StyleChangeRecord();
                    }
                    scr.addFlags(StyleChangeRecord.NEW_STYLES);
                    scr.write(fob);
                    shapeStyles.write(fob);
                    write(fob, idx);
                }
            } else {
                shapeStyles.write(fob);
                write(fob, 0);
            }
        }

        public void printContent( PrintStream out, String indent ) {
            shapeStyles.printContent(out, indent+"    " );
            for( int i=0; i<shapeRecords.size(); i++ ) {
                FlashItem item = (FlashItem) shapeRecords.elementAt(i);
                item.printContent(out, indent+"   ");
            }
        }

        public StyleBlock getCopy( ScriptCopier copier ) {
            StyleBlock my_prev = null;
            if( prev != null ) {
                my_prev = prev.getCopy(copier);
            }
            StyleBlock my_block = new StyleBlock(
                (ShapeStyle) shapeStyles.getCopy(copier),
                (IVVector) shapeRecords.getCopy(copier)
            );
            my_block.prev = my_prev;
            return my_block;
        }
    }

    public void write( FlashOutput main ) {
        FlashOutput fob = new FlashOutput(main,100);

        // set userdata to this shape, so that styles know which color to write
        fob.setUserData(this);
        fob.write( bounds );
        style_block.write(fob);

        main.writeTag( getTag(), 2+fob.getSize() );
        main.writeDefID( this );
        main.writeFOB( fob );
    }

    public void printContent( PrintStream out, String indent ) {
        out.println( indent+"Shape("+Tag.tagNames[getTag()]+"): id="+getID()+", name='"+getName()+"'" );
        out.println( indent+"   "+bounds );
        style_block.printContent(out, indent);
    }

    public boolean isConstant() {
        return true;
    }

    /**
     * Returns Shape bounds
     *
     * @return shape bounds
     */
    public Rectangle2D getBounds() {
        return bounds;
    }

    /**
     * Sets bounding box for this shape.
     *
     * @param bounds new bounding box
     */
    public void setBounds( Rectangle2D bounds ) {
        this.bounds = bounds;
    }

    /**
     * Sets bounding box for this shape.
     *
     */
    public void setBounds( int x, int y, int width, int height ) {
        setBounds( GeomHelper.newRectangle(x,y,width,height) );
    }

    protected FlashItem copyInto( FlashItem item, ScriptCopier copier ) {
        super.copyInto( item, copier );
        ((Shape)item).bounds = (Rectangle2D) bounds.clone();
        ((Shape)item).style_block = (StyleBlock) style_block.getCopy(copier);
        ((Shape)item).lastX = lastX;
        ((Shape)item).lastY = lastY;
        ((Shape)item).tagcode = tagcode;
        return item;
    }

    public FlashItem getCopy( ScriptCopier copier ) {
        return copyInto( new Shape(), copier );
    }

    private Shape( int tagcode ) {
        this.tagcode = tagcode;
    }

}
