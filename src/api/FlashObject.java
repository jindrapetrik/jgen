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

package com.iv.flash.api;

import java.io.PrintStream;
import com.iv.flash.util.*;

/**
 * Class represents objects which can be placed on Flash timeline (usually tags) and generated back
 *
 */
public abstract class FlashObject extends FlashItem {

    private byte isConstant = (byte)0;

    /**
     * Returns tag id of this object (not very useful and usable)
     */
    public abstract int getTag();

    /**
     * Collects all dependencies this objects has (usually all definitions it uses)
     */
    public void collectDeps( DepsCollector dc ) {}

    /**
     * Collects all possible fonts this object uses (if any)
     */
    public void collectFonts( FontsCollector fc ) {}

    /**
     * Generates this object into FlashOutput, but first generates all dependencies
     * Usually you don't want to override this method
     */
    public void generate( FlashOutput fob, DepsCollector dc ) {
        dc.startCollect();
        collectDeps( dc );
        IVVector collected = dc.getCollected();
        for( int i=0; i<collected.size(); i++ ) {
            FlashObject d = (FlashObject) collected.elementAt(i);
            d.generate( fob, dc );
        }
        dc.endCollect();
        write( fob );
    }

    /**
     * Apply given context to this object
     */
    public void apply( Context context ) {}

    /**
     * Returns true if this object is not subject to generator substitutions or commands
     * Override this method if you know the dynamic nature of content of your object and want
     * to avoid unneccesary copying
     */
    protected boolean _isConstant() {
        return false;
    }

    /**
     * Some sort of cache for _isConstant()
     */
    public boolean isConstant() {
        if( isConstant == (byte)0 ) {
            isConstant = _isConstant()? (byte)1: (byte)2;
        }
        return isConstant == (byte)1;
    }

    /**
     * Returns bounds of the objects
     * It's ok to return null (I mean JG will not crash, but results may be strange)
     */
    public Rect getBounds() {
        return null;
    }

    public void printContent( PrintStream out, String indent ) {
        int tag = getTag();
        String name;
        if( tag >= Tag.tagNames.length || tag < 0 ) name = "Unknown";
        else name = Tag.tagNames[tag];
        out.println( indent+"Tag: 0x"+Util.b2h(getTag())+" '"+name+"'" );
    }

    protected FlashItem copyInto( FlashItem item, ScriptCopier copier ) {
        super.copyInto( item, copier );
        ((FlashObject)item).isConstant = isConstant;
        return item;
    }

}

