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
 * Shape without styles
 *
 * @author Dmitry Skavish
 * @see Shape
 */
public class BareShape extends ShapeRecords {

    public BareShape() {
    }

    public BareShape( IVVector records ) {
        super( records );
    }

    /**
     * Parses Shape
     *
     * @param p      Parser
     * @return parsed shape
     */
    public static BareShape parse( Parser p ) {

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

                // BareShape is not supposed to have styles, so we ignore NEW_STYLES flag!
                shape_records.addElement(scr);

                if( (flags&0x80) != 0 ) {
                    break;
                }
            }
        }

        BareShape shape = new BareShape( shape_records );
        return shape;
    }

    public void write( FlashOutput fob ) {
        fob.writeByte(0);   // fill and line bits
        super.write(fob);
    }

    public void printContent( PrintStream out, String indent ) {
        out.println( indent+"Shape w/o Styles:" );
        getShapeRecords().printContent(out, indent+"    ");
    }

    protected FlashItem copyInto( FlashItem item, ScriptCopier copier ) {
        super.copyInto( item, copier );
        return item;
    }

    public FlashItem getCopy( ScriptCopier copier ) {
        return copyInto( new BareShape(), copier );
    }

}

