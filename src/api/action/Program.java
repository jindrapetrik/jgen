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

package com.iv.flash.api.action;

import java.io.PrintStream;
import com.iv.flash.util.*;
import com.iv.flash.parser.*;
import com.iv.flash.api.*;

public final class Program extends FlashObject {

    // properties
    public static final int PROP_X            =  0;
    public static final int PROP_Y            =  1;
    public static final int PROP_XSCALE       =  2;
    public static final int PROP_YSCALE       =  3;
    public static final int PROP_CURRENTFRAME =  4;
    public static final int PROP_TOTALFRAMES  =  5;
    public static final int PROP_ALPHA        =  6;
    public static final int PROP_VISIBLE      =  7;
    public static final int PROP_WIDTH        =  8;
    public static final int PROP_HEIGHT       =  9;
    public static final int PROP_ROTATION     = 10;
    public static final int PROP_TARGET       = 11;
    public static final int PROP_FRAMESLOADED = 12;
    public static final int PROP_NAME         = 13;
    public static final int PROP_DROPTARGET   = 14;
    public static final int PROP_URL          = 15;
    public static final int PROP_HIGHQUALITY  = 16;
    public static final int PROP_FOCUSRECT    = 17;
    public static final int PROP_SOUNDBUFTIME = 18;
    public static final int PROP_QUALITY      = 19;
    public static final int PROP_XMOUSE       = 20;
    public static final int PROP_YMOUSE       = 21;

    private FlashBuffer body;

    public Program() {
        body = new FlashBuffer(50);
    }

    protected Program( FlashBuffer body ) {
        this.body = body;
    }

    public Program( byte[] buf, int start, int end ) {
        int bufLength = end-start;
        byte[] myBuf = new byte[bufLength];
        System.arraycopy(buf, start, myBuf, 0, bufLength);
        body = new FlashBuffer( myBuf, bufLength );
    }

    public int getLength() {
        return body.getSize();
    }

    public int getTag() {
        return -1;
    }

    /* --------------------------------------------------------------------------------
     * Generating stuff
     * -------------------------------------------------------------------------------- */
    static class ForwardRef {
        ForwardRef next;
        int jumpOffset;
        int targetOffset;
        ForwardRef( int jumpOffset, int targetOffset ) {
            this.jumpOffset = jumpOffset;
            this.targetOffset = targetOffset;
        }
    }

    private void addForwardRef( ForwardRef[] forward_refs, ForwardRef fref ) {
        fref.next = forward_refs[0];
        forward_refs[0] = fref;
    }

    // resolve forward references
    private void resolveForwardReferences( ForwardRef[] forward_refs, FlashBuffer fob ) {
        ForwardRef pred = null;
        ForwardRef cur = forward_refs[0];
        int curPos = getPos();
        while( cur != null ) {
            if( cur.targetOffset == curPos ) {
                fob.writeWordAt( fob.getPos()-cur.jumpOffset-2, cur.jumpOffset );
                cur = cur.next;
                if( pred == null ) {
                    forward_refs[0] = cur;
                } else {
                    pred.next = cur;
                }
                continue;
            }
            pred = cur;
            cur = cur.next;
        }
    }

