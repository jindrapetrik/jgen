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

package com.iv.flash;

import java.io.*;
import java.util.*;
import java.net.*;

import com.iv.flash.api.*;
import com.iv.flash.parser.*;
import com.iv.flash.util.*;
import com.iv.flash.log.*;

/**
 * Command-line (offline) generator
 */
public final class Generator {

    private String outFileName;
    private String inFileName;

    public void doCommandLine( String[] args ) {

        String dumpFileName = null;

        long startTime = -1;
        Log.setLogToConsole();

        CommandExecutor executor = new OfflineCommandExecutor();
        CommandContext context = new CommandContext( executor );

        // parse options
        int l = args.length-1;
        for( int i=0; i<=l; i++ ) {
            if( args[i].equals("-help") ) {
                help();
            } else if( args[i].equals("-log") ) {
                Log.setLogToFile( true ); // true means commit
            } else if( args[i].equals("-swf") ) {
                if( i == l ) err( "Output file is not specified" );
                outFileName = args[++i];
            } else if( args[i].equals("-dump") ) {
                if( i == l ) err( "Dump file is not specified" );
                dumpFileName = args[++i];
            } else if( args[i].equals("-time") ) {
                startTime = System.currentTimeMillis();
            } else if( args[i].equals("-param") ) {
                if( i+2 > l ) err( "Error declaring parameter" );
                String name = args[++i];
                String value = args[++i];
                if( value.charAt(0) == '"' && value.charAt( value.length()-1 ) == '"' ) {
                    value = value.substring(1, value.length()-1);
                }
                context.setValue(name, Util.processEscapes(value) );
            } else {
                inFileName = args[i];
                if( i != l ) err( "Too many parameters" );
            }
        }

        if( inFileName == null ) err( "Input file is not specified" );
        if( outFileName == null ) {
            if( inFileName.endsWith(".swt") ) {
                outFileName = inFileName.substring(0, inFileName.length()-3)+"swf";
            } else {
                outFileName = inFileName+".swf";
            }
        }

        FlashFile file;
        try {
            file = FlashFile.parse( inFileName );

            executor.setFlashFile(file);

            if( dumpFileName != null ) dump( file, dumpFileName );

            file.processFile(context);

            FlashOutput fob = file.generate();

            BufferedOutputStream bos = new BufferedOutputStream( new FileOutputStream( outFileName ) );
            bos.write( fob.getBuf(), 0, fob.getSize() );
            bos.close();
        } catch( FileNotFoundException e ) {
            Log.log( "fileNotFound", inFileName );
        } catch( IVException e ) {
            Log.log(e);
        } catch( IOException e ) {
            Log.log( e, "errWritingFile", outFileName );
        } catch( RuntimeException e ) {
            Log.log( e, "unknownError" );
        }

        if( startTime != -1 ) {
            System.err.println( "Processing time is: "+(System.currentTimeMillis()-startTime)+"ms" );
        }

    }

    public class OfflineCommandExecutor extends CommandExecutor {

        public String setOutputFile( Vector parms ) {
            String name = (String) parms.elementAt(0);
            outFileName = name;
            return outFileName;
        }

        public String getOutputFile() {
            return outFileName;
        }

        public String getInputFile() {
            return inFileName;
        }
    }

    public static void main( String[] args ) {
        String installDir = System.getProperty("com.iv.flash.installDir");
        if( installDir == null ) installDir = System.getProperty("iv.flash.installDir");
        if( installDir == null ) {
            // figure out install dir from classloader
            String className = Generator.class.getName().replace('.','/');
            ClassLoader classLoader = Generator.class.getClassLoader();
            URL classFileURL = classLoader.getResource(className + ".class");
            String path = classFileURL.getPath();
            if( path.startsWith("file:" ) ) {
                path = path.substring(5);
                int idx = path.lastIndexOf( "/lib/" );
                if( idx != -1 ) {
                    installDir = path.substring(0,idx);
                }
            } else {
                int idx = path.lastIndexOf( "/classes/" );
                if( idx != -1 ) {
                    installDir = path.substring(0,idx);
                }
            }
            if( installDir == null ) {
                Log.err( "Please set property 'com.iv.flash.installDir' to the directory where the JGenerator is installed" );
                System.exit(2);
            }
        }
        Util.init(installDir);

        Generator gen = new Generator();
        gen.doCommandLine(args);

        System.exit(0);
    }

    private static void dump( FlashFile file, String fileName ) throws IOException {
        FileOutputStream fout = new FileOutputStream(fileName);
        PrintStream out = new PrintStream(fout, true);
        file.printContent( out );
        Enumeration defs = file.definitions();
        out.println( "Definitions:" );
        while( defs.hasMoreElements() ) {
            FlashDef def = (FlashDef) defs.nextElement();
            def.printContent( out, "" );
        }
    }

    public static void help() {
        System.err.println( "JGenerator Version "+Util.getVersion() );
        System.err.println( "Copyright (c) Dmitry Skavish, 2000-2001. All rights reserved." );
        System.err.println( "" );
        System.err.println( "Usage: jgenerate [options] <filename.swt>" );
        System.err.println( "" );
        System.err.println( "Options:" );
        System.err.println( "    -help                  displays usage text" );
        System.err.println( "    -log                   log messages to system log file" );
        System.err.println( "    -swf <filename.swf>    output a Flash movie" );
        System.err.println( "    -param <name> <value>  specifies a named parameter" );
        System.err.println( "    -dump <filename>       dump template content into specified file" );
        System.err.println( "    -time                  print processing time" );
        System.err.println( "    -credits               print credits" );
        System.err.println( "" );
        System.exit(1);
    }

    public static void err( String msg ) {
        Log.err( msg );
        help();
    }

}
