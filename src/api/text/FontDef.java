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

package com.iv.flash.api.text;

import com.iv.flash.parser.Parser;
import com.iv.flash.util.*;
import com.iv.flash.cache.*;
import com.iv.flash.log.*;
import com.iv.flash.api.*;
import java.io.*;

/**
 * Instance of Font in particular flash file
 */
public final class FontDef extends FlashDef {

    private boolean isWriteLayout = false;
    private Font font;
    private IVVector textBlocks = new IVVector();

    public FontDef() {}

    public FontDef( Font font, int id ) {
        this.font = font;
        setID( id );
    }

    public int getTag() {
        return Tag.DEFINEFONT2;
    }

    // CAN BE SEARCHED USING BINARY SEARCH, SINCE ALL CODES ARE IN ASCENDING ORDER !!!
/*    public int getIndex( int ch ) {
        for( int i=0; i<nGlyph; i++ ) {
            if( ch == codeTable[i] ) return i;
        }
        return -1;
    }*/

    public String getFontName() {
        return font.fontName;
    }

    public Font getFont() {
        return font;
    }

    public void addTextBlock( TextBlock tblock ) {
        if( tblock == null ) return;
        textBlocks.addElement(tblock);
    }

    public void setWriteLayout( boolean v ) {
      isWriteLayout = v;
    }

    public boolean isWriteLayout() {
      return this.isWriteLayout;
    }

    /**
     * Parse  DefineFontInfo tag
     */
    public static void parseInfo( Parser p ) {
        // get id
        int fontId = p.getUWord();
        FontDef fontDef = (FontDef) p.getDef(fontId);
        String fontName = p.getString( p.getUByte() );
        int flags = p.getUByte();
        String ext = ((flags&0x04)!=0?"%i":"") + ((flags&0x02)!=0?"%b":"");
        String key = fontName+ext;

        Font font1 = FontCache.getFont( key );
        if( font1 != null ) {
            fontDef.font = font1;
        } else {
            Font font = fontDef.font;
            FontCache.addFont(key, font);
            font.fontName = fontName;
            font.flags =  ((flags&0x04)!=0?Font.ITALIC:0) | ((flags&0x02)!=0?Font.BOLD:0) |
                          ((flags&0x20)!=0?Font.UNICODE:0) | ((flags&0x10)!=0?Font.SHIFT_JIS:0) |
                          ((flags&0x08)!=0?Font.ANSI:0) | ((flags&0x01)!=0?Font.WIDE_CODES:0);
            // get code table
            int nGlyph = font.getNGlyph()-1;
            int[] codeTable = new int[nGlyph];
            if( (font.flags&Font.WIDE_CODES) != 0 ) {
                for( int i=0; i<nGlyph; i++ ) codeTable[i] = p.getUWord();
            } else {
                for( int i=0; i<nGlyph; i++ ) codeTable[i] = p.getUByte();
            }
            font.codeTable = codeTable;
            for( int i=0; i<nGlyph; i++ ) {
                if( codeTable[i] == ' ' ) {
                    font.blankPos = i;
                    break;
                }
            }
        }
    }

    /**
     * Parse External font tag
     */
    public static FontDef parse3( Parser p ) {
        int id = p.getUWord();
        String fontFileName = p.getString();
        Font font = load( fontFileName, p.getFile() );
        if( font != null ) return new FontDef( font, id );
        return null;
    }

    /**
     * Load external font to the file
     */
    public static Font load( String fontFileName, FlashFile file ) {
        FlashFile fontFile;
        try {
            fontFile = file.addExternalFile( fontFileName, true );
        } catch( IVException e ) {
            Log.log(e);
            // load default symbol file and pick first font from it
            fontFile = file.getDefaultSymbolFile();
        }
        if( fontFile != null ) {
            IVVector v = fontFile.getLocalFonts();
            if( v.size() == 0 ) {
                Log.log( "invlExternalFonts", fontFileName );
                return null;
            }
            return (Font) v.elementAt(0);
        }
        return null;
//      return Font.createDummyFont( fontFileName );
    }

    /**
     * Parse  DefineFont tag
     */
    public static FontDef parse( Parser p ) {
        // get id
        int id = p.getUWord();
        Font font = new Font();
        font.flags = Font.ANSI;
        font.fileBuffer = p.getBuf();

        // get offset table and shape table
        int tableOffset = p.getPos();
        int offset = p.getUWord();
        int nGlyph = offset/2;

        int[] glyphOffsets = new int[nGlyph+1]; // +1 because we need last offset
        glyphOffsets[0] = tableOffset+offset;
        for( int i=1; i<nGlyph; i++ ) glyphOffsets[i] = tableOffset+p.getUWord();

        p.skipLastTag();  // skip all shapes
        glyphOffsets[nGlyph] = p.getPos();

        font.glyphOffsets = glyphOffsets;

        // there is no need to cache font, fontinfo will take care of it
        return new FontDef( font, id );
    }

