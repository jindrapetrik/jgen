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

/**
 * TO DO: Implement XSL-T/XML support.
 */

package com.iv.flash.fop;

// * * JGenerator Imports
import com.iv.flash.util.*;
import com.iv.flash.log.*;

// * * FOP Imports
import org.apache.fop.apps.*;
import org.apache.fop.messaging.MessageHandler;
import org.apache.fop.viewer.*;

// * * Xerces Imports
import org.xml.sax.*;
import org.apache.xerces.parsers.*;

// * * Java imports
import java.io.*;
import java.net.*;
import java.util.*;

/**
 * This class starts the FOP Rendering process, it
 * can be used both like a Bean and like a command line application.
 *
 * Example of usage:<pre>
 *  SWFStarter starter = new SWFStarter( );
 *
 *  starter.setXSLFOInputSource( new InputSource( "sample.fo" ) );
 *  starter.setOutputStream( new FileOutputStream( "sample.swf" ) );
 *
 *  starter.generate( );
 * </pre>
 *
 * @author  Johan "Spocke" Sörlin
 * @version 1.0b
 */
public class SWFStarter {
    /**
     * Main constructor for the starter.
     */
    public SWFStarter( ) {
        // * * Initialize data
        this.xslFOInput = null;
        this.xmlInput = null;
        this.styleSheetInput = null;
        this.swfOutputStream = null;
        this.quietMode = true;
        this.debugMode = false;
    }

    /**
     * Changes the quiet mode state. If this state is set to true
     * FOP progress output is written to console. System.out.
     * The default state of this flag is set to true in bean mode
     * and false in console mode.
     *
     * @param quiet_mode state of quiet mode
     */
    public void setQuiet( boolean quiet_mode ) {
        this.quietMode = quiet_mode;
    }

    /**
     * Changes the debug mode state. If this state is set to true
     * the SWFRenderer will output debug data to console. System.out.
     * The default state is false.
     *
     * @param debug_mode state of debug mode
     */
    public void setDebug( boolean debug_mode ) {
        this.debugMode = debug_mode;
    }

    /**
     * Changes the XSLFO InputSource, this input source is
     * requierd in order to generate a SWF movie.
     *
     * @param input_source inputsource pointing to the XSLFO file/stream
     */
    public void setXSLFOInputSource( InputSource input_source ) {
        this.xslFOInput = input_source;
    }

    /**
     * Changes the XML InputSource, this input source is
     * NOT requierd in order to generate a SWF movie. This method
     * must be used with the setStyleSheetInputSource method.
     * This XML file will be converted using the StyleSheet (XSLT) to XSL-FO
     * before the FOP process starts.
     *
     * @param input_source inputsource pointing to the XML file/stream
     */
    public void setXMLInputSource( InputSource input_source ) {
        this.xmlInput = input_source;
    }

    /**
     * Changes the XSLT InputSource, this input source is
     * NOT requierd in order to generate a SWF movie. This method
     * must be used with the setXMLInputSource method.
     * This XML file will be converted using the StyleSheet (XSLT) to XSL-FO
     * before the FOP process starts.
     *
     * @param input_source inputsource pointing to the XSLT file/stream
     */
    public void setStyleSheetInputSource( InputSource input_source ) {
        this.styleSheetInput = input_source;
    }

    /**
     * Changes the output stream, this stream is where the output SWF movie
     * will be stored.
     *
     * @param output_stream stream to write finished SWF movie to
     */
    public void setOutputStream( OutputStream output_stream ) {
        this.swfOutputStream = output_stream;
    }

    /**
     * Generates the SWF movie from the passed inputparameters using FOP.
     */
    public void generate( ) throws IVException, IOException, FOPException {
        SWFRenderer     renderer = new SWFRenderer( );
        Driver          driver = new Driver( );
        XMLReader       parser = (XMLReader) new SAXParser( );

        renderer.setDebug( this.debugMode );
        MessageHandler.setQuiet( this.quietMode );

        driver.addElementMapping( "org.apache.fop.fo.StandardElementMapping" );
        driver.addElementMapping( "org.apache.fop.svg.SVGElementMapping" );
        driver.setRenderer( renderer );
        driver.buildFOTree( parser, this.xslFOInput );
        driver.format( );
        driver.render( );
        renderer.generate( this.swfOutputStream );
    }

