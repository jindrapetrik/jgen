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

package com.iv.flash.api;

import java.io.PrintStream;
import com.iv.flash.parser.*;
import com.iv.flash.util.*;
import com.iv.flash.api.action.*;
import com.iv.flash.commands.*;

public class Instance extends FlashObject {

    public static final int HAS_CLIPACTIONS  = 0x80;
    public static final int HAS_CLIP         = 0x40;
    public static final int HAS_NAME         = 0x20;
    public static final int HAS_RATIO        = 0x10;
    public static final int HAS_COLOR_TRANSF = 0x08;
    public static final int HAS_MATRIX       = 0x04;
    public static final int HAS_CHARACTER    = 0x02;
    public static final int MOVE             = 0x01;

    public boolean isMove;
    public Matrix matrix;
    public CXForm cxform;
    public int ratio = -1;
    public int clip = -1;
    public int depth = -1;
    public String name;
    public FlashDef def;
    public ClipActions actions;
    public GenericCommand command;

    public Instance() {}

    public int getTag() {
        return Tag.PLACEOBJECT2;
    }

    public static Instance parse( Parser p ) {
        Instance o = new Instance();
        o.def = p.getDef(p.getUWord());
        o.depth = p.getUWord();
        o.matrix = Matrix.parse(p);
        if( p.getPos() < p.getTagEndPos() ) {
            o.cxform = CXForm.parse(p,false);
        }
        return o;
    }

    public static Instance parse2( Parser p ) {
        Instance o = new Instance();
        int flags = p.getUByte();
        o.depth = p.getUWord();
        if( (flags&HAS_CHARACTER) != 0 ) {
            o.def = p.getDef(p.getUWord());
        }
        if( (flags&HAS_MATRIX) != 0 ) {
            o.matrix = Matrix.parse(p);
        }
        if( (flags&HAS_COLOR_TRANSF) != 0 ) {
            o.cxform = CXForm.parse(p, true);
        }
        if( (flags&HAS_RATIO) != 0 ) {
            o.ratio = p.getUWord();
        }
        if( (flags&HAS_CLIP) != 0 ) {
            o.clip = p.getUWord();
        }
        if( (flags&HAS_NAME) != 0 ) {
            o.name = p.getString();
        }
        if( (flags&HAS_CLIPACTIONS) != 0 ) {
            o.actions = ClipActions.parse(p);
        }
        o.isMove = (flags&MOVE) != 0;
        return o;
    }

    public void collectDeps( DepsCollector dc ) {
        if( def != null ) dc.addDep(def);
    }

    public void collectFonts( FontsCollector fc ) {
        if( def != null ) def.collectFonts( fc );
    }

    public void write( FlashOutput fob ) {
        int tagPos = fob.getPos();
        // quick guess: if name's length more than 8 or there are clip actions, we generate long tag
        boolean longtag = (name != null && name.length() > 8) || actions != null;
        if( longtag ) {
            fob.skip(6);
        } else {
            fob.skip(2);
        }
        int flags = (actions!= null? HAS_CLIPACTIONS : 0) |
                    (def    != null? HAS_CHARACTER   : 0) |
                    (matrix != null? HAS_MATRIX      : 0) |
                    (cxform != null? HAS_COLOR_TRANSF: 0) |
                    (name   != null? HAS_NAME        : 0) |
                    (ratio  != -1  ? HAS_RATIO       : 0) |
                    (clip   != -1  ? HAS_CLIP        : 0) |
                    (isMove        ? MOVE            : 0);
        fob.writeByte(flags);
        fob.writeWord(depth);
        if( def    != null ) fob.writeDefID( def );
        if( matrix != null ) matrix.write(fob);
        if( cxform != null ) cxform.write(fob);
        if( ratio  != -1   ) fob.writeWord(ratio);
        if( clip   != -1   ) fob.writeWord(clip);
        if( name   != null ) fob.writeStringZ(name);
        if( actions!= null ) actions.write(fob);

        if( longtag ) {
            fob.writeLongTagAt( Tag.PLACEOBJECT2, fob.getPos()-tagPos-6, tagPos );
        } else {
            fob.writeShortTagAt( Tag.PLACEOBJECT2, fob.getPos()-tagPos-2, tagPos );
        }
    }

    public void printContent( PrintStream out, String indent ) {
        out.println( indent+"Instance: depth="+depth );
        if( matrix != null ) matrix.printContent(out, indent+"    ");
        if( cxform != null ) cxform.printContent(out, indent+"    ");
        if( def != null ) out.println( indent+"    charID="+def.getID() );
        if( ratio != -1 ) out.println( indent+"    ratio="+ratio );
        if( clip != -1 ) out.println( indent+"    clip="+clip );
        if( name != null ) out.println( indent+"    name="+name );
        if( actions != null ) actions.printContent( out, indent+"    " );
        if( command != null ) command.printContent( out, indent );
    }

    protected boolean _isConstant() {
        if( isCommand() ) return false;
        if( name != null && Util.hasVar(name) ) return false;
        if( actions != null && !actions.isConstant() ) return false;
        if( def != null ) return def.isConstant();
        return true;
    }

    public void apply( Context context ) {
        if( isCommand() ) return;
        super.apply(context);
        name = context.apply(name);
        if( actions != null ) actions.apply(context);
        if( def != null ) def.apply(context);
    }

    public boolean isScript() {
        return def instanceof Script;
    }

    public Script getScript() {
        return (Script) def;
    }

    public Script setScript( Script script ) {
        def = script;
        return script;
    }

    public Script copyScript() {
        def = ((Script)def).copyScript();
        return (Script) def;
    }

    public Rect getBounds() {
        if( def == null ) return null;
        if( matrix == null ) return def.getBounds();
        return matrix.transform( def.getBounds() );
    }

    public boolean isCommand() {
        return command != null;
    }

    public void setCommand( GenericCommand command ) {
        this.command = command;
    }

    public GenericCommand getCommand() {
        return command;
    }

    protected FlashItem copyInto( FlashItem item, ScriptCopier copier ) {
        super.copyInto( item, copier );
        ((Instance)item).matrix = matrix!=null? (Matrix) matrix.getCopy(copier): null;
        ((Instance)item).cxform = cxform!=null? (CXForm) cxform.getCopy(copier): null;
        ((Instance)item).isMove = isMove;
        ((Instance)item).ratio = ratio;
        ((Instance)item).clip = clip;
        ((Instance)item).depth = depth;
        ((Instance)item).name = name;
        ((Instance)item).actions = actions != null? (ClipActions) actions.getCopy( copier ): null;
        ((Instance)item).def = copier.copy(def);
        ((Instance)item).command = command!=null? command.getCopy((Instance)item): null;
        return item;
    }

    public FlashItem getCopy( ScriptCopier copier ) {
        return copyInto( new Instance(), copier );
    }
}