    public void apply( Context context ) {
        int[] new_offs = new int[getLength()];
        FlashBuffer fob = new FlashBuffer(getLength()+10);

        ForwardRef[] forward_refs = new ForwardRef[] { null };
        setPos(0);
    Loop:
        for(;;) {
            int curPos = getPos();
            boolean isFRef = new_offs[curPos] == -1;
            new_offs[curPos] = fob.getPos();
            if( isFRef ) resolveForwardReferences(forward_refs, fob);
            int code = getUByte();
            boolean hasLength = (code&0x80) != 0;
            int length = hasLength? getUWord(): 0;
            fob.writeByte(code);
            int nextPos = getPos()+length;

            switch( code ) {
                case Actions.None:
                    setPos(nextPos);
                    break Loop;
                case Actions.GotoFrame:
                    fob.writeWord(2);
                    fob.writeWord(getUWord());
                    break;
                case Actions.GetURL: {
                    String url = getString();
                    String target = getString();
                    url = context.apply(url);
                    target = context.apply(target);
                    fob.writeWord(url.length()+target.length()+2);  // 2 - length of end zeroes
                    fob.writeStringZ(url);
                    fob.writeStringZ(target);
                    break;
                }
                case Actions.WaitForFrame:
                    fob.writeWord(3);
                    fob.writeWord(getUWord());
                    fob.writeByte(getUByte());
                    break;
                case Actions.SetTarget: {
                    String target = getString();
                    target = context.apply(target);
                    fob.writeWord(target.length()+1);  // 1 - length of end zero
                    fob.writeStringZ(target);
                    break;
                }
                case Actions.GotoLabel: {
                    String label = getString();
                    label = context.apply(label);
                    fob.writeWord(label.length()+1);  // 1 - length of end zero
                    fob.writeStringZ(label);
                    break;
                }
                case Actions.PushData: {
                    // quick check whether we have vars or not
                    int start = getPos();
                    int l = length;
                    while( --l >= 0 ) {
                        if( getUByte() == '{' ) break;
                    }
                    // reset position
                    setPos( start );
                    if( l <= 0 ) { // no vars
                        fob.writeWord(length);
                        body.getTo(fob, length);
                    } else { // probably some vars, let's parse fair
                        FlashBuffer fb = new FlashBuffer( length+5 );
                        while( getPos() < nextPos ) {
                            int type = getUByte();
                            fb.writeByte( type );
                            switch( type ) {
                                case 0:
                                    fb.writeStringZ( context.apply( getString() ) );
                                    break;
                                case 1:
                                    fb.writeDWord( getUDWord() );
                                    break;
                                case 8:
                                    fb.writeByte( getUByte() );
                                    break;
                                case 7:
                                    fb.writeDWord( getUDWord() );
                                    break;
                                default:
                                    // since we don't know what is this it's safer to skip everything
                                    // it has to be investigated further
                                    // after this while loop will break !
                                    body.getTo(fb, nextPos-getPos());
                                    break;
                            }
                        }
                        fob.writeWord( fb.getSize() );
                        fob.writeFOB( fb );
                    }
                    break;
                }
                case Actions.JumpIfTrue:
                case Actions.Jump: {
                    fob.writeWord(2);
                    int offset = getWord();
                    int target_off = getPos()+offset;
                    if( offset <= 0 ) {
                        int new_off = new_offs[target_off] - (fob.getPos()+2);  // has to be negative
                        fob.writeWord(new_off);
                    } else {
                        new_offs[target_off] = -1;  // mark this offset as having forward reference (just for optimization)
                        addForwardRef( forward_refs, new ForwardRef( fob.getPos(), target_off ) );
                        fob.skip(2);
                    }
                    break;
                }
                case Actions.GotoExpression:
                case Actions.GetURL2:
                case Actions.WaitForFrameExpression:
                    fob.writeWord(1);
                    fob.writeByte(getUByte());
                    break;
                case Actions.CallFrame:
                    fob.writeWord(0);
                    break;
                case Actions.ConstantPool: {
                    int num = getUWord();
                    String[] strings = new String[num];
                    int len = 2;
                    for( int i=0; i<num; i++ ) {
                        String c = getString();
                        c = context.apply(c);
                        strings[i] = c;
                        len += c.length()+1;
                    }
                    fob.writeWord(len);
                    fob.writeWord(num);
                    for( int i=0; i<num; i++ ) {
                        fob.writeStringZ(strings[i]);
                    }
                    break;
                }
                case Actions.With: {
                    String with = getString();
                    with = context.apply(with);
                    fob.writeWord(with.length()+1);
                    fob.writeStringZ(with);
                    break;
                }
                // name (STR), parmsNum (WORD), parms (STR*parmsNum), codeSize (WORD)
                // we need to generate correct codesize value
                case Actions.DefineFunction: {
                    fob.writeWord(length);  // ??? about this length, it may be dangerous
                    fob.writeStringZ(getString());
                    int num = getUWord();
                    fob.writeWord(num);
                    for( int i=0; i<num; i++ ) fob.writeStringZ(getString());
                    int codesize = getUWord();
                    int target_off = getPos()+codesize;
                    new_offs[target_off] = -1;  // mark this offset as having forward reference (just for optimization)
                    addForwardRef( forward_refs, new ForwardRef( fob.getPos(), target_off ) );
                    fob.skip(2);
                    break;
                }
                default:
                    if( hasLength ) {
                        fob.writeWord(length);
                        body.getTo(fob, length);
                    }
                    break;
            }
            setPos(nextPos);
        }
        body = fob;
    }

