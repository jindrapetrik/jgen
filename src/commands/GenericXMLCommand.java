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
import javax.xml.transform.*;

import org.apache.xerces.parsers.DOMParser;
import org.apache.xpath.*;
import org.apache.xpath.objects.*;
import org.apache.xml.utils.*;
import org.w3c.dom.*;
import org.w3c.dom.traversal.*;
import org.xml.sax.SAXException;

public class GenericXMLCommand extends GenericCommand {

    private String datasource;
    private String select;
    
    protected void initParms( Context context ) throws IVException {
        datasource   = getParameter( context, "datasource" );
        select       = getParameter( context, "select" );
    }

    protected XMLContext retrieveXMLContext( Context context ) {
        while( context != null && !(context instanceof XMLContext) ) {
            context = context.getParent();
        }
        return (XMLContext) context;
    }
    
    protected XMLContext getXMLContext( FlashFile file, Context context ) throws IVException {
        if( datasource != null ) {
            Node node = null;
            try {
                XMLDataSource ds = new XMLDataSource(datasource,file);
                node = ds.getNode();
            } catch( Exception e ) {
                throw new IVException( e, "errDataRead", datasource, getCommandName() );
            }
            return new XMLContext(context, node);
        }
        return retrieveXMLContext( context );
    }

    protected NodeList select( XMLContext context ) throws IVException {
        if( select == null ) {
            select = "*";   // get all children
        }
        try {
            return context.selectNodeList( select );
        } catch( TransformerException e ) {
            throw new IVException(e);
        }
    }
    
    protected XPath getXPathParameter( String name, String def ) {
        try {
            String expr = getParameter( name );
            if( expr == null ) expr = def;
            if( expr == null ) return null;
            return XMLHelper.getXPath(expr);
        } catch( Exception e ) {
            Log.log(e);
            try {
                if( def == null ) return null;
                return XMLHelper.getXPath(def);
            } catch( Exception ee ) {
                Log.log(ee);
                return null;
            }
        }
    }
    
    protected String getParameter( XMLContext context, XPath xpath, String def ) {
        try {
            XObject xo = context.eval(xpath);
            return xo.toString();
        } catch( Exception e ) {
            Log.log(e);
            return def;
        }
    }
    
    protected boolean getBoolParameter( XMLContext context, XPath xpath, boolean def ) {
        try {
            XObject xo = context.eval(xpath);
            if( xo.getType() == XObject.CLASS_BOOLEAN ) return xo.bool();
            return def;
        } catch( Exception e ) {
            Log.log(e);
            return def;
        }
    }
    
    protected int getIntParameter( XMLContext context, XPath xpath, int def ) {
        return (int) getDoubleParameter( context, xpath, def );
    }
    
    protected double getDoubleParameter( XMLContext context, XPath xpath, double def ) {
        try {
            XObject xo = context.eval(xpath);
            if( xo.getType() == XObject.CLASS_NUMBER ) return xo.num();
            return def;
        } catch( Exception e ) {
            Log.log(e);
            return def;
        }
    }
}
