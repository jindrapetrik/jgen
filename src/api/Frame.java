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

package com.iv.flash.api;

import com.iv.flash.util.*;
import com.iv.flash.commands.*;
import com.iv.flash.log.*;
import com.iv.flash.api.shape.*;
import com.iv.flash.api.text.*;
import java.io.*;
import java.util.*;

/**
 * Class represents one movie frame, frame consists of zero or more FlashObjects
 * Frame can have a name
 */
public final class Frame extends IVVector {

    private String name;

    public Frame() {}

    public Frame( int capacity ) {
        super( capacity );
    }

    public Frame( IVVector data ) {
        super( data );
    }

    public String getName() {
        return name;
    }

    public void setName( String name ) {
        this.name = name;
    }

    /**
     * Add instance to the frame (PlaceObject)
     *
     * @param def flash definition instance of which has to be added
     * @param depth layer depth where to place instance
     * @param matrix transformation matrix for instance (optional)
     * @param cxform transformation color for instance (optional)
     * @return added instance
     */
    public Instance addInstance( FlashDef def, int depth, Matrix matrix, CXForm cxform ) {
        Instance inst = new Instance();
        inst.def = def;
        inst.depth = depth;
        inst.matrix = matrix;
        inst.cxform = cxform;
        addFlashObject( inst );
        return inst;
    }

    /**
     * Add instance to the frame (PlaceObject)
     *
     * @param def flash definition instance of which has to be added
     * @param depth layer depth where to place instance
     * @param matrix transformation matrix for instance (optional)
     * @param cxform transformation color for instance (optional)
     * @param name name of the instance
     * @return added instance
     */
    public Instance addInstance( FlashDef def, int depth, Matrix matrix, CXForm cxform, String name ) {
        Instance inst = new Instance();
        inst.def = def;
        inst.depth = depth;
        inst.matrix = matrix;
        inst.cxform = cxform;
        inst.name = name;
        addFlashObject( inst );
        return inst;
    }

    /**
     * Move instance in the given depth layer
     *
     * @param depth layer depth of the existing instance
     * @param matrix transformation matrix for instance (optional)
     * @return added instance
     */
    public Instance addInstance( int depth, Matrix matrix ) {
        Instance inst = new Instance();
        inst.depth = depth;
        inst.matrix = matrix;
        inst.isMove = true;
        addFlashObject( inst );
        return inst;
    }

    /**
     * Add instance into given layer
     *
     * @param depth layer depth
     * @return added instance
     */
    public Instance addInstance( Instance inst, int depth ) {
        inst.depth = depth;
        addFlashObject( inst );
        return inst;
    }

    /**
     * Add remove instance to the frame
     *
     * @param depth layer depth of the existing instance
     * @return RemoveObject tag
     */
    public RemoveObject removeInstance( int depth ) {
        RemoveObject ro = new RemoveObject();
        ro.depth = depth;
        addFlashObject( ro );
        return ro;
    }

    public void addFlashObject( FlashObject o ) {
        addElement( o );
    }

    public void setFlashObjectAt( FlashObject o, int index ) {
        setElementAt( o, index );
    }

    public FlashObject getFlashObjectAt( int index ) {
        return (FlashObject) elementAt( index );
    }

    public FlashObject removeFlashObjectAt( int index ) {
        return (FlashObject) removeElementAt( index );
    }

    public void remove( FlashObject o ) {
        removeElement( o );
    }

    // used only when this frame is NOT from main timeline
    public void write( FlashOutput fob ) {
        // write label if it is here
        if( name != null ) {
            fob.writeTag( Tag.FRAMELABEL, name.length()+1 );
            fob.writeStringZ( name );
        }
        super.write( fob );
        Tag.SHOWFRAME_TAG.write( fob );
    }

    // used only when this frame is from main timeline
    public void generate( FlashOutput fob, DepsCollector dc ) {
        // write label if it is here
        if( name != null ) {
            fob.writeTag( Tag.FRAMELABEL, name.length()+1 );
            fob.writeStringZ( name );
        }
        for( int i=0; i<top; i++ ) {
            FlashObject fo = (FlashObject) objects[i];
            fo.generate( fob, dc );
        }
        Tag.SHOWFRAME_TAG.write( fob );
    }