    public final String getString() {
        return body.getString();
    }
    public final int getByte() {
        return body.getByte();
    }
    public final int getUByte() {
        return body.getUByte();
    }
    public final int getWord() {
        return body.getWord();
    }
    public final int getUWord() {
        return body.getUWord();
    }
    public final int getUDWord() {
        return body.getUDWord();
    }
    public final int getPos() { 
        return body.getPos(); 
    }
    public final void setPos( int pos ) {
        body.setPos(pos);
    }

    public void write( FlashOutput fob ) {
        fob.writeFOB( body );
    }

    public void printContent( PrintStream out, String indent ) {
        out.println( indent+"Actions: " );
        setPos(0);
        
        for(;;) {
            int offset = getPos();
            int code = getUByte();
            boolean hasLength = (code&0x80) != 0;
            int length = hasLength? getUWord(): 0;
            int nextPos = getPos()+length;

            out.print( indent+"   "+Util.w2h(offset)+": "+Actions.getActionName(code)+"  " );
            switch( code ) {
                case Actions.None:
                    out.println();
                    setPos(nextPos);
                    return;
                case Actions.GotoFrame:
                    out.println( getUWord() );
                    break;
                case Actions.GetURL:
                    out.println( "url='"+getString()+"' target='"+getString()+"'" );
                    break;
                case Actions.WaitForFrame:
                    out.println( "frame="+getUWord()+" skipcount="+getUByte() );
                    break;
                case Actions.SetTarget:
                    out.println( "target='"+getString()+"'" );
                    break;
                case Actions.GotoLabel:
                    out.println( "label='"+getString()+"'" );
                    break;
                case Actions.PushData: {
                    // INCORRECT parsing, but we don't care much since it's not critical
                    int type = getUByte();
                    if( type == 0 ) {
                        out.println( "value(string)='"+getString()+"'" );
                    } else if( type == 1 ) {
                        out.println( "value(float)='"+getUDWord()+"'" );
                    } else {  // flash5
                        out.println( "values: " );
                        int l = length;
                        for(;;) {
                            l--;
                            if( type == 8 ) {
                                out.println( indent+"          pool_index="+getUByte() );
                                l--;
                            } else if( type == 7 ) {
                                out.println( indent+"          const="+getUDWord() );
                                l-=4;
                            }
                            if( l <= 0 ) break;
                            type = getUByte();
                        }
                    }
                    break;
                }
                case Actions.JumpIfTrue:
                case Actions.Jump: {
                    int off = getWord();
                    out.println( "offset="+off+" (goto "+Util.w2h(getPos()+off)+")" );
                    break;
                }
                case Actions.GotoExpression:
                case Actions.GetURL2:
                case Actions.WaitForFrameExpression:
                    out.println( "byte="+getUByte() );
                    break;
                case Actions.ConstantPool: {
                    int num = getUWord();
                    out.println( "constants="+num );
                    for( int i=0; i<num; i++ ) {
                        out.println( indent+"          constpool["+i+"]='"+getString()+"'" );
                    }
                    break;
                }
                // name (STR), parmsNum (WORD), parms (STR*parmsNum), codeSize (WORD)  /*, code (UI8*codeSize)*/
                case Actions.DefineFunction: {
                    String name = getString();
                    int num = getUWord();
                    out.print( "function "+name+"( " );
                    for( int i=0; i<num; i++ ) {
                        out.print( getString() );
                        if( i != num-1 ) out.print( ", " );
                    }
                    int codesize = getUWord();
                    out.println( " ) codesize="+codesize+" (until "+Util.w2h(getPos()+codesize)+")" );
                    break;
                }
                case Actions.With:
                    out.println( "withblock='"+getString()+"'" );
                    break;
                default:
                    // if( hasLength ) body.getSkip( length );  this will be done after switch
                    out.println();
                    break;
            }
            setPos(nextPos);
        }
    }

