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

package com.iv.flash.parser;

import java.io.*;
import java.util.*;

import com.iv.flash.api.*;
import com.iv.flash.util.*;

public final class Parser extends Util {

    // File buffer & size
    private byte[] fileBuf;
    private int filePos;

    private int tagStartPos;
    private int tagDataPos;
    private int tagLength;
    private int tagEndPos;
    private int tagCode;

    private int bitPos;
    private int bitBuf;

    // file
    private FlashFile file;

    public Parser() {
        filePos = 0;
        initBits();
    }

    public int getByte() {
        return fileBuf[filePos++];
    }

    public int getUByte() {
        return fileBuf[filePos++] & 0xff; //getUByte(fileBuf[filePos++]); perfomance improvement
    }

    public int getWord() {
        int r = getWord(fileBuf[filePos], fileBuf[filePos+1]);
        filePos += 2;
        return r;
    }

    public int getUWord() {
        int r = getUWord(fileBuf[filePos], fileBuf[filePos+1]);
        filePos += 2;
        return r;
    }

    public int getDWord() {
        int r = getDWord(fileBuf[filePos], fileBuf[filePos+1], fileBuf[filePos+2], fileBuf[filePos+3]);
        filePos += 4;
        return r;
    }

    public int getUDWord() {
        int r = getUDWord(fileBuf[filePos], fileBuf[filePos+1], fileBuf[filePos+2], fileBuf[filePos+3]);
        filePos += 4;
        return r;
    }

    public boolean getBool() {
        return (getBits(1) == 1);
    }

    public void initBits() {
        bitPos = 0;
        bitBuf = 0;
    }

    public int getPos() {
        return filePos;
    }

    public void setPos( int pos ) {
        filePos = pos;
    }

    public byte[] getBuf() {
        return fileBuf;
    }

    public void skip( int inc ) {
        filePos += inc;
    }

    public void skipBits( int n ) {
        for (;;) {
            int s = n - bitPos;
            if( s > 0 ) {
                n -= bitPos;
                // get the next buffer
                bitBuf = getUByte();
                bitPos = 8;
            } else {
                // Consume a portion of the buffer
                s = -s;
                bitPos = s;
                bitBuf &= (1<<s)-1;   // mask off the consumed bits
                break;
            }
        }
    }

    // !according to profiler this is probably the most time consuming operation !
    // below there is a new version, but I did not test it thoroughly, it's about 30% percent faster
    public int getBits( int n ) {
        // get n bits from the stream.
        int v = 0;

        for (;;) {
            int s = n - bitPos;
            if( s > 0 ) {
                // Consume the entire buffer
                v |= bitBuf << s;
                n -= bitPos;

                // get the next buffer
                bitBuf = getUByte();
                bitPos = 8;
            } else {
                // Consume a portion of the buffer
                s = -s;
                v |= bitBuf >> s;
                bitPos = s;
                bitBuf &= (1<<s)-1;   // mask off the consumed bits
                return v;
            }
        }
    }

    // new version of getBits, but I did not test it much, it's about 30% percent faster
    public int new_getBits( int n ) {
        // get n bits from the stream.
        
        int s = n-bitPos;
        if( s > 0 ) {
            // Consume the entire buffer
            int v = bitBuf << s;
            n -= bitPos;

            // get the next buffer
            if( n <= 8 ) {
                bitBuf = getUByte();
                bitPos = 8;
            } else if( n <= 16 ) {
                bitBuf = (getUByte()<<8) | getUByte();
                bitPos = 16;
            } else if( n <= 24 ) {
                bitBuf = (getUByte()<<16) | (getUByte()<<8) | getUByte();
                bitPos = 24;
            } else {
                bitBuf = (getUByte()<<24) | (getUByte()<<16) | (getUByte()<<8) | getUByte();
                bitPos = 32;
            }
            bitPos -= n;
            v |= bitBuf >> bitPos;
            bitBuf &= (1<<bitPos)-1;
            return v;
        }
        
        // Consume a portion of the buffer
        s = -s;
        int v = bitBuf >> s;
        bitPos = s;
        bitBuf &= (1<<s)-1;   // mask off the consumed bits
        return v;
    }

