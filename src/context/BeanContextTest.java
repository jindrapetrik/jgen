package com.iv.flash.context;

import com.iv.flash.api.*;
import com.iv.flash.log.*;
import java.util.*;
import junit.framework.*;

public class BeanContextTest extends TestCase 
{    
    public BeanContextTest( String testName ) 
    {
        super( testName );
    }
    
    public static void main( String[] args ) 
    {
        junit.textui.TestRunner.run( suite() );
    }
    
    public static Test suite() 
    {
        TestSuite suite = new TestSuite( BeanContextTest.class );
        
        return suite;
    }
    
    public void testObjectAsRoot()
    {
        BeanContext ctx = new BeanContext( null, new Foo() );
            
        assertEquals( "1", ctx.getValue( "intField" ) );
        assertEquals( "foo.stringField", ctx.getValue( "stringField" ) );
        assertEquals( "arrayItemZero", ctx.getValue( "arrayField[1]" ) );
    }
        
    public void testHashMapAsRoot()
    {
        HashMap map = new HashMap();

        map.put( "object", new Foo() );
        
        BeanContext ctx = new BeanContext( null, map );
            
        assertEquals( "1", ctx.getValue( "object/intField" ) );
        assertEquals( "foo.stringField", ctx.getValue( "object/stringField" ) );
        assertEquals( "arrayItemZero", ctx.getValue( "object/arrayField[1]" ) );
    }

    // "Bean" for tests
        
    public static class Foo
    {
        private int intField = 1;
        private String stringField = "foo.stringField";
        private String[] arrayField = { "arrayItemZero", "arrayItemOne", "arrayItemTwo" };

        public int getIntField() { return intField; }
        public String getStringField() { return stringField; }
        public String[] getArrayField() { return arrayField; }
    }
}
