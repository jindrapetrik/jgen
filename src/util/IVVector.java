/*
 * $Id$
 *
 * ===========================================================================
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

package com.iv.flash.util;

import java.util.Enumeration;
import java.io.*;
import com.iv.flash.api.FlashItem;

/**
 * Vector (not synchronized)
 */
public class IVVector implements Cloneable {

    protected Object[] objects;
    protected int top;
    protected static final int INIT_CAPACITY = 20;

    public IVVector() {
        this( INIT_CAPACITY );
    }

    public IVVector( int capacity ) {
        init( capacity );
    }

    public IVVector( IVVector data ) {
        init( data.size()+1, data.size() );
        System.arraycopy(data.objects, 0, objects, 0, top);
    }

    public final void ensureCapacity( int cap ) {
        if( cap >= objects.length ) {
            Object[] newObjs = new Object[cap*2];
            System.arraycopy(objects, 0, newObjs, 0, objects.length);
            objects = newObjs;
        }
    }

    public final void addElement( Object o ) {
        ensureCapacity( top );
        objects[top++] = o;
    }

    public final void setElementAt( Object o, int index ) {
        ensureCapacity( index );
        objects[index] = o;
        if( index >= top ) top = index+1;
    }

    public final Object elementAt( int index ) {
        if( index >= top ) {
            throw new ArrayIndexOutOfBoundsException( index + " >= " + top );
        }
        return objects[index];
    }

    public final Object removeElementAt( int index ) {
        if( index >= top ) {
            throw new ArrayIndexOutOfBoundsException( index + " >= " + top );
        }
        Object o = objects[index];
        --top;
        if( index < top ) {
            System.arraycopy( objects, index+1, objects, index, top-index );
        }
        objects[top] = null;
        return o;
    }

    public final void removeElement( Object o ) {
        removeElementAt( find(o) );
    }

    public final void removeRange( int from, int to ) {
        for( int i=from; i<to; i++ ) {
            removeElementAt( i );
        }
    }

    /**
     * Inserts 'num' emtry cells beginning from 'from' (including)
     */
    public final void insertObjects( int from, int num ) {
        if( from > top ) { // has to be '>'
            throw new ArrayIndexOutOfBoundsException( from + " > " + top );
        }
        ensureCapacity( top+num );
        if( from < top ) {
            System.arraycopy( objects, from, objects, from+num, top-from );
        }
        top += num;
    }

    public final int size() {
        return top;
    }

    public final void reset() {
        top = 0;
    }

    public final void copyInto( Object[] cobjects ) {
        System.arraycopy(objects, 0, cobjects, 0, top);
    }

    public final Enumeration elements() {
        return new Enumeration() {
            private int cur = 0;
            public boolean hasMoreElements() {
                return cur < top;
            }
            public Object nextElement() {
                return objects[cur++];
            }
        };
    }

    protected final int find( Object o ) {
        for( int i=top; --i>=0; ) {
            if( objects[i] == o ) return i;
        }
        return -1;
    }

    protected final void init( int capacity ) {
        init( capacity, 0 );
    }

    protected final void init( int capacity, int top ) {
        this.top = top;
        if( capacity <= 0 ) capacity = 1;
        objects = new Object[capacity];
    }

    public Object clone() {
        IVVector v = new IVVector( top );
        for( int i=0; i<top; i++ ) {
            v.setElementAt( objects[i], i );
        }
        return v;
    }

    public IVVector getCopy( ScriptCopier copier ) {
        IVVector v = new IVVector( top );
        for( int i=0; i<top; i++ ) {
            v.setElementAt( ((FlashItem)objects[i]).getCopy(copier), i );
        }
        return v;
    }

    public void printContent( PrintStream out, String indent ) {
        for( int i=0; i<top; i++ ) {
            ((FlashItem)objects[i]).printContent( out, indent );
        }
    }

    public void write( FlashOutput fob ) {
        for( int i=0; i<top; i++ ) {
            ((FlashItem)objects[i]).write( fob );
        }
    }
}

