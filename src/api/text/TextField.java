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
import com.iv.flash.api.*;
import java.io.*;

public final class TextField extends FlashDef {

    public static final int HASLAYOUT    = 0x2000;
    public static final int NOSELECT     = 0x1000;
    public static final int BORDER       = 0x0800;
    public static final int HTML         = 0x0200;
    public static final int USEOUTLINES  = 0x0100;
    public static final int HASTEXT      = 0x0080;
    public static final int WORDWRAP     = 0x0040;
    public static final int MULTILINE    = 0x0020;
    public static final int PASSWORD     = 0x0010;
    public static final int READONLY     = 0x0008;
    public static final int HASTEXTCOLOR = 0x0004;
    public static final int HASMAXLENGTH = 0x0002;
    public static final int HASFONT      = 0x0001;

    private Rect bounds;
    private Font font;
    private int height;
    private AlphaColor color;
    private int maxlength;
    private int align;       // 0-left,1-right,2-center,3-justify
    private int leftmargin;
    private int rightmargin;
    private int indent;
    private int leading;
    private String varName;
    private String initText;
    private int flags;

    public TextField()  {}

    public int getTag() {
        return Tag.DEFINEEDITTEXT;
    }

    public static TextField parse( Parser p ) {
        TextField o = new TextField();
        // get id
        o.setID( p.getUWord() );
        // get bounds
        o.bounds = Rect.parse(p);

        // get flags
        int flags = o.flags = p.getUWord();

        if( (flags&HASFONT) != 0 ) {
            o.font = ((FontDef) p.getDef( p.getUWord() )).getFont();
            o.height = p.getUWord();
        }

        if( (flags&HASTEXTCOLOR) != 0 ) {
            o.color = Color.parseRGBA(p);
        }

        if( (flags&HASMAXLENGTH) != 0 ) {
            o.maxlength = p.getUWord();
        }

        if( (flags&HASLAYOUT) != 0 ) {
            o.align = p.getUByte();
            o.leftmargin = p.getUWord();
            o.rightmargin = p.getUWord();
            o.indent = p.getUWord();
            o.leading = p.getUWord();
        }

        o.varName = p.getString();

        if( (flags&HASTEXT) != 0 ) {
            o.initText = p.getString();
        }

        return o;
    }

    public void collectDeps( DepsCollector dc ) {
        if( (flags&HASFONT) != 0 ) {
            dc.addDep( font );
        }
    }

    public void collectFonts( FontsCollector fc ) {
        if( (flags&HASFONT) != 0 ) {
            FontDef fdef = fc.addFont( font, null );
            if( font != null ) fdef.setWriteLayout( true );
        }
    }

    public void write( FlashOutput fob ) {
        // if varName.length + initText.length > 22, then generate long tag
        int l = varName.length() + ((flags&HASTEXT)!=0?initText.length():0);
        int start = fob.getPos();     // save for tag

        if( l > 22 ) {
            fob.skip(6);    // 6 - long tag
        }
        else {
            fob.skip(2);
        }

        fob.writeDefID( this );
        bounds.write(fob);
        //fob.writeWord(flags&~USEOUTLINES);
        fob.writeWord(flags);

        if( (flags&HASFONT) != 0 ) {
            fob.writeFontID( font );
            fob.writeWord(height);
        }

        if( (flags&HASTEXTCOLOR) != 0 ) {
            color.write(fob);
        }

        if( (flags&HASMAXLENGTH) != 0 ) {
            fob.writeWord(maxlength);
        }

        if( (flags&HASLAYOUT) != 0 ) {
            fob.writeByte(align);
            fob.writeWord(leftmargin);
            fob.writeWord(rightmargin);
            fob.writeWord(indent);
            fob.writeWord(leading);
        }

        fob.writeStringZ(varName);

        if( (flags&HASTEXT) != 0 ) {
            fob.writeStringZ(initText);
        }

        if( l > 22 ) {
            int size = fob.getPos()-start-6;  // 6 - long tag
            fob.writeLongTagAt( getTag(), size, start );
        } else {
            int size = fob.getPos()-start-2;  // 2 - short tag
            fob.writeShortTagAt( getTag(), size, start );
        }
    }

    public Rect getBounds() {
        return bounds;
    }

    public void printContent( PrintStream out, String indent ) {
        out.println( indent+"TextField: id="+getID() );
        bounds.printContent(out, indent+"    ");

        if( (flags&HASFONT) != 0 ) {
            out.println( indent+"    font="+font.getFontName()+" height="+height );
        }

        if( (flags&HASTEXTCOLOR) != 0 ) {
            color.printContent(out, indent+"    ");
        }

        if( (flags&HASMAXLENGTH) != 0 ) {
            out.println( indent+"    maxlength="+maxlength );
        }

        if( (flags&HASLAYOUT) != 0 ) {
            out.println( indent+"    align="+align );
            out.println( indent+"    leftmargin="+leftmargin );
            out.println( indent+"    rightmargin="+rightmargin );
            out.println( indent+"    indent="+indent );
            out.println( indent+"    leading="+leading );
        }

        out.println( indent+"    varName='"+varName+"'" );

        if( (flags&HASTEXT) != 0 ) {
            out.println( indent+"    initText='"+initText+"'" );
        }
    }

    public void apply( Context context ) {
        super.apply( context );
        varName = context.apply( varName );
        initText = context.apply( initText );
    }

    protected boolean _isConstant() {
        return !Util.hasVar(varName) && !Util.hasVar(initText);
    }

    protected FlashItem copyInto( FlashItem item, ScriptCopier copier ) {
        super.copyInto( item, copier );
        ((TextField)item).bounds = (Rect) bounds.getCopy(copier);
        ((TextField)item).font = font;
        ((TextField)item).height = height;
        ((TextField)item).color = (AlphaColor) color.getCopy(copier);
        ((TextField)item).maxlength = maxlength;
        ((TextField)item).align = align;
        ((TextField)item).leftmargin = leftmargin;
        ((TextField)item).rightmargin = rightmargin;
        ((TextField)item).indent = indent;
        ((TextField)item).leading = leading;
        ((TextField)item).varName = varName;
        ((TextField)item).initText = initText;
        ((TextField)item).flags = flags;
        return item;
    }

    public FlashItem getCopy( ScriptCopier copier ) {
        return copyInto( new TextField(), copier );
    }

}
