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

package com.iv.flash.util;

import java.io.*;
import com.iv.flash.api.*;

public class FlashOutputBuffer {

    private int bitBuf;
    private int bitBufSize;
    private byte buf[];
    private int count;

    public FlashOutputBuffer( int size ) {
        this( new byte[size] );
    }

    public FlashOutputBuffer( byte[] buf ) {
        this.buf = buf;
        this.count = 0;
    }

    public FlashOutputBuffer( byte[] buf, int size ) {
        this.buf = buf;
        this.count = size;
    }

    public final void ensureCapacity( int cap ) {
        if( cap >= buf.length ) {
            int max = buf.length*2;
            if( cap > max ) max = cap+10;
            if( max < 5000 ) max = 5000;
            byte[] newBuf = new byte[max];
            System.arraycopy(buf, 0, newBuf, 0, buf.length);
            buf = newBuf;
        }
    }

    public FlashOutputBuffer getCopy() {
        byte[] myBuf = new byte[buf.length];
        System.arraycopy(buf, 0, myBuf, 0, buf.length);
        return new FlashOutputBuffer( myBuf, count );
    }

    public final int getPos() {
        return count;
    }

    public final int getSize() {
        return count;
    }

    public final void setPos( int pos ) {
        count = pos;
    }

    public final void skip( int inc ) {
        count += inc;
    }

    public final byte[] getBuf() {
        return buf;
    }

    public final void writeByteAt( int b, int pos ) {
        buf[pos] = (byte) b;
    }

    public final void writeWordAt( int b, int pos ) {
        buf[pos] = (byte) b;
        buf[pos+1] = (byte) (b>>8);
    }

    public final void writeDWordAt( int b, int pos ) {
        buf[pos] = (byte) b;
        buf[pos+1] = (byte) (b>>8);
        buf[pos+2] = (byte) (b>>16);
        buf[pos+3] = (byte) (b>>24);
    }

    /* write specified byte */
    public final void writeByte( int b ) {
        ensureCapacity( count );
        buf[count++] = (byte) b;
    }

    public final void writeBit( int b ) {
        writeBits( b, 1 );
    }

    public final void writeBool( boolean b ) {
        writeBits( b?1:0, 1 );
    }

    public final void writeFOB( FlashOutputBuffer fob ) {
        int len = fob.getPos();
        ensureCapacity( count+len );
        System.arraycopy(fob.getBuf(), 0, buf, count, len);
        count += len;
    }

    public final void writeArray( byte b[], int off, int len ) {
        ensureCapacity( count+len );
        System.arraycopy(b, off, buf, count, len);
        count += len;
    }

    public final void writeStringZ( String s ) {
        ensureCapacity( count+s.length()+1 );
        for( int i=0; i<s.length(); i++ ) {
            char ch = s.charAt(i);
            buf[count++] = (byte) ch;
        }
        buf[count++] = 0;
    }

    public final void writeStringL( String s ) {
        ensureCapacity( count+s.length()+1 );
        buf[count++] = (byte) s.length();
        for( int i=0; i<s.length(); i++ ) {
            char ch = s.charAt(i);
            buf[count++] = (byte) ch;
        }
    }

    public final void writeWord( int b ) {
        ensureCapacity( count+1 );
        buf[count++] = (byte) b;
        buf[count++] = (byte) (b>>8);
    }

    public final void writeDWord( int b ) {
        ensureCapacity( count+3 );
        buf[count++] = (byte) b;
        buf[count++] = (byte) (b>>8);
        buf[count++] = (byte) (b>>16);
        buf[count++] = (byte) (b>>24);
    }

    public final void writeTag( int tagCode, int tagSize ) {
        if( tagSize >= 0x3f ) {
            writeLongTag( tagCode, tagSize );
        } else {
            writeWord( (tagCode<<6) | tagSize );
        }
    }

    public final void writeLongTag( int tagCode, int tagSize ) {
        writeWord( (tagCode<<6) | 0x3f );
        writeDWord( tagSize );
    }

    public final void writeShortTagAt( int tagCode, int tagSize, int pos ) {
        writeWordAt( (tagCode<<6) | tagSize, pos );
    }

    public final void writeLongTagAt( int tagCode, int tagSize, int pos ) {
        writeWordAt( (tagCode<<6) | 0x3f, pos );
        writeDWordAt( tagSize, pos+2 );
    }

    public final void initBits() {
        bitBuf = 0;
        bitBufSize = 0;
    }

    public final void writeBits( int v, int len ) {
        ensureCapacity( count+4 );
        for(;;) {
            v = v & ((1<<len)-1);
            int l = 8-bitBufSize;
            int s = l-len;
            if( s >= 0 ) {
                bitBuf = (bitBuf<<len) | v;
                bitBufSize += len;
                return;
            } else {
                s = -s;
                int bb = (bitBuf<<l) | (v>>>s);
                buf[count++] = (byte)bb;
                len = s;
                bitBuf = 0;
                bitBufSize = 0;
            }
        }
    }

    public final void flushBits() {
        if( bitBufSize != 0 ) {
            int bb = bitBuf << (8-bitBufSize);
            writeByte( bb );
        }
        bitBuf = 0;
        bitBufSize = 0;
    }

    // reading

    private int curPos;
    public void setReadingPos( int pos ) {
        curPos = pos;
    }
    public int getReadingPos() {
        return curPos;
    }

    public final void copyArrayTo( FlashOutputBuffer fob, int length ) {
        fob.writeArray(buf, curPos, length);
        curPos += length;
    }

    public final void getSkip( int length ) {
        curPos += length;
    }

    public final String getString() {
        int sp = curPos;
        while( buf[curPos++] != 0 );
        return new String( buf, sp, curPos-sp-1 );
    }

    public final int getByte() {
        return buf[curPos++];
    }

    public final int getUByte() {
        return buf[curPos++] & 0xff;
    }

    public final int getWord() {
        int r = Util.getWord(buf[curPos], buf[curPos+1]);
        curPos += 2;
        return r;
    }

    public final int getUWord() {
        int r = Util.getUWord(buf[curPos], buf[curPos+1]);
        curPos += 2;
        return r;
    }

    public int getUDWord() {
        int r = Util.getUDWord(buf[curPos], buf[curPos+1], buf[curPos+2], buf[curPos+3]);
        curPos += 4;
        return r;
    }

}
