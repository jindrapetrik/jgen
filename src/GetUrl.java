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

package com.iv.flash;

import java.io.*;
import java.util.*;
import java.net.*;

/**
 */
public final class GetUrl {

    public static void help() {
        System.err.println( "Get url v1.0" );
        System.err.println( "Copyright (c) Dmitry Skavish, 2000. All rights reserved." );
        System.err.println( "" );
        System.err.println( "Usage: geturl <url> <filename>" );
        System.err.println( "" );
        System.exit(1);
    }

    public static void err( String msg ) {
        System.err.println( msg );
        help();
    }

    public static void main( String[] args ) throws MalformedURLException {

        String surl = args[0];
        String filename = args[1];

        //surl = "http://belfast:8080/loadmovie.swt?sNotes=Bien%20s%FBr%2C%20un%20design%20percutant%20attire%20l%27attention%2E%20Mais%20le%20v%E9ritable%20d%E9fi%2C%20c%27est%20de%20cr%E9er%20un%20tout%20qui%20int%E8gre%20les%20valeurs%2C%20les%20forces%20et%20la%20vision%20de%20votre%20entreprise%2C%20pour%20raconter%20une%20histoire%20vraie%2C%20unique%20:%20la%20v%F4tre%2E%20C%27est%20alors%20que%20vos%20communications%20deviennent%20le%20reflet%20exact%20de%20ce%20que%20vous%20%EAtes%20et%20voulez%20%EAtre%2E";
        try {
            URL url = new URL( surl );
            byte[] buffer = new byte[4096*4];

            OutputStream out = new FileOutputStream( filename );
            URLConnection conn = url.openConnection();
            conn.connect();
            InputStream is = conn.getInputStream();
            int size;
            while( (size=is.read(buffer, 0, buffer.length))>0 ) {
                out.write(buffer, 0, size);
            }
            is.close();
            out.close();

            System.out.println( "url.getRef():"+url.getRef() );
        } catch( Exception e ) {
            err( e.getMessage() );
        }
    }
}