    /**
     * Console main method, this method is executed when running in console mode.
     *
     * @param args application arguments
     */
    public static void main( String args[] ) {
        SWFStarter      starter = new SWFStarter( );
        String          temp;
        boolean         inputFilePassed = false;

        try {
            Util.init( getInstallDir( ) );
            Log.setLogToConsole( );

            // * * Check num arguments
            if( args.length < 3 )
                printHelp( "Requierd arguments missing." );

            // * * Check for quiet mode
            if( checkParameterByName( args, "-q" ) )
                starter.setQuiet( true );
            else
                starter.setQuiet( false );

            // * * Check for debug mode
            if( checkParameterByName( args, "-d" ) )
                starter.setDebug( true );

            // * * Get XSL-FO parameter
            temp = getParameterByName( args, "-fo" );
            if( temp != null ) {
                starter.setXSLFOInputSource( new InputSource( temp ) );
                inputFilePassed = true;
            }

            // * * Get XML parameter and the extra XSL parameter
            temp = starter.getParameterByName( args, "-xml" );
            if( temp != null ) {
                starter.setXMLInputSource( new InputSource( temp ) );
                inputFilePassed = true;

                temp = getParameterByName( args, "-xsl" );
                if( temp == null )
                    printHelp( "You must specify a xsl-t file using \"-xsl <stylesheet>\" argument." );

                starter.setStyleSheetInputSource( new InputSource( temp ) );
            }

            // * * If no input file, pass error
            if( ! inputFilePassed )
                printHelp( "Input file missing, use argument \"-fo <infile>\" or \"-xml <infile>\"." );

            // * * Get SWF output path
            temp = getParameterByName( args, "-swf" );
            if( temp != null )
                starter.setOutputStream( new FileOutputStream( temp ) );
            else
                printHelp( "Output file missing, use argument \"-swf <outfile>\"." );

            // * * Do the generation
            starter.generate( );
        } catch( Exception e ) {
            printHelp( e.getMessage( ) );
        }
    }


    // * * Private class methods

    /**
     * Returns a parameter value by a parameter name.
     *
     * @param args application arguments
     * @param name name of parameter to get
     * @return parameter value or null if it wasn't found
     */
    private static String getParameterByName( String args[], String name ) {
        for( int i=0; i<args.length; i++ ) {
            if( args[i].equals( name ) ) {
                if( (i+1) < args.length )
                    return args[i+1];
                else
                    return null;
            }
        }

        return null;
    }

    /**
     * Checks the existance of a parameter by a parameter name.
     *
     * @param args application arguments
     * @param name name of parameter to get
     * @return true - it exists, false - it doesn't exist
     */
    private static boolean checkParameterByName( String args[], String name ) {
        for( int i=0; i<args.length; i++ ) {
            if( args[i].equals( name ) )
                    return true;
        }

        return false;
    }

    /**
     * Prints the usage text.
     *
     * @param error_msg Error message to write with usage text
     */
    private static void printHelp( String error_msg ) {
        System.out.println( "USAGE" );
        System.out.println( "" );
//      System.out.println( "SWFStarter [options] [-fo|-xml] infile [-xsl stylesheet] -swf outfile" );
        System.out.println( "SWFStarter [options] -fo infile -swf outfile" );
        System.out.println( "  [OPTIONS]" );
        System.out.println( "   -d          debug mode" );
        System.out.println( "   -q          quiet mode" );
        System.out.println( "" );
        System.out.println( "  [INPUT]" );
        System.out.println( "   -fo  infile       xsl:fo input file" );
//      System.out.println( "   -xml infile       xml input file, must be used together with -xsl" );
//      System.out.println( "   -xsl stylesheet   xslt stylesheet" );
        System.out.println( "" );
        System.out.println( "  [OUTPUT]" );
        System.out.println( "   -swf outfile      input will be rendered as swf format into the outfile" );
        System.out.println( "" );
        System.out.println( "  [Examples]" );
        System.out.println( "   SWFStarter -fo myfile.fo myfile.swf" );
//      System.out.println( "   SWFStarter -xml myfile.xml -xsl mystyle.xsl myfile.swf" );
//      System.out.println( "   SWFStarter -q -xml myfile.xml -xsl mystyle.xsl myfile.swf" );
        System.out.println( "" );
        System.out.println( "ERROR: " + error_msg );
        System.out.println( "" );

        System.exit( -1 );
    }

    /**
     * Returns the JGen install dir
     *
     * @return JGen install dir
     */
    private static String getInstallDir( ) {
        String installDir = System.getProperty( "com.iv.flash.installDir" );

        if( installDir == null )
            installDir = System.getProperty( "iv.flash.installDir" );

        if( installDir == null )
            System.out.println( "Please set property 'com.iv.flash.installDir' to the directory where the JGenerator is installed" );

        return installDir;
    }

    // * * Private class data
    private InputSource     xslFOInput, xmlInput, styleSheetInput;
    private OutputStream    swfOutputStream;
    private boolean         quietMode, debugMode;
}