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

package com.iv.flash.api.text;

import com.iv.flash.parser.Parser;
import com.iv.flash.util.*;
import com.iv.flash.cache.*;
import com.iv.flash.api.*;
import java.io.*;

public final class Font {

    public static final int HAS_LAYOUT    = 0x0080;
    public static final int SHIFT_JIS     = 0x0040;
    public static final int UNICODE       = 0x0020;
    public static final int ANSI          = 0x0010;
    public static final int WIDE_OFFSETS  = 0x0008;
    public static final int WIDE_CODES    = 0x0004;
    public static final int ITALIC        = 0x0002;
    public static final int BOLD          = 0x0001;

    public int flags;
    public String fontName;
    public byte[] fileBuffer;
    public int[] glyphOffsets;
    public int[] codeTable;
    public int blankPos = 0;
    public int[] advanceTable;
    public byte[] boundsBuffer;
    public int boundsOffset;
    public int boundsLength;
    public int ascent;
    public int descent;
    public int leading;
    // kerning tables
    public int[] kernLeftCodes;
    public int[] kernRightCodes;
    public int[] kernAdjustment;

    public Font() {
        init( null );
    }

    public static Font createDummyFont( String fontName ) {
        Font f = new Font();
        f.init( fontName );
        return f;
    }

    private void init( String fontName ) {
        flags = HAS_LAYOUT | ANSI;
        fontName = fontName;
        codeTable = new int[] { ' ' };
        advanceTable = new int[] { 0 };
        kernRightCodes = kernAdjustment = kernLeftCodes = new int[] { 0 };
        fileBuffer = new byte[0];
        glyphOffsets = new int[] { 0, 0 };
    }

    public int getNGlyph() {
        return glyphOffsets.length;
    }

    /**
     * Return index of given char in codeTable
     */
    public int getIndex( int ch ) {
        try {
            int idx = ch-' '+blankPos;
            if( codeTable[idx] == ch ) return idx;
        } catch( ArrayIndexOutOfBoundsException e ) {}

        for( int i=0; i<codeTable.length; i++ ) {
            if( ch == codeTable[i] ) return i;
        }
        return -1;
    }

    public String getFontName() {
        return fontName;
    }

    public int getAdvanceValue( int idx ) {
        try {
            return advanceTable[idx];
        } catch( Exception e ) {
            return 0;
        }
    }

    // MAY BE IMPROVED BY USING BINARY SEARCH !!!!!!!!!!!!
    public int getKerning( int ch_left, int ch_right ) {
        for( int i=0; i<kernLeftCodes.length; i++ ) {
            if( ch_left == kernLeftCodes[i] &&
                    ch_right == kernRightCodes[i] ) {
                return kernAdjustment[i];
            }
        }
        return 0;
    }

    public void printContent( PrintStream out, String indent, int id ) {
        out.println( indent+"Font: id="+id+", fontName="+fontName+", flags="+Util.w2h(flags)+", nGlyph="+(glyphOffsets.length-1) );
        out.print( indent+"  CodeTable:" );
        for( int i=0; i<codeTable.length; i++ ) {
            if( (i%10) == 0 ) {
                out.println(); out.print( indent+"    " );
            }
            out.print( Util.b2h(i)+"["+Util.toPrint( (char)codeTable[i] )+"] " );
        }
        out.println();
        if( (flags&HAS_LAYOUT) != 0 ) {
            out.println( indent+"  hasLayout: ascent="+ascent+", descent="+descent+", leading="+leading );
            out.print( indent+"  AdvanceTable:" );
            for( int i=0; i<advanceTable.length; i++ ) {
                if( (i%10) == 0 ) {
                    out.println(); out.print( indent+"    " );
                }
                out.print( Util.b2h(i)+"["+advanceTable[i]+"] " );
            }
            out.println();
            out.println( indent+"  KerningTable:" );
            for( int i=0; i<kernLeftCodes.length; i++ ) {
                int lc = kernLeftCodes[i];
                int rc = kernRightCodes[i];
                int ad = kernAdjustment[i];
                out.println( indent+"    "+"["+Util.toPrint((char)lc)+"] --> ["+Util.toPrint((char)rc)+"] = "+ad );
            }
        }
    }

    public int getFontSize() {
        int size = fileBuffer.length;
        if( codeTable != null ) size += codeTable.length*4;
        if( advanceTable != null ) size += advanceTable.length*4;
        if( kernLeftCodes != null ) size += kernLeftCodes.length*4;
        if( kernRightCodes != null ) size += kernRightCodes.length*4;
        if( kernAdjustment != null ) size += kernAdjustment.length*4;
        return size;
    }

    public void copyTo( Font font ) {
        font.flags = flags;
        font.fontName = fontName;
        font.fileBuffer = fileBuffer;
        font.glyphOffsets = glyphOffsets;
        font.codeTable = codeTable;
        font.blankPos = blankPos;
        font.advanceTable = advanceTable;
        font.boundsBuffer = boundsBuffer;
        font.boundsOffset = boundsOffset;
        font.boundsLength = boundsLength;
        font.ascent = ascent;
        font.descent = descent;
        font.leading = leading;
        font.kernLeftCodes = kernLeftCodes;
        font.kernRightCodes = kernRightCodes;
        font.kernAdjustment = kernAdjustment;
        /*
        font.glyphOffsets = new int[glyphOffsets.length];
        System.arraycopy(glyphOffsets, 0, font.glyphOffsets, 0, glyphOffsets.length);
        font.codeTable = new int[codeTable.length];
        System.arraycopy(codeTable, 0, font.codeTable, 0, codeTable.length);
        font.advanceTable = new int[advanceTable.length];
        System.arraycopy(advanceTable, 0, font.advanceTable, 0, advanceTable.length);
        font.kernLeftCodes = new int[kernLeftCodes.length];
        System.arraycopy(kernLeftCodes, 0, font.kernLeftCodes, 0, kernLeftCodes.length);
        font.kernRightCodes = new int[kernRightCodes.length];
        System.arraycopy(kernRightCodes, 0, font.kernRightCodes, 0, kernRightCodes.length);
        font.kernAdjustment = new int[kernAdjustment.length];
        System.arraycopy(kernAdjustment, 0, font.kernAdjustment, 0, kernAdjustment.length);*/
    }

}
