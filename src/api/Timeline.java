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

import com.iv.flash.util.*;
import java.io.*;
import java.util.*;

/**
 * Class represents flash timeline
 * timeline consists of zero or more frames
 */
public final class Timeline extends IVVector {

    /**
     * Constructs emtry timeline
     */
    public Timeline() {}

    /**
     * Constructs emtry timeline with given potential capacity
     */
    public Timeline( int capacity ) {
        super( capacity );
    }

    public Timeline( IVVector data ) {
        super( data );
    }

    /**
     * Creates new frame, adds it to the end of timeline and returns it
     */
    public Frame newFrame() {
        Frame f = new Frame();
        addFrame(f);
        return f;
    }

    /**
     * Add given frame to the end of timeline
     */
    public void addFrame( Frame o ) {
        addElement( o );
    }

    public Frame removeFrameAt( int index ) {
        return (Frame) removeElementAt( index );
    }

    public void removeFrame( Frame o ) {
        removeElement( o );
    }

    public Frame getFrameAt( int index ) {
        return (Frame) elementAt( index );
    }

    public void setFrameAt( Frame o, int index ) {
        setElementAt( o , index );
    }

    /**
     * Insert 'num' empty frames beginning from 'from' (including)
     */
    public void insertFrames( int from, int num ) {
        insertObjects( from, num );
        for( int i=from; i<from+num; i++ ) {
            setFrameAt( new Frame(), i );
        }
    }

    public Frame insertFrame( int index ) {
        insertFrames( index, 1 );
        return getFrameAt(index);
    }

    /**
     * Returns number of frames in the timeline
     */
    public int getFrameCount() {
        return size();
    }

    // is NOT used in main timeline
    public void write( FlashOutput fob ) {
        for( int i=0; i<top; i++ ) {
            Frame fo = (Frame) objects[i];
            fo.write(fob);
        }
    }

    // used only in main timeline
    public void generate( FlashOutput fob, DepsCollector dc ) {
        for( int i=0; i<top; i++ ) {
            Frame fo = (Frame) objects[i];
            fo.generate( fob, dc );
        }
    }

    public void collectDeps( DepsCollector dc ) {
        for( int i=0; i<top; i++ ) {
            Frame fo = (Frame) objects[i];
            fo.collectDeps(dc);
        }
    }

    public void apply( Context context ) {
        for( int i=0; i<top; i++ ) {
            Frame fo = (Frame) objects[i];
            fo.apply(context);
        }
    }

    public void process( FlashFile file, Context context ) throws IVException {
        for( int i=0; i<top; i++ ) {
            Frame fo = (Frame) objects[i];
            fo.process(file, context);
        }
    }

    public void doCommand( FlashFile file, Context context, Script parent ) throws IVException {
        for( int i=0; i<top; i++ ) {
            Frame fo = (Frame) objects[i];
            fo.doCommand(file, context, parent, i);
        }
    }

    public void addBounds( Rect rect ) {
        for( int i=0; i<top; i++ ) {
            Frame fo = (Frame) objects[i];
            fo.addBounds( rect );
        }
    }

    public boolean isConstant() {
        for( int i=0; i<top; i++ ) {
            Frame fo = (Frame) objects[i];
            if( !fo.isConstant() ) return false;
        }
        return true;
    }

    public void printContent( PrintStream out, String indent ) {
        for( int i=0; i<top; i++ ) {
            Frame fo = (Frame) objects[i];
            out.print( indent+"Frame #"+i );
            if( fo.getName() != null ) out.println( " name='"+fo.getName()+"'" ); else out.println();
            fo.printContent( out, indent );
        }
    }

    public IVVector getCopy( ScriptCopier copier ) {
        Timeline t = new Timeline( size() );
        for( int i=0; i<top; i++ ) {
            Frame fo = (Frame) objects[i];
            t.setElementAt( fo.getCopy(copier), i );
        }
        return t;
    }
}