    public int getSBits( int n ) {
        // get n bits from the string with sign extension.
        // get the number as an unsigned value.
        int v = getBits(n);

        // Is the number negative?
        if( (v & (1<<(n-1))) != 0 ) {
            // Yes. Extend the sign.
            v |= -1 << n;
        }

        return v;
    }

    public int getTag() {
        tagStartPos = filePos;
        int code = getUWord();
        int length = code & 0x3f;
        code = code >> 6;

        if( length == 0x3f ) {
            length = getUDWord();
        }

        tagDataPos = filePos;
        tagLength  = length;
        tagCode    = code;
        tagEndPos  = tagDataPos+length;
        return code;
    }

    public String getString() {
        int sp = filePos;
        while( fileBuf[filePos++] != 0 );
        return new String( fileBuf, sp, filePos-sp-1 );
    }

    public String getString( int length ) {
        int sp = filePos;
        filePos += length;
        return new String(fileBuf, sp, length);
    }

    public byte[] getBytes( int length ) {
        byte[] ba = new byte[length];
        System.arraycopy(fileBuf, filePos, ba, 0, length);
        filePos += length;
        return ba;
    }

    public void addDef( FlashDef def ) {
        file.addDef(def);
    }

    public FlashDef getDef( int id ) {
        return file.getDef(id);
    }

    public void addDefToLibrary( String name, FlashDef def ) {
        file.addDefToLibrary( name, def );
    }

    public FlashDef getDefFromLibrary( String name ) {
        return file.getDefFromLibrary( name );
    }

    public int getTagStartPos() {
        return tagStartPos;
    }
    public int getTagDataPos() {
        return tagDataPos;
    }
    public int getTagLength() {
        return tagLength;
    }
    public int getTagEndPos() {
        return tagEndPos;
    }
    public int getTagCode() {
        return tagCode;
    }

    public FlashObject newUnknownTag() {
        return new UnparsedTag( tagCode, fileBuf, tagStartPos, tagEndPos );
    }

    public void skipLastTag() {
        filePos = tagEndPos;
    }

    public FlashFile getFile() {
        return file;
    }

    /**
     * Parse input stream 
     */
    public void parseStream( InputStream is, FlashFile file ) throws IVException, IOException {

        this.file = file;

        byte[] fileHdr = new byte[8];

        if( is.read(fileHdr, 0, 8) != 8 ) {
            throw new IVException( "cantReadHeader", file.getFullName() );
        }

        if( fileHdr[0] != 'F' || fileHdr[1] != 'W' || fileHdr[2] != 'S' ) {
            throw new IVException( "illegalHeader", file.getFullName() );
        }

        file.setVersion( (int) fileHdr[3] );

        // get the file size.
        int fileSize = getUDWord(fileHdr[4], fileHdr[5], fileHdr[6], fileHdr[7]);

        if( fileSize < 21 ) {
            throw new IVException( "fileTooShort", file.getFullName() );
        }

        try {
            fileBuf = new byte[fileSize];
        } catch( OutOfMemoryError e ) {
            throw new IVException( "fileTooBig", file.getFullName() );
        }

        // Copy the data already read from the file.
        System.arraycopy(fileHdr, 0, fileBuf, 0, 8);

        // Read the file into the buffer.
        int cur = 8;
        int avl = 0;
        while( (avl = is.available()) != 0 ) {
            cur += is.read(fileBuf, cur, avl);
        }
        is.close();

        filePos = 8;

        // get frame size
        file.setFrameSize( Rect.parse(this) );
        file.setFrameRate( getUWord() );

        // parse main script
        file.setMainScript( Script.parse( this, true ) );
    }

}
