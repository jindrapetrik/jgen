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

package com.iv.flash.context;

import com.iv.flash.api.*;
import com.iv.flash.log.*;

import com.iv.flash.util.XMLHelper;

import java.util.*;

import javax.xml.transform.TransformerException;

import org.w3c.dom.*;
import org.w3c.dom.traversal.NodeIterator;

import org.apache.xpath.*;
import org.apache.xpath.objects.XObject;

/**
 * XML context.
 * <P>
 * Represents one xml node
 *
 * @author Dmitry Skavish
 * @author James Taylor
 */

public class XMLContext extends GraphContext 
{
    private Node node;
    private XPathContext xpathContext;

    public XMLContext() {}

    /**
     * Creates xml context with specified parent and xml node.
     *
     * @param parent parent context
     * @param node xml node represented by this context
     */
    
    public XMLContext( Context parent, Node node ) 
    {
        setParent( parent );
        this.node = node;
        this.xpathContext = new XPathContext();
    }
    
    /**
     * Evaluates the  specified path ( as XPath ) in this context or nearest 
     * xml parent.
     *
     * @param string containing XPath expression
     * @return string representation of result of xpath execution or empty string
     */
    
    public String getValue( String path )
    {
        // Evaluate the XPath in this context 

        try 
        {
            XObject xo = eval( path );
            
            if( xo != null && ! isUndefined( xo ) ) 
            {
                return XMLHelper.getXObjectData( xo );
            }
        } 
        catch( TransformerException e ) 
        {
            // ignore this exception, it usually means that it is not an
            // xpath, but just a variable
        } 
        catch( Exception e ) 
        {
            Log.log(e);
        }
        
        return getValueFromParent( path );
    }

    /**
     * Evaluates the  specified path ( as XPath ) in this context or nearest 
     * xml parent. If the path evaluates to a nodeset, a list of contexts for
     * the nodes in that nodeset is returned, otherwise null
     *
     * @param string containing XPath expression
     * @returns list of contexts or null
     */
    
    public List getValueList( String path )
    {
        // Evaluate the path into an XObject

        XObject xo;
   
        try
        {
            xo = eval( path );

            // If the path evaluated to a nodeset, fill a list with those nodes

            if ( xo != null && xo.getType() == XObject.CLASS_NODESET )
            {
                ArrayList list = new ArrayList();
            
                NodeIterator iter = xo.nodeset();

                Node n;
            
                while ( ( n = iter.nextNode() ) != null )
                {
                    list.add( new XMLContext( this, n ) );
                }
            
                return list;
            }
    
            // The path either evaluated to nothing ( an unresolvable path ) or an
            // atomic type. Neither of these suit our purposes ( I think ) so for
            // now defer to the parent.
        
            else
            {
                return getValueListFromParent( path );       
            }
        }
        catch ( TransformerException e )
        {
            // As usual, we don't want to bail just because an exception
            // occurs in a single path evaluation, so log and defer to parent.
        
            Log.log( e );

            return getValueListFromParent( path );
        }
    }

    /**
     * Compiles given string into XPath and execute it in this context or its parent.
     *
     * @param expr   supposedly XPath expression
     * @return result of XPath execution
     * @exception TransformerException
     */
    
    private XObject eval( String expr ) throws TransformerException 
    {
        XPath xpath = XMLHelper.getXPath( expr );
        
        return eval( xpath );
    }

    /**
     * Executes specified XPath in this context or nearest xml parent.
     *
     * @param xpath  compiled XPath expression
     * @return result of xpath execution
     * @exception TransformerException
     */
    
    private XObject eval( XPath xpath ) throws TransformerException 
    {
        XObject xo = XMLHelper.evalXPath( xpathContext, node, xpath );

        return isUndefined( xo ) ? null : xo;
    }

    /**
     * Check whether the specified XObject undefined or not.
     *
     * @param xo     XObject, usually results of XPath execution
     * @return true if specified xobject is undefined
     * @exception TransformerException
     */
    
    private boolean isUndefined( XObject xo ) throws TransformerException 
    {
        int type = xo.getType();
        
        return ( type == XObject.CLASS_UNKNOWN ||
                 ( type == XObject.CLASS_NODESET 
                   && XMLHelper.getNodeList( xo ).getLength() == 0 ) );
    }
}