    /**
     * Parse  DefineFont2 tag
     */
    public static FontDef parse2( Parser p ) {
        // get id
        int id = p.getUWord();
        // get flags
        int flags = p.getUWord();
        // get name of the font
        String fontName = p.getString( p.getUByte() );

        // check if this font is in cache
        String ext = ((flags&Font.ITALIC)!=0?"%i":"")+((flags&Font.BOLD)!=0?"%b":"");
        String key = fontName+ext;
        Font font = FontCache.getFont( key );
        if( font != null ) return new FontDef( font, id );

        font = new Font();
        font.flags = flags;
        font.fontName = fontName;

        // get offset table and shape table
        int nGlyph = p.getUWord();
        font.fileBuffer = p.getBuf();
        int tableOffset = p.getPos();
        int[] glyphOffsets = new int[nGlyph+1]; // +1 because we need last offset
        int codeOff;
        if( (flags&Font.WIDE_OFFSETS) != 0 ) {
            for( int i=0; i<nGlyph; i++ ) glyphOffsets[i] = tableOffset+p.getUDWord();
            codeOff = p.getUDWord();
        } else {
            for( int i=0; i<nGlyph; i++ ) glyphOffsets[i] = tableOffset+p.getUWord();
            codeOff = p.getUWord();
        }
        font.glyphOffsets = glyphOffsets;

        // do not parse shapes, delay until we really need them (do we ?)
        p.setPos( tableOffset+codeOff );    // skip shapes
        glyphOffsets[nGlyph] = p.getPos();

        // get code table
        int[] codeTable = new int[nGlyph];
        if( (flags&Font.WIDE_CODES) != 0 ) {
            for( int i=0; i<nGlyph; i++ ) codeTable[i] = p.getUWord();
        } else {
            for( int i=0; i<nGlyph; i++ ) codeTable[i] = p.getUByte();
        }
        font.codeTable = codeTable;
        for( int i=0; i<nGlyph; i++ ) {
            if( codeTable[i] == ' ' ) {
                font.blankPos = i;
                break;
            }
        }

        if( (flags&Font.HAS_LAYOUT) != 0 ) {
            font.ascent = p.getWord();
            font.descent = p.getWord();
            font.leading = p.getWord();

            // get advance table
            int[] advanceTable = new int[nGlyph];
            for( int i=0; i<nGlyph; i++ ) advanceTable[i] = p.getWord();
            font.advanceTable = advanceTable;

            // skip bounds table, we do not need it (do we ?)
            font.boundsOffset = p.getPos();
            for( int i=0; i<nGlyph; i++ ) Rect.skip(p);
            font.boundsLength = p.getPos()-font.boundsOffset;

            // get kerning table
            int nKern = p.getUWord();
            font.kernLeftCodes  = new int[nKern];
            font.kernRightCodes = new int[nKern];
            font.kernAdjustment = new int[nKern];
            if( (flags&Font.WIDE_CODES) != 0 ) {
                for( int i=0; i<nKern; i++ ) {
                    font.kernLeftCodes[i]  = p.getUWord();
                    font.kernRightCodes[i] = p.getUWord();
                    font.kernAdjustment[i] = p.getWord();
                }
            } else {
                for( int i=0; i<nKern; i++ ) {
                    font.kernLeftCodes[i]  = p.getUByte();
                    font.kernRightCodes[i] = p.getUByte();
                    font.kernAdjustment[i] = p.getWord();
                }
            }
        }

        FontCache.addFont( key, font );
        return new FontDef( font, id );
    }

