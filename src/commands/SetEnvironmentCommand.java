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

package com.iv.flash.commands;

import com.iv.flash.parser.*;
import com.iv.flash.api.*;
import com.iv.flash.util.*;
import com.iv.flash.log.*;
import java.io.*;

public class SetEnvironmentCommand extends GenericCommand {

    public SetEnvironmentCommand() {}


    public void doCommand( FlashFile file, Context context, Script parent, int frame ) throws IVException {
        String datasource = getParameter( context, "datasource" );
        if( datasource != null ) {
            String[][] data;
            try {
                UrlDataSource ds = new UrlDataSource(datasource,file);
                data = ds.getData();
            } catch( IOException e ) {
                Log.log( e, "errDataRead", datasource, "SetEnvironment" );
                return;
            }

            if( data.length == 0 ) {
                Log.log( "invalDataSource", datasource, "SetEnvironment" );
                return;
            }

            int j, k;
            for( j=0; j<data[0].length && !data[0][j].equalsIgnoreCase("NAME"); j++ ) ;
            if( j == data[0].length ) {
                Log.log( "colNotFound", "NAME", datasource );
                return;
            }
            for( k=0; k<data[0].length && !data[0][k].equalsIgnoreCase("VALUE"); k++ ) ;
            if( k == data[0].length ) {
                Log.log( "colNotFound", "VALUE", datasource );
                return;
            }

            try {
                for( int i=1; i<data.length; i++ ) {
                    context.setValue( context.apply(data[i][j]), context.apply(data[i][k]) );
                }
            } catch( ArrayIndexOutOfBoundsException e ) {
                Log.log( "invalDataSource", datasource, "SetEnvironment" );
                return;
            }
        }
    }

}
