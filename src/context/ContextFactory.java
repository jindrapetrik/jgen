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

package com.iv.flash.context;

import com.iv.flash.api.*;
import com.iv.flash.util.*;
import com.iv.flash.url.*;
import org.w3c.dom.Node;
import java.io.*;
import java.util.*;

/**
 * Factory class for creating various types of context from other objects.
 *
 * @author James Taylor
 */

public abstract class ContextFactory 
{    
    // Standard Contexts
    
    public static Context createContext( String[][] data, int row ) throws IVException
    {
        return createContext( null, data, row );
    }
    
    public static Context createContext( Context parent, String[][] data, int row ) throws IVException 
    {
        StandardContext context = new StandardContext( parent );
        
        setStandardContextData( context, data, row );
        
        return context;
    }
    
    public static Context createContext( String[][] data ) throws IVException
    {
        return createContext( null, data );
    }
    
    public static Context createContext( Context parent, String[][] data ) throws IVException 
    {
        StandardContext context = new StandardContext( parent );
        
        setStandardContextData( context, data );
        
        return context;
    }
    
    // XML Contexts
    
    public static Context createContext( Node n )
    {
        return createContext( null, n );
    }
    
    public static Context createContext( Context parent, Node n )
    {
        return new XMLContext( parent, n );
    }
    
    // Bean Contexts
    
    public static Context createContext( Object o )
    {
        return createContext( null, o );
    }
    
    public static Context createContext( Context parent, Object o )
    {
        return new BeanContext( parent, o );
    }
    
    // From Datsource URL
    
    /**
     * Reads datasource from given url, detects it's type: xml or text (so far)
     * and creates a Context of the corresponding type.<P>
     * Datasources can be specified by url or inline. If url starts
     * with '#' then this is inline datasource which is completely given
     * in the utl string.
     *
     * @param parent will be used as parent for the created context ( null ok )
     * @param surl url or inline datasource
     * @param flashFile current flash file from which this datasource is 
     *                  requested
     * @param useRowStyle if the datasource is tabular, determines whether 
     *                    the row or column datasource style is used.
     * @return a context
     * @exception IVException
     * @exception IOException
     */
    
    public static Context createContext( Context parent, 
                                         String surl, 
                                         FlashFile flashFile, 
                                         boolean useRowStyle ) throws IVException, java.io.IOException
    {
        if( surl == null || surl.length() == 0 ) 
        {
            throw new IOException( "null datasource" );
        }

        Object dsrc = null;

        if( surl.charAt( 0 ) == '#' ) 
        {
            if( surl.charAt(1) == '<' ) 
            {
                // xml datasource
                dsrc = new BufferedUrl( 
                    new FlashBuffer( surl.substring(1).getBytes() ) );
            } 
            else 
            {
                // text datasource
                dsrc = new NativeLineReader(surl);
            }
        } 
        else 
        {
            int idx = surl.indexOf(';');
            
            if( idx == -1 ) 
            {
                dsrc = new BufferedUrl( surl, flashFile );
            } 
            else 
            {
                StringTokenizer st = new StringTokenizer(surl, ";");
                IVVector urls = new IVVector();
                while( st.hasMoreTokens() ) 
                {
                    IVUrl url = IVUrl.newUrl( st.nextToken(), flashFile );
                    urls.addElement(url);
                }
                dsrc = new MultipleUrlsReader( urls );
            }
        }

        if( dsrc instanceof BufferedUrl ) 
        {
            BufferedUrl burl = (BufferedUrl) dsrc;
            
            if( burl.getFlashBuffer().getByteAt(0) != '<' ) 
            {
                dsrc = new InputStreamLineReader(burl.getInputStream());
            }
        }
        
        // Standard ( tabular text ) datasource

        if( dsrc instanceof LineReader ) 
        {
            DataSource ds = new DataSource( (LineReader) dsrc );
            
            StandardContext context = new StandardContext( parent );
            
            if ( useRowStyle )
            {
                setStandardContextData( context, ds.getData(), 1 );
            }
            else
            {
                setStandardContextData( context, ds.getData() );
            }
            
            return context;
        } 
        else 
        {
            try 
            {
                return new XMLContext( parent, 
                                       XMLHelper.getNode( ( IVUrl ) dsrc ) );
            }
            catch ( org.xml.sax.SAXException e ) 
            { 
                throw new IVException( e ); 
            }
        }
    }
    
    /**
     */
    
    private static void setStandardContextData( StandardContext context, 
                                                String[][] data )
        throws IVException
    {
        int j, k;
        
        for ( j = 0; j < data[ 0 ].length && ! data[ 0 ][ j ].equalsIgnoreCase( "NAME" ); j++ );
        
        if( j == data[0].length )
        {
            throw new IVException( "colNotFound", "NAME" );
        }
        
        for( k = 0; k < data[ 0 ].length && ! data[ 0 ][ k ].equalsIgnoreCase( "VALUE" ); k++ );
        
        if( k == data[ 0 ].length )
        {
            throw new IVException( "colNotFound", "VALUE" );
        }
        
        for( int i = 1; i < data.length; i++ )
        {
            context.setValue( context.apply( data[i][j] ), 
                              context.apply( data[i][k] ) );
        }
    }
    
    private static void setStandardContextData( StandardContext context, 
                                                String[][] data,
                                                int row )
        throws IVException
    {
        for ( int i = 0; i < data[ row ].length; i++ )
        {
            context.setValue( context.apply( data[ 0 ][ i ] ), 
                              context.apply( data[ row ][ i ] ) );
        }
    }
}
