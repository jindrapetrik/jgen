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

import com.iv.flash.api.*;
import java.util.*;
import java.lang.reflect.*;


/**
 * Standard executor of context commands
 *
 * @author Dmitry Skavish
 */
public class CommandExecutor {

    protected FlashFile file;

    /**
     * Create executor in environment of given flash file
     *
     * @param file   environment for executor
     */
    public CommandExecutor( FlashFile file ) {
        this.file = file;
    }

    public CommandExecutor() {
    }

    public void setFlashFile( FlashFile file ) {
        this.file = file;
    }

    public FlashFile getFlashFile() {
        return file;
    }

    public String execute( String name, Vector parms ) {
        /*System.out.println( "executor: name='"+name+"'" );
        System.out.println( "executor: parms="+(parms!=null?String.valueOf(parms.size()):"null") );
        if( parms != null ) {
            for( int i=0; i<parms.size(); i++ ) {
                System.out.println( "    parm["+i+"]='"+parms.elementAt(i)+"'" );
            }
        }*/
        try {
            Class c = getClass();
            Method m;
            Object res;
            if( parms == null ) {
                m = c.getMethod( name, null );
                res = m.invoke( this, null);
            } else {
                m = c.getMethod( name, new Class[] { Vector.class } );
                res = m.invoke( this, new Object[] { parms } );
            }
            if( res == null ) return "";
            return res.toString();
        } catch( Exception e ) {
            return "";
        }
    }

    public Date date() {
        return new Date();
    }

    public String version() {
        return "JGenerator Version "+Util.getVersion();
    }

}