    protected boolean _isConstant() {
        int size = getPos();
        setPos(0);

        try {
        for(;;) {
            int code = getUByte();
            boolean hasLength = (code&0x80) != 0;
            int length = hasLength? getUWord(): 0;
            int pos = getPos();

            switch( code ) {
                case Actions.None:
                    return true;
                case Actions.GetURL:
                    if( Util.hasVar(getString()) || Util.hasVar(getString()) ) return false;
                    break;
                case Actions.SetTarget:
                case Actions.GotoLabel:
                    if( Util.hasVar(getString()) ) return false;
                    break;
                case Actions.PushData: {
                    // quick check whether we have vars or not
                    int l = length;
                    while( --l >= 0 ) {
                        if( getUByte() == '{' ) return false;
                    }
/*                    if( getUByte() == 0 ) {
                        if( Util.hasVar(getString()) ) return false;
                    }*/
                    break;
                }
                case Actions.ConstantPool: {
                    int num = getUWord();
                    for( int i=0; i<num; i++ ) {
                        if( Util.hasVar(getString()) ) return false;
                    }
                    break;
                }
                case Actions.With:
                    if( Util.hasVar(getString()) ) return false;
                    break;
            }
            setPos( pos+length );
        }
        } finally {
            setPos( size );
        }
    }

    public FlashItem getCopy( ScriptCopier copier ) {
        return new Program( body.getCopy() );
    }

