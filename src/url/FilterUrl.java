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

package com.iv.flash.url;

import java.lang.reflect.*;
import java.io.*;
import java.util.*;
import java.net.*;
import java.sql.*;
import com.iv.flash.util.*;
import com.iv.flash.api.*;
import com.iv.flash.log.*;
import com.iv.flash.url.filters.*;

/**
 * Implementation of fgfilter:// url
 * <P>
 * Syntax is: fgfilter:///filtername?datasource=url&parm1=value1&....
 *
 * @author Dmitry Skavish
 */
public class FilterUrl extends IVUrl {

    private static Hashtable filters = new Hashtable();

    private Hashtable parms;
    private UrlFilter filter;
    private FlashFile flashFile;

    public FilterUrl( String surl, FlashFile flashFile ) throws IVException {
        this.flashFile = flashFile;
        parms = parseQueryString( surl );
        if( parms == null ) {
            throw new IVException( Resource.INVALURL, surl );
        }
    }

    public String getParameter( String name ) {
        return (String) parms.get( name );
    }

    protected Hashtable parse( String s ) {
        int idx = s.indexOf('?');
        if( idx < 12 ) return null;

        String filterName = s.substring(12, idx);
        try {
            synchronized(getClass()) {
                filter = (UrlFilter) filters.get(filterName);
                if( filter == null ) {
                    Class clazz = Class.forName("com.iv.flash.url.filters."+filterName);
                    Constructor constructor = clazz.getConstructor(null);
                    filter = (UrlFilter) constructor.newInstance(null);
                    filters.put(filterName, filter);
                }
            }
        } catch( Exception e ) {
            Log.log(e);
            return null;
        }
        Hashtable parms = new Hashtable();
        s = s.substring(idx+1);
        StringTokenizer st = new StringTokenizer(s,"&");
        while( st.hasMoreTokens() ) {
            String token = st.nextToken();
            idx = token.indexOf('=');
            if( idx == -1 ) return null;
            parms.put( decode(token.substring(0, idx)), decode(token.substring(idx+1)) );
        }
        return parms;
    }

    public String getName() {
        String name = filter.getClass().getName();
        return name.substring( name.lastIndexOf('.')+1 );
    }

    public boolean hasDataReady() {
        return true;
    }

    public String[][] getData() throws IOException {
        String datasource = getParameter("datasource");
        String[][] data;
        try {
            UrlDataSource ds = new UrlDataSource(datasource,flashFile);
            data = ds.getData();
        } catch( IVException e ) {
            throw new IOException(e.getLocalizedMessage());
        }
        return filter.filter(data, parms);
    }

    public InputStream getInputStream() throws IOException {
        return arrayToStream(getData());
    }

}

