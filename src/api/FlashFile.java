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

package com.iv.flash.api;

import java.io.*;
import java.util.*;
import com.iv.flash.util.*;
import com.iv.flash.url.*;
import com.iv.flash.log.*;
import com.iv.flash.cache.*;
import com.iv.flash.parser.*;
import com.iv.flash.api.text.*;

/**
 * Class represents a Flash file (either template or final movie)
 */
public final class FlashFile {

    private String fileName;
    private String fileDir;

    private int version;
    private Rect frameSize;
    private int frameRate;
    private int fileSize;
    private Script main;
    private int processCount = 0;
    private boolean isTemplate = false;
    private FlashFile defaultSymbolFile;

    // all definitions defined in the file
    private IVMap defsByID = new IVMap();
    
    // all definitions defined and named in the file
    private Hashtable defsByName = new Hashtable();
    
    // all external media loaded from within the file
    private Hashtable externalFiles = new Hashtable();

    public FlashFile() {}
    
    public String getFileName() {
        return fileName;
    }
    public void setFileName( String fileName ) {
        this.fileName = Util.translatePath(fileName);
    }

    public String getFileDir() {
        return fileDir;
    }
    public void setFileDir( String fileDir ) {
        this.fileDir = Util.translatePath(fileDir);
    }

    public String getFullName() {
        return new File( fileDir, fileName ).getAbsolutePath();
    }

    public void setVersion( int version ) {
        this.version = version;
    }

    public void setFrameSize( Rect r ) {
        this.frameSize = r;
    }

    public void setFileSize( int size ) {
        this.fileSize = size;
    }

    public void setFrameRate( int fr ) {
        this.frameRate = fr;
    }

    public void setMainScript( Script main ) {
        this.main = main;
    }

    public int getVersion() {
        return version;
    }

    public Rect getFrameSize() {
        return frameSize;
    }

    public int getFileSize() {
        return fileSize;
    }

    public int getFrameRate() {
        return frameRate;
    }

    public Script getMainScript() {
        return main;
    }

    public void setTemplate( boolean isTemplate ) {
        this.isTemplate = isTemplate;
    }

    /**
     * Returns true if the file is Flash template, otherwise returns false
     * The criteria is not the file extention (.swt), but rather MM Generator special 'template' tag
     */
    public boolean isTemplate() {
        return isTemplate;
    }

    /**
     * Returns definition by ID
     */
    public FlashDef getDef( int id ) {
        return defsByID.get(id);
    }

    /**
     * Add definition by ID
     */
    public void addDef( FlashDef def ) {
        defsByID.add(def);
    }

    /**
     * Add definition by name
     */
    public void addDefToLibrary( String name, FlashDef def ) {
        if( !PropertyManager.varCaseSensitive ) name = name.toUpperCase();
        defsByName.put(name, def);
    }

    /**
     * Finds definition by name in the file and all external files (if any)
     */
    public FlashDef getDefFromLibrary( String name ) {
        if( !PropertyManager.varCaseSensitive ) name = name.toUpperCase();
        FlashDef def = (FlashDef) defsByName.get(name);
        if( def != null ) return def;
        if( externalFiles.size() > 0 ) {
            Enumeration files = externalFiles.elements();
            while( files.hasMoreElements() ) {
                FlashFile file = (FlashFile) files.nextElement();
                def = file.getDefFromLibrary( name );
                if( def != null ) return def;
            }
        }
        return null;
    }

    /**
     * Adds external file to the file (if it is not here yet)
     */
    public synchronized FlashFile addExternalFile( String fileName, boolean cache ) throws IVException {
        try {
            IVUrl url = IVUrl.newUrl(fileName, this);
            fileName = url.getName();
            FlashFile file = getExternalFile( fileName );
            if( file != null ) return file;
            // try to retrive from media cache
            file = (FlashFile) MediaCache.getMedia( fileName );
            if( file == null ) {
                InputStream is = url.getInputStream();
                file = FlashFile.parse(fileName, is);
                MediaCache.addMedia( url, file, file.getFileSize(), cache );
            }
            addExternalFile( fileName, file );
            return file;
        } catch( IOException e ) {
            throw new IVException( e, "errReadingFile", fileName );
        }
    }

