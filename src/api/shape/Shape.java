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

package com.iv.flash.api.shape;

import com.iv.flash.parser.*;
import com.iv.flash.util.*;
import com.iv.flash.api.*;
import java.io.PrintStream;

public final class Shape extends FlashDef {

    private ShapeStyle shapeStyle = new ShapeStyle();
    private IVVector shapeRecords = new IVVector();
    private Rect bounds;

    // temp
    private int lastX = Integer.MAX_VALUE;
    private int lastY = Integer.MAX_VALUE;

    public Shape()	{}

    public int addFillStyle( FillStyle fillStyle ) {
        return shapeStyle.addFillStyle( fillStyle );
    }

    public int addLineStyle( LineStyle lineStyle ) {
        return shapeStyle.addLineStyle( lineStyle );
    }

    public void curveTo( int cx, int cy, int ax, int ay ) {
        shapeRecords.addElement( new CurvedEdgeRecord(cx-lastX,cy-lastY,ax-cx,ay-cy) );
        lastX = ax;
        lastY = ay;
    }

    public void lineTo( int x, int y ) {
        int dx = x-lastX;
        int dy = y-lastY;
        if( dx == 0 ) {
            shapeRecords.addElement( StrightEdgeRecord.newVLine(dy) );
        } else if( dy == 0 ) {
            shapeRecords.addElement( StrightEdgeRecord.newHLine(dx) );
        } else {
            shapeRecords.addElement( StrightEdgeRecord.newLine(dx,dy) );
        }
        lastX = x;
        lastY = y;
    }

    public void line( int x1, int y1, int x2, int y2 ) {
        if( lastX != x1 || lastY != y1 ) moveTo( x1, y1 );
        lineTo( x2, y2 );
    }

    public void rectangle( int x1, int y1, int x2, int y2 ) {
        line( x1, y1, x2, y1 );
        line( x2, y1, x2, y2 );
        line( x2, y2, x1, y2 );
        line( x1, y2, x1, y1 );
    }

    public void rectangle( Rect r ) {
        rectangle( r.getXMin(), r.getYMin(), r.getXMax(), r.getYMax() );
    }

    public void moveTo( int x, int y ) {
        StyleChangeRecord sc = getStyleChange();
        sc.addFlags( StyleChangeRecord.MOVETO );
        sc.setDeltaX(x);
        sc.setDeltaY(y);
        lastX = x;
        lastY = y;
    }

    public int setFillStyle0( FillStyle fillStyle ) {
        int fs = shapeStyle.getFillStyleIndex( fillStyle );
        if( fs == -1 ) fs = addFillStyle( fillStyle );
        setFillStyle0( fs );
        return fs;
    }

    public int setFillStyle1( FillStyle fillStyle ) {
        int fs = shapeStyle.getFillStyleIndex( fillStyle );
        if( fs == -1 ) fs = addFillStyle( fillStyle );
        setFillStyle1( fs );
        return fs;
    }

    public int setLineStyle( LineStyle lineStyle ) {
        int ls = shapeStyle.getLineStyleIndex( lineStyle );
        if( ls == -1 ) ls = addLineStyle( lineStyle );
        setLineStyle( ls );
        return ls;
    }

    public void setFillStyle0( int fillStyle ) {
        StyleChangeRecord sc = getStyleChange();
        sc.addFlags( StyleChangeRecord.FILLSTYLE0 );
        sc.setFillStyle0( fillStyle );
    }

    public void setFillStyle1( int fillStyle ) {
        StyleChangeRecord sc = getStyleChange();
        sc.addFlags( StyleChangeRecord.FILLSTYLE1 );
        sc.setFillStyle1( fillStyle );
    }

    public void setLineStyle( int lineStyle ) {
        StyleChangeRecord sc = getStyleChange();
        sc.addFlags( StyleChangeRecord.LINESTYLE );
        sc.setLineStyle( lineStyle );
    }

    private StyleChangeRecord getStyleChange() {
        if( shapeRecords.size() > 0 ) {
            FlashItem item = (FlashItem) shapeRecords.elementAt( shapeRecords.size()-1 );
            if( item instanceof StyleChangeRecord ) return (StyleChangeRecord) item;
        }
        StyleChangeRecord sc = new StyleChangeRecord();
        shapeRecords.addElement(sc);
        return sc;
    }

    public int getTag() {
        return Tag.DEFINESHAPE3;
    }

    public void collectDeps( DepsCollector dc ) {
        shapeStyle.collectDeps(dc);
    }

    public void write( FlashOutput main ) {
        FlashOutput fob = new FlashOutput(main,100);
        bounds.write(fob);
        shapeStyle.write(fob);
        int nFillBits = shapeStyle.calcNFillBits();
        int nLineBits = shapeStyle.calcNLineBits();
        fob.writeByte( (nFillBits<<4) | nLineBits );
        fob.initBits();
        for( int i=0; i<shapeRecords.size(); i++ ) {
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

        main.writeTag( getTag(), 2+fob.getSize() );
        main.writeDefID( this );
        main.writeFOB( fob );
    }

    public void printContent( PrintStream out, String indent ) {
        out.println( indent+"Shape("+Tag.tagNames[getTag()]+"): id="+getID()+", name='"+getName()+"'" );
        bounds.printContent( out, indent+"   " );
        shapeStyle.printContent(out, indent+"    " );
        for( int i=0; i<shapeRecords.size(); i++ ) {
            FlashItem item = (FlashItem) shapeRecords.elementAt(i);
            item.printContent(out, indent+"   ");
        }
    }

    public boolean isConstant() {
        return true;
    }

    public Rect getBounds() {
        return bounds;
    }

    public void setBounds( Rect bounds ) {
        this.bounds = bounds;
    }

    protected FlashItem copyInto( FlashItem item, ScriptCopier copier ) {
        super.copyInto( item, copier );
        ((Shape)item).bounds = (Rect) bounds.getCopy(copier);
        ((Shape)item).shapeStyle = (ShapeStyle) shapeStyle.getCopy(copier);
        ((Shape)item).shapeRecords = shapeRecords.getCopy(copier);
        return item;
    }

    public FlashItem getCopy( ScriptCopier copier ) {
        return copyInto( new Shape(), copier );
    }
    
    private static Shape emptyShape;
    
    public synchronized static Shape getEmptyShape() {
        if( emptyShape != null ) return emptyShape;
        emptyShape = new Shape();
        emptyShape.setLineStyle( new LineStyle(1, new AlphaColor(0,0,0,0) ) );
        emptyShape.moveTo(0,0);
        emptyShape.lineTo(0,0);
        emptyShape.setBounds( new Rect(0,0,0,0) );
        return emptyShape;
    }
}