    public void collectDeps( DepsCollector dc ) {
        for( int i=0; i<top; i++ ) {
            FlashObject fo = (FlashObject) objects[i];
            fo.collectDeps(dc);
        }
    }

    public void apply( Context context ) {
        name = context.apply(name);
        for( int i=0; i<top; i++ ) {
            FlashObject fo = (FlashObject) objects[i];
            fo.apply(context);
        }
    }

    public void process( FlashFile file, Context context ) throws IVException {
        for( int i=0; i<top; i++ ) {
            FlashObject fo = (FlashObject) objects[i];
            if( !(fo instanceof Instance) ) continue;
            Instance instance = (Instance) fo;
            if( instance.isScript() && !instance.isCommand() ) {
                Script script = instance.getScript();
                if( script.isProcessed() ) continue;
                file.processScript(script, context);
            }
        }
    }

    public void doCommand( FlashFile file, Context context, Script parent, int frame ) throws IVException {
        for( int i=0; i<top; i++ ) {
            FlashObject fo = (FlashObject) objects[i];
            if( !(fo instanceof Instance) ) continue;
            Instance instance = (Instance) fo;
            if( instance.isCommand() ) {
                GenericCommand cmd = (GenericCommand) instance.command;
                try {
                    cmd.doCommand( file, context, parent, frame );
                } catch( Exception e ) {
                    Log.log( new IVException(e, "errDoCmd", new Object[] {
                             file.getFullName(), parent.getName(),
                             String.valueOf(frame+1), cmd.getCommandName() } ));

                    // if command failed remove the instance
                    // removeFlashObjectAt( i );
                    // i--;

                    if( PropertyManager.showErrorsInline ) {
                        // create script with gray rectangle and text in place of the placeholder
                        Script script = new Script(1);
                        Frame fr = script.newFrame();
                        Shape shape = new Shape();
                        shape.setLineStyle( new LineStyle(20, AlphaColor.black) );
                        shape.setFillStyle0( FillStyle.newSolid( new AlphaColor( 150, 150, 150, 150 ) ) );
                        Rect r = new Rect(-1024, -1024, 1024, 1024);
                        shape.rectangle(r);
                        shape.setBounds(r);
                        fr.addInstance(shape, 1, new Matrix(), null);

                        FlashFile defFile = file.getDefaultSymbolFile();
                        if( defFile != null ) {
                            Font font = defFile.getFont( "Arial" );
                            if( font != null ) {
                                String msg = cmd.getCommandName()+" : "+e.getMessage();
                                Text text = Text.newText();
                                TextItem item = new TextItem( msg, font, 8*20, AlphaColor.black );
                                text.addTextItem( item );
                                text.setBounds( (Rect) r.getCopy(null) );
                                Matrix m = new Matrix();
                                m.translate(-1024, -1024);
                                fr.addInstance(text, 2, m, null);
                            }
                        }
                        instance.def = script;
                        instance.command = null;
                    } else {
                        // just put empty shape as a definition for the instance
                        instance.def = Shape.getEmptyShape();
                        instance.command = null;
                    }
                }
            }
        }
    }

    public void addBounds( Rect rect ) {
        for( int i=0; i<top; i++ ) {
            FlashObject fo = (FlashObject) objects[i];
            rect.add( fo.getBounds() );
        }
    }

    public void append( Frame f ) {
        for( int i=0; i<f.size(); i++ ) {
            addFlashObject( f.getFlashObjectAt(i) );
        }
    }

    public boolean isConstant() {
        for( int i=0; i<top; i++ ) {
            FlashObject fo = (FlashObject) objects[i];
            if( !fo.isConstant() ) return false;
        }
        return true;
    }

    public IVVector getCopy( ScriptCopier copier ) {
        Frame c = new Frame( size() );
        for( int i=0; i<top; i++ ) {
            FlashObject fo = (FlashObject) objects[i];
            c.setElementAt( fo.getCopy(copier), i );
        }
        c.setName( name );
        return c;
    }
}