    /* ------------------------------------------------------------------------- */
    /* API                                                                       */
    /* ------------------------------------------------------------------------- */
    public void none() {
        body.writeByte( Actions.None );
    }
    public void nextFrame() {
        body.writeByte( Actions.NextFrame );
    }
    public void prevFrame() {
        body.writeByte( Actions.PrevFrame );
    }
    public void play() {
        body.writeByte( Actions.Play );
    }
    public void stop() {
        body.writeByte( Actions.Stop );
    }
    public void eval() {
        body.writeByte( Actions.Eval );
    }
    public void getVar() {
        eval();
    }
    public void setVar() {
        body.writeByte( Actions.SetVariable );
    }
    public void toggleQuality() {
        body.writeByte( Actions.ToggleQuality );
    }
    public void stopSounds() {
        body.writeByte( Actions.StopSounds );
    }
    public void add() {
        body.writeByte( Actions.Add );
    }
    public void subtract() {
        body.writeByte( Actions.Subtract );
    }
    public void multiply() {
        body.writeByte( Actions.Multiply );
    }
    public void divide() {
        body.writeByte( Actions.Divide );
    }
    public void equal() {
        body.writeByte( Actions.Equal );
    }
    public void lessThan() {
        body.writeByte( Actions.LessThan );
    }
    public void logicalAnd() {
        body.writeByte( Actions.LogicalAnd );
    }
    public void logicalOr() {
        body.writeByte( Actions.LogicalOr );
    }
    public void logicalNot() {
        body.writeByte( Actions.LogicalNot );
    }
    public void stringEqual() {
        body.writeByte( Actions.StringEqual );
    }
    public void stringLength() {
        body.writeByte( Actions.StringLength );
    }
    public void stringLessThan() {
        body.writeByte( Actions.StringLessThan );
    }
    public void subString() {
        body.writeByte( Actions.SubString );
    }
    public void addString() {
        body.writeByte( Actions.StringConcat );
    }
    public void mbLength() {
        body.writeByte( Actions.MBLength );
    }
    public void mbChr() {
        body.writeByte( Actions.MBChr );
    }
    public void mbOrd() {
        body.writeByte( Actions.MBOrd );
    }
    public void mbSubString() {
        body.writeByte( Actions.MBSubString );
    }
    public void toInt() {
        body.writeByte( Actions.Int );
    }
    public void ord() {
        body.writeByte( Actions.Ord );
    }
    public void chr() {
        body.writeByte( Actions.Chr );
    }
    public void setTarget() {
        body.writeByte( Actions.SetTargetExpression );
    }
    public void getProperty() {
        body.writeByte( Actions.GetProperty );
    }
    public void setProperty() {
        body.writeByte( Actions.SetProperty );
    }
    public void cloneClip() {
        body.writeByte( Actions.DuplicateClip );
    }
    public void removeClip() {
        body.writeByte( Actions.RemoveClip );
    }
    public void startDrag() {
        body.writeByte( Actions.StartDragMovie );
    }
    public void endDrag() {
        body.writeByte( Actions.StopDragMovie );
    }
    public void random() {
        body.writeByte( Actions.Random );
    }
    public void getTimer() {
        body.writeByte( Actions.GetTimer );
    }
    public void gotoFrame( int frame ) {
        body.writeByte( Actions.GotoFrame );
        body.writeWord(2);
        body.writeWord(frame);
    }
    public void getURL( String url, String target ) {
        body.writeByte( Actions.GetURL );
        body.writeWord(url.length()+target.length()+2);  // 2 - length of end zeroes
        body.writeStringZ(url);
        body.writeStringZ(target);
    }
    public void waitForFrame( int frame, int skip ) {
        body.writeByte( Actions.WaitForFrame );
        body.writeWord(3);
        body.writeWord(frame);
        body.writeByte(skip);
    }
    public void setTarget( String target ) {
        body.writeByte( Actions.SetTarget );
        body.writeWord(target.length()+1);  // 1 - length of end zero
        body.writeStringZ(target);
    }
    public void gotoLabel( String label ) {
        body.writeByte( Actions.GotoLabel );
        body.writeWord(label.length()+1);  // 1 - length of end zero
        body.writeStringZ(label);
    }
    public void pop() {
        body.writeByte( Actions.Pop );
    }
    public void push( String data ) {
        body.writeByte( Actions.PushData );
        body.writeWord(data.length()+1+1);
        body.writeByte(0);
        body.writeStringZ(data);
    }
    public void push( int data ) {
        body.writeByte( Actions.PushData );
        body.writeWord(4+1);
        body.writeByte(1);
        body.writeDWord(data);
    }
    public void jump( int offset ) {
        body.writeByte( Actions.Jump );
        body.writeWord(2);
        body.writeWord(offset);
    }
    public void jumpIfTrue( int offset ) {
        body.writeByte( Actions.JumpIfTrue );
        body.writeWord(2);
        body.writeWord(offset);
    }
    public void callFrame() {
        body.writeByte( Actions.CallFrame );
        body.writeWord(0);
    }
    // method: 0 - none, 1 - GET, 2 - POST
    public void getURL_GET() {
        body.writeByte( Actions.GetURL2 );
        body.writeWord(1);
        body.writeByte(1);
    }
    public void getURL_POST() {
        body.writeByte( Actions.GetURL2 );
        body.writeWord(1);
        body.writeByte(2);
    }
    public void gotoFrameAndStop() {
        body.writeByte( Actions.GotoExpression );
        body.writeWord(1);
        body.writeByte(0x00);
    }
    public void gotoFrameAndPlay() {
        body.writeByte( Actions.GotoExpression );
        body.writeWord(1);
        body.writeByte(0x80);
    }
    public void waitForFrameAndSkip( int skip ) {
        body.writeByte( Actions.WaitForFrameExpression );
        body.writeWord(1);
        body.writeByte(skip);
    }

}