    /**
     * Adds external file to the file (if it is not here yet)
     */
/*    public synchronized FlashFile addExternalFile( IVUrl url, FlashBuffer fb, boolean cache ) throws IVException {
        fileName = url.getName();
        FlashFile file = getExternalFile( fileName );
        if( file != null ) return file;
        // try to retrive from media cache
        file = (FlashFile) MediaCache.getMedia( fileName );
        if( file == null ) {
            file = FlashFile.parse(fileName, fb);
            MediaCache.addMedia( url, file, file.getFileSize(), cache );
        }
        addExternalFile( fileName, file );
        return file;
    }*/
    
    public FlashFile getExternalFile( String filename ) {
        return (FlashFile) externalFiles.get( filename );
    }

    public void addExternalFile( String filename, FlashFile file ) {
        externalFiles.put( filename, file );
    }

    public synchronized FlashFile getDefaultSymbolFile() {
        if( defaultSymbolFile != null ) return defaultSymbolFile;
        String fileName = PropertyManager.getProperty("com.iv.flash.defaultSymbolFile","bin/DefaultSymbolFile.swt");
        fileName = Util.getSysFile(fileName).getAbsolutePath();
        try {
            defaultSymbolFile = addExternalFile( fileName, true );
            return defaultSymbolFile;
        } catch( IVException e ) {
            Log.log(e);
            return null;
        }
    }

    public Font getFont( String name ) {
        for( Enumeration e = defsByID.values(); e.hasMoreElements(); ) {
            FlashDef def = (FlashDef) e.nextElement();
            if( def instanceof FontDef ) {
                Font font = ((FontDef)def).getFont();
                if( font.getFontName().equalsIgnoreCase(name) ) return font;
            }
        }
        if( externalFiles.size() > 0 ) {
            Enumeration files = externalFiles.elements();
            while( files.hasMoreElements() ) {
                FlashFile file = (FlashFile) files.nextElement();
                Font font = file.getFont( name );
                if( font != null ) return font;
            }
        }
        return null;
    }
    
    /**
     * Returns all fonts defined within the file
     */
    public IVVector getLocalFonts() {
        IVVector v = new IVVector();
        Enumeration e = definitions();
        while( e.hasMoreElements() ) {
            FlashDef def = (FlashDef) e.nextElement();
            if( def instanceof FontDef ) v.addElement( ((FontDef)def).getFont() );
        }
        return v;
    }

    /**
     * Finds script defined within the file or any external media files
     */
    public Script getScript( String name ) {
        FlashDef def = getDefFromLibrary( name );
        if( def instanceof Script ) return (Script) def;
        return null;
    }

    /**
     * Returns Enumeration of all definitions defined within the file
     */
    public Enumeration definitions() {
        return new Enumeration() {
            private Enumeration e = defsByID.values();
            private int names = 0;
            public boolean hasMoreElements() {
                for(;;) {
                    switch(names) {
                        case 0:
                            if( e.hasMoreElements() ) return true;
                            e = defsByName.elements();
                            names = 1;
                        case 1:
                            if( e.hasMoreElements() ) return true;
                            names = 2;
                        case 2:
                            return false;
                    }
                }
            }
            public Object nextElement() {
                return e.nextElement();
            }
        };
    }

    /**
     * Process file with the given context
     */
    public FlashFile processFile( Context context ) throws IVException {
        if( !isTemplate() ) return this;
        processScript( main, new StandardContext( context ) );
        return this;
    }

    /**
     * Processes the given script with given context as a script from the file
     */
    public Script processScript( Script script, Context context ) throws IVException {
        processCount++;
        if( processCount < 50 ) {
            if( context == null ) context = new StandardContext();
            script.process(this, context);
        } else {
            throw new IVException( "infiniteLoop" );
        }
        processCount--;
        script.setProcessed();
        return script;
    }

