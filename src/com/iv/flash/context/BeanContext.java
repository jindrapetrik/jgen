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

import java.util.*;

import junit.framework.*;

/**
 * A Context that provides access to a graph of objects (beans and collections) 
 * using XPath syntax.
 *
 * Unlike the other contexts in JGen, this is not easily creatable from a 
 * datasource, and is intended to be used where JGen is embedded in another
 * framework.
 *
 * @author James Taylor
 */

public class BeanContext extends GraphContext 
{
    // The JPathContext provides XPath style access to the graph of objects
    // starting at root.

    private org.apache.commons.jxpath.JXPathContext jxpathContext;

    // This object is the root of the context. Can be a bean, a map, or any
    // other class for which JPath supports introspection.

    private Object root;
    
    /**
     * Creates empty context.
     */
     
    public BeanContext() {}

    /**
     * Creates context from specified hashtable.
     *
     * @param context parent context
     */
     
    public BeanContext( Context context, Object root ) 
    {
        setParent( context );
        this.root = root;
    }

    /**
     * Tries to resolve given string in this context as XPath expression,
     * using JPath. If the XPath expression selects an object, the result
     * of evaluating its 'toString' method is returned, otherwise the path
     * is passed along to the parent context (if defined).
     *
     * @param path XPath/JPath expression
     *
     * @return String representation of result of xpath execution or result 
     *         from the parent or null
     */

    public String getValue( String path ) 
    {
        // Acquire the JPathContext if it is not already available
    
        if ( jxpathContext == null )
        {
            acquireContext();
        }

        // Process the path expression with the context and store the object
        // it selects in 'o'
    
        Object o = jxpathContext.getValue( path );

        // If o is null, that indicates that the path expression did not
        // select an object in the context. This is perfectly acceptable,
        // and we pass the path to the parent context.

        if ( o == null )
        {
            return getValueFromParent( path );
        }

        // If o was not null, we return it's string representation, which is
        // hopefully something meaningfull. But even if it is not the default
        // implementation of Object.toString() should give a value which will
        // allow the user to see that something is wrong with the path or 
        // context.
        
        else
        {
            return o.toString();
        }
    }
    
    /**
     * Tries to resolve given string in this context as XPath expression,
     * using JPath. If the path expression evaluates to a non-empty list,
     * that list is returned. Otherwise the path is passed to the parent
     * context. If there is not parent context, null is returned.
     *
     * @param path XPath/JPath expression
     *
     * @return List of objects selected by path or result 
     *         from the parent or null
     */

    public List getValueList( String path ) 
    {
        // Acquire the JPathContext if it is not already available
    
        if ( jxpathContext == null )
        {
            acquireContext();
        }

        // Process the path expression with the context and store the object
        // it selects in 'o'
    
        List list = jxpathContext.eval( path );

        // If list is empty, that indicates that the path expression did not
        // select any objecta in the context. This is perfectly acceptable,
        // and we pass the path to the parent context.

        if ( list == Collections.EMPTY_LIST || list == null )
        {
            return getValueListFromParent( path );
        }

        // If list was not empty, we return a list of contexts for the objects
        // it contains
        
        else
        {
            // JPath returns a list of the actual objects matched by the path,
            // but for encapsulation reasons we just want to return Contexts,
            // thus we wrap each object in the list in a new JPathContext (with
            // the current context as it's parent, and return that.
        
            ListIterator iter = list.listIterator();
            
            ArrayList contextList = new ArrayList();

            Object o;
            
            while ( iter.hasNext() )
            {
                contextList.add( new BeanContext( this, iter.next() ) );
            }
            
            return contextList;
        }
    }

    /**
     * The specified object becomes the new root of the context graph.
     */

    public void setRoot( Object root ) 
    {
        // When the graph changes, the context must be reacquired, but that
        // can be dealyed until the next call to 'getValue'
    
        resetContext();
    
        this.root = root;
    }

    /**
     * Void the old jxpathContext and require that a new one be acquired. This
     * MUST be called if the graph of object under the context hashtable
     * changes, for jpath to work properly.
     */

    public void resetContext()
    {
        jxpathContext = null;
    }

    /**
     * Create a JPathContext with the root object as its root "node".
     */

    private void acquireContext()
    {
        jxpathContext = 
            org.apache.commons.jxpath.JXPathContext.newContext( root );
    }
}
