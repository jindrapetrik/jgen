package com.iv.flash.context;

import com.iv.flash.api.*;
import com.iv.flash.log.*;
import com.iv.flash.url.IVUrl;
import com.iv.flash.util.*;
import java.util.*;
import javax.xml.transform.TransformerException;
import org.w3c.dom.*;
import org.w3c.dom.traversal.NodeIterator;
import org.apache.xpath.*;
import org.apache.xpath.objects.XObject;
import junit.framework.*;

public class XMLContextTest extends TestCase 
{    
    String xml;
    Node node;
    
    public void testGetValue() throws IVException, java.io.IOException
    {
        XMLContext ctx = new XMLContext( null, node );
            
        String s = ctx.getValue( "foo" );
        
        assertEquals( "foo contents", ctx.getValue( "root/foo" ) );
        assertEquals( "bar contents", ctx.getValue( "root/bar" ) );
    }
    
    public XMLContextTest(java.lang.String testName) throws Exception 
    {        
        super(testName);
        
        // Need to init JGen
        
        Util.init();
        
        // And load the test document into a node.
        
        node = XMLHelper.getNode( IVUrl.newUrl( 
            Util.installDir + "test_data/XMLContextTest.xml", null ) );
    }
    
    public static void main(java.lang.String[] args) 
    {
        junit.textui.TestRunner.run( suite() );
    }
    
    public static Test suite() 
    {
        TestSuite suite = new TestSuite( XMLContextTest.class );
        
        return suite;
    }
}