    /**
     * Generates file into FlashOutput structure 
     */
    public FlashOutput generate() throws IVException {
        FlashOutput fob = new FlashOutput( getFileSize() );

        // write signature
        fob.writeByte( 'F' );
        fob.writeByte( 'W' );
        fob.writeByte( 'S' );
        // write version
        fob.writeByte( version );
        // skip file size
        fob.skip(4);
        // write file rect
        frameSize.write( fob );
        // write frame rate
        fob.writeWord( frameRate );

        // write main timeline
        main.generate( fob );

        // write file size
        fob.writeDWordAt( fob.getPos(), 4 );

        return fob;
    }

    /**
     * Parses Flash file
     */
    public static FlashFile parse( String fileName, InputStream is ) throws IVException {
        FlashFile file = newFlashFileForParse( fileName );
        
        try {
            Parser parser = new Parser();
            parser.parseStream( is, file );
            return file;
        } catch( IOException e ) {
            throw new IVException( e, "errParseTemplate", file.getFullName() );
        } finally {
            try {
                is.close();
            } catch( Exception ee ) {}
        }
    }

    /**
     * Parses Flash file
     */
    public static FlashFile parse( String fileName, FlashBuffer fb ) throws IVException {
        FlashFile file = newFlashFileForParse( fileName );
        Parser parser = new Parser();
        parser.parseBuffer( fb, file );
        return file;
    }

    public static FlashFile parse( String fileName ) throws IVException, FileNotFoundException {
        File file = new File(fileName);
        String path = file.getAbsolutePath();

        try {
            FileInputStream is = new FileInputStream( file );
            FlashFile flashFile = parse( path, is );
            return flashFile;
        } catch( FileNotFoundException e ) {
            throw e;
        } catch( IOException e ) {
            throw new IVException( e, "errParseTemplate", path );
        }
    }

    public static FlashFile newFlashFile() {
        FlashFile file = new FlashFile();
        file.setVersion( 4 );
        file.setFrameSize( new Rect(0, 0, 540*20, 400*20) );
        file.setFrameRate( 12<<8 );
        file.setFileSize( 100 );    // does not have much sense
        
        return file;
    }

    private static FlashFile newFlashFileForParse( String fileName ) {
        fileName = Util.translatePath(fileName);
        int index = fileName.lastIndexOf( Util.fileSeparator );
        String dir, name;
        if( index >= 0 ) {
            dir = fileName.substring(0, index);
            name = fileName.substring(index+1);
        } else {
            dir = "";
            name = fileName;
        }
        FlashFile flashFile = new FlashFile();
        flashFile.setFileName( name );
        flashFile.setFileDir( dir );
        return flashFile;
    }
    
    /**
     * Copy file
     *
     */
    public synchronized FlashFile copyFile() {
        FlashFile file = new FlashFile();
        file.setFileName( fileName );
        file.setFileDir( fileDir );
        file.setVersion( version );
        file.setFrameSize( (Rect) frameSize.getCopy(null) );
        file.setFrameRate( frameRate );
        file.setFileSize( fileSize );
        file.processCount = processCount;
        file.isTemplate = isTemplate;
      
        // copy main script
        ScriptCopier copier = new ScriptCopier();
        file.main = (Script) main.getCopy( copier );
        
        // copier now contains all copied definitions
        // copy defsByID
        for( Enumeration e = defsByID.values(); e.hasMoreElements(); ) {
            FlashDef def = (FlashDef) e.nextElement();
            FlashDef myDef = copier.get( def );
            if( myDef != null ) file.defsByID.add( myDef );
        }
        
        // copy defsByName
        for( Enumeration e = defsByName.keys(); e.hasMoreElements(); ) {
            Object key = e.nextElement();
            FlashDef def = (FlashDef) defsByName.get( key );
            FlashDef myDef = copier.get( def );
            if( myDef != null ) file.defsByName.put( key, myDef );
        }
        
        // it's enough just to clone external files
        file.externalFiles = (Hashtable) externalFiles.clone();
        
        return file;
    }
    
    public void printContent( PrintStream out ) {
        out.println( "Flash: version="+version+" size="+getFileSize() );
        out.println( "  frame: ("+(frameSize.getXMin()/20)+","+(frameSize.getYMin()/20)+") "+
                     "("+(frameSize.getXMax()/20)+","+(frameSize.getYMax()/20)+")" );
        out.println( "  frameRate="+(frameRate>>8) );
        main.printContent( out, "" );
    }
}

