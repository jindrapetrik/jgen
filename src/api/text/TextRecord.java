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

import com.iv.flash.parser.*;
import com.iv.flash.util.*;
import com.iv.flash.api.*;
import java.io.*;
import java.util.*;

/**
 * TextRecord
 */
public final class TextRecord extends FlashItem {

    private int size;
    private char[] text;
    private int[] indexes;
    private int[] advances;

    public TextRecord() {}

    public TextRecord( int maxSize ) {
        text = new char[ maxSize ];
        indexes = new int[ maxSize ];
        advances = new int[ maxSize ];
        size = 0;
    }

//    public void setText( char[] text ) { this.text = text; }
//    public void setIndexes( int[] indexes ) { this.indexes = indexes; }
//    public void setAdvances( int[] advances ) { this.advances = advances; }

    public char[] getText() { return text; }
    public int[] getIndexes() { return indexes; }
    public int[] getAdvances() { return advances; }

    public char getChar( int i ) { return text[i]; }
    public int getIndex( int i ) { return indexes[i]; }
    public int getAdvance( int i ) { return advances[i]; }

    public void setChar( int i, char ch ) { text[i] = ch; }
    public void setIndex( int i, int index ) { indexes[i] = index; }
    public void setAdvance( int i, int advance ) { advances[i] = advance; }

    public int getSize() { return size; }
    public void setSize( int size ) { this.size = size; }

    public int getWidth() {
        int width = 0;
        for( int i=0; i<size; i++ ) {
            width += advances[i];
        }
        return width;
    }

    public void add( int index, int advance ) {
        indexes[size] = index;
        advances[size] = advance;
        size++;
    }

    public void add( char ch, int index, int advance ) {
        text[size] = ch;
        add( index, advance );
    }

    public int getMaxIndex() {
        return Util.getMax(indexes, size);
    }

    public int getMaxAdvance() {
        return Util.getMax(advances, size);
    }

    public void write( FlashOutput fob ) {
        int[] nbits = (int[]) fob.getUserData();
        int nGlyphBits   = nbits[0];
        int nAdvanceBits = nbits[1];
        fob.writeByte(size);
        for( int k=0; k<size; k++ ) {
            fob.writeBits(indexes[k], nGlyphBits);
            fob.writeBits(advances[k], nAdvanceBits);
        }
        fob.flushBits();
    }

    public void printContent( PrintStream out, String indent ) {
        out.println( indent+"TextRecord: nGlyphs="+size );
        for( int k=0; k<size; k++ ) {
            out.println( indent+"    char["+k+"]='"+text[k]+"', advance["+k+"]="+advances[k] );
        }
    }

    protected FlashItem copyInto( FlashItem item, ScriptCopier copier ) {
        char[] txt = new char[text.length];
        System.arraycopy(text, 0, txt, 0, text.length);
        int[] ind = new int[indexes.length];
        System.arraycopy(indexes, 0, ind, 0, indexes.length);
        int[] adv = new int[advances.length];
        System.arraycopy(advances, 0, adv, 0, advances.length);
        ((TextRecord)item).size = size;
        ((TextRecord)item).text = txt;
        ((TextRecord)item).indexes = ind;
        ((TextRecord)item).advances = adv;
        return item;
    }

    public FlashItem getCopy( ScriptCopier copier ) {
        return copyInto( new TextRecord(), copier );
    }
}