    public void write( FlashOutput fob ) {
        int pos = fob.getPos();
        fob.skip(6);

        fob.writeFontID( font );
        isWriteLayout = isWriteLayout && ((font.flags&Font.HAS_LAYOUT) != 0);
        if( isWriteLayout ) {
            fob.writeWord( font.flags|Font.HAS_LAYOUT );
        } else {
            fob.writeWord( font.flags&~Font.HAS_LAYOUT );
        }
        fob.writeStringL( getFontName() );

        // create codetable from registered text blocks
        int[] codeTable = new int[font.codeTable.length];
        int nGlyph;
        if( isWriteLayout ) {
            nGlyph = codeTable.length;
            System.arraycopy( font.codeTable, 0, codeTable, 0, nGlyph );
        } else {
            nGlyph = 0;
            for( int i=0; i<textBlocks.size(); i++ ) {
                TextBlock tblock = (TextBlock) textBlocks.elementAt(i);
                tblock.layout();
                IVVector trs = tblock.getTextRecords(font);
                if( trs == null || trs.size() == 0 ) continue;
                for( int t=0; t<trs.size(); t++ ) {
                    TextRecord tr = (TextRecord) trs.elementAt(t);
                    L1:
                    for( int c=0; c<tr.getSize(); c++ ) {
                        char ch = tr.getChar(c);
                        if( ch == '\r' || ch == '\n' ) {    // how come we see this chars here ?
                            tr.setIndex(c, 0);      // ???
                            continue;
                        }
                        // CAN BE OPTIMIZED IF CODESIZE IS 8 BYTE BY CREATING AN INDEX TABLE !!!
                        for( int j=0; j<nGlyph; j++ ) {
                            if( codeTable[j] == ch ) {
                                tr.setIndex(c, j);
                                continue L1;
                            }
                        }
                        tr.setIndex(c, nGlyph);
                        codeTable[nGlyph++] = ch;
                    }
                }
            }
        }
        fob.writeWord(nGlyph);
        int offsetTable = fob.getPos();
        int inc = (font.flags&Font.WIDE_OFFSETS)!=0? 4: 2;
        fob.skip( nGlyph*inc );
        int codeOffset = fob.getPos();
        fob.skip( inc );
        for( int i=0, curOff=offsetTable; i<nGlyph; i++, curOff+=inc ) {
            int offset = fob.getPos()-offsetTable;
            int ch = codeTable[i];
            int idx = font.getIndex(ch);
            if( idx == -1 ) {
                idx = font.getIndex(' ');
            }
            int start = font.glyphOffsets[idx];
            int end = font.glyphOffsets[idx+1];
            fob.writeArray( font.fileBuffer, start, end-start );
            if( inc == 2 )
                fob.writeWordAt( offset, curOff );
            else
                fob.writeDWordAt( offset, curOff );
        }
        if( inc == 2 )
            fob.writeWordAt(fob.getPos()-offsetTable, codeOffset);
        else
            fob.writeDWordAt(fob.getPos()-offsetTable, codeOffset);

        for( int i=0; i<nGlyph; i++ ) {
            if( (font.flags&Font.WIDE_CODES) != 0 ) {
                fob.writeWord( codeTable[i] );
            } else {
                fob.writeByte( codeTable[i] );
            }
        }

        if( isWriteLayout ) {
            fob.writeWord( font.ascent );
            fob.writeWord( font.descent );
            fob.writeWord( font.leading );

            // write advance table
            for( int i=0; i<nGlyph; i++ ) fob.writeWord( font.advanceTable[i] );

            // copy bounds table
            fob.writeArray( font.fileBuffer, font.boundsOffset, font.boundsLength );
            //Rect r = new Rect(0,0,1024,1024);
            //for( int i=0; i<nGlyph; i++ ) r.write(fob);

            // get kerning table
            int nKern = font.kernLeftCodes.length;
            fob.writeWord( nKern );
            if( (font.flags&Font.WIDE_CODES) != 0 ) {
                for( int i=0; i<nKern; i++ ) {
                    fob.writeWord( font.kernLeftCodes[i] );
                    fob.writeWord( font.kernRightCodes[i] );
                    fob.writeWord( font.kernAdjustment[i] );
                }
            } else {
                for( int i=0; i<nKern; i++ ) {
                    fob.writeByte( font.kernLeftCodes[i] );
                    fob.writeByte( font.kernRightCodes[i] );
                    fob.writeWord( font.kernAdjustment[i] );
                }
            }
        }

        fob.writeLongTagAt(Tag.DEFINEFONT2, fob.getPos()-pos-6, pos);
    }

    public void printContent( PrintStream out, String indent ) {
        font.printContent(out, indent, getID());
    }

    public boolean isConstant() {
        return true;
    }

    protected FlashItem copyInto( FlashItem item, ScriptCopier copier ) {
        super.copyInto( item, copier );
        ((FontDef)item).font = font;
        // nothing else
        return item;
    }
    public FlashItem getCopy( ScriptCopier copier ) {
        return copyInto( new FontDef(), copier );
    }

}
