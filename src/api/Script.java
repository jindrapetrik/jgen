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

import java.io.*;
import com.iv.flash.util.*;
import com.iv.flash.log.*;
import com.iv.flash.parser.*;
import com.iv.flash.commands.*;
import com.iv.flash.api.text.*;
import com.iv.flash.api.image.*;
import com.iv.flash.api.sound.*;
import com.iv.flash.api.shape.*;
import com.iv.flash.api.action.*;
import com.iv.flash.api.button.*;

/**
 * Flash movie clip<br>
 * Consists of timeline, background color and movie level generator commands
 */
public final class Script extends FlashDef {

    private Timeline timeline;
    private boolean isProcessed = false;
    private IVVector gl_commands;
    private IVVector zero_frame;
    private SetBackgroundColor bkgColor;

    public Script() {}

    public Script( int frameNumber ) {
        this( 0, frameNumber );
    }

    public Script( int objID, int frameNumber ) {
        timeline = new Timeline( frameNumber+1 );
        setID( objID );
    }

    public boolean isMain() {
        return getID() == -1;
    }

    public void setMain() {
        setID( -1 );
    }

    public void resetMain() {
        setID( 0 );
    }

    public Timeline getTimeline() {
        return timeline;
    }

    /**
     * Should be used only when this is a main script
     */
    public void generate( FlashOutput fob ) {
        int frameCount = timeline.getFrameCount();
        fob.writeWord( frameCount );

        // collect fonts and make sure there is only one instance of each font
        FontsCollector fc = new FontsCollector();
        collectFonts( fc );

        // write background color first
        if( bkgColor != null ) bkgColor.write( fob );

        // generate timeline in right order (definitions first)
        timeline.generate( fob, new DepsCollector( fc ) );

        Tag.END_TAG.write( fob );
    }

    /**
     * Should be used only when this is NOT a main script
     */
    public void write( FlashOutput fob ) {
        int start = fob.getPos();     // save for length calculating
        fob.skip( 6 );              // 6 - long tag
        fob.writeDefID( this );
        int frameCount = timeline.getFrameCount();
        fob.writeWord( frameCount );

        // write background color first
        if( bkgColor != null ) bkgColor.write( fob );

        // write "zero frame"
        if( zero_frame != null ) zero_frame.write( fob );

        // write timeline
        timeline.write( fob );

        // write end tag
        Tag.END_TAG.write( fob );

        int size = fob.getPos()-start-6;  // 6 - long tag
        fob.writeLongTagAt( Tag.DEFINESPRITE, size, start );
    }

    public void collectDeps( DepsCollector dc ) {
        timeline.collectDeps(dc);
    }

    public void collectFonts( FontsCollector fc ) {
        for( int i=0; i<timeline.getFrameCount(); i++ ) {
            Frame frame = timeline.getFrameAt(i);
            for( int k=0; k<frame.size(); k++ ) {
                FlashObject fo = frame.getFlashObjectAt(k);
                fo.collectFonts( fc );
            }
        }
    }

    public int getTag() {
        return Tag.DEFINESPRITE;
    }

    public void printContent( PrintStream out, String indent ) {
        String id = isMain()? "main": Integer.toString(getID());
        out.println( indent+"Script: id="+id+" frames="+timeline.getFrameCount()+" name='"+getName()+"'" );
        if( zero_frame != null ) zero_frame.printContent( out, indent+"    " );
        timeline.printContent( out, indent+"    " );
        out.println( indent+"End Script("+id+") name='"+getName()+"'" );
    }

    public static Script parse( Parser p, boolean isMain ) throws IVException {
        int objID = -1;
        if( !isMain ) {
            objID = p.getUWord();
        }
        // number of frames
        int frameNum = p.getUWord();
        // create script
        Script sc = new Script( objID, frameNum );

        Timeline tl = sc.getTimeline();
        IVVector tFrame = new IVVector();
        sc.zero_frame = tFrame;
        String frameName = null;

        for(;;) {
            int code = p.getTag();

            // check for tag
            switch( code ) {
                /* Control tags         */
                case Tag.SHOWFRAME: {
                    Frame f = new Frame( tFrame );
                    f.setName( frameName );
                    frameName = null;
                    tl.addFrame( f );
                    tFrame.reset();
                    break;
                }
                case Tag.END:
                    return sc;
                case Tag.PLACEOBJECT:
                    tFrame.addElement( Instance.parse( p ) );
                    break;
                case Tag.PLACEOBJECT2:
                    tFrame.addElement( Instance.parse2( p ) );
                    break;
                case Tag.REMOVEOBJECT:
                    tFrame.addElement( RemoveObject.parse( p ) );
                    break;
                case Tag.REMOVEOBJECT2:
                    tFrame.addElement( RemoveObject.parse2( p ) );
                    break;
                case Tag.SETBKGCOLOR:
                    sc.setBackgroundColor( SetBackgroundColor.parse(p) );
                    break;
                case Tag.STARTSOUND:
                    tFrame.addElement( StartSound.parse(p) );
                    break;
                case Tag.DOACTION:
                    tFrame.addElement( DoAction.parse(p) );
                    break;
                case Tag.TEMPLATECOMMAND: {
                    GenericCommand cmd = GenericCommand.parse(p);
                    if( cmd == null ) break;
                    if( (cmd.getType()&0x08) == 0 ) { // check if it is global command
                        FlashItem item = (FlashItem) tFrame.elementAt( tFrame.size()-1 );
                        if( !(item instanceof Instance) ) {
                            Log.log( "genCmd1", cmd.getCommandName() );
                        }
                        cmd.setInstance( (Instance) item );
                        ((Instance)item).setCommand(cmd);
                    } else {
                        sc.addGlobalCommand( cmd );
                    }
                    break;
                }
                /* Info tags            */
                case Tag.FLASHGENERATOR:
                    p.getFile().setTemplate(true);
                    break;
                case Tag.PROTECT:
                    break;
                case Tag.SERIALNUMBER:
                    break;
                case Tag.FRAMELABEL:
                    frameName = p.getString();
                    break;
                case Tag.GENERATORTEXT: {
                    int id = p.getUWord();
                    Text text = (Text) p.getDef(id);
                    text.parseGenText(p);
                    break;
                }
                case Tag.NAMECHARACTER: {
                    int id = p.getUWord();
                    String name = p.getString();
                    FlashDef def = p.getDef(id);
                    def.setName(name);
                    p.addDefToLibrary( name, def );
                    break;
                }
                /* Streaming sound tags */
                case Tag.SOUNDSTREAMHEAD:
                case Tag.SOUNDSTREAMHEAD2:
                    tFrame.addElement( SoundStreamHead.parse( p ) );
                    break;
                case Tag.SOUNDSTREAMBLOCK:
                    tFrame.addElement( SoundStreamBlock.parse( p ) );
                    break;
                /* Definitions tags     */
                case Tag.DEFINESPRITE:
                    p.addDef( Script.parse( p, false ) );
                    break;
                case Tag.DEFINEMOVIE:
                    p.addDef( QTMovie.parse(p) );
                    break;
                case Tag.DEFINESHAPE:
                case Tag.DEFINESHAPE2:
                case Tag.DEFINESHAPE3:
                    p.addDef( LazyShape.parse( p ) );
                    break;
                case Tag.DEFINEMORPHSHAPE:
                    p.addDef( LazyMorphShape.parse( p ) );
                    break;
                case Tag.DEFINESOUND:
                    p.addDef( LazySound.parse( p ) );
                    break;
                case Tag.DEFINEFONT:
                    p.addDef( FontDef.parse( p ) );
                    break;
                case Tag.DEFINEFONTINFO:
                    FontDef.parseInfo( p );
                    break;
                case Tag.DEFINEFONT2:
                    p.addDef( FontDef.parse2( p ) );
                    break;
                case Tag.EXTERNALFONT: {
                    FlashDef def = FontDef.parse3( p );
                    if( def != null ) p.addDef( def );
                    break;
                }
                case Tag.DEFINETEXT:
                    p.addDef( Text.parse( p, false ) );
                    break;
                case Tag.DEFINETEXT2:
                    p.addDef( Text.parse( p, true ) );
                    break;
                case Tag.DEFINEEDITTEXT:
                    p.addDef( TextField.parse( p ) );
                    break;
                case Tag.DEFINEBUTTON:
                    p.addDef( Button.parse( p ) );
                    break;
                case Tag.DEFINEBUTTON2:
                    p.addDef( Button2.parse2( p ) );
                    break;
                case Tag.DEFINEBUTTONCXFORM:
                    ButtonCXForm.parse(p);  // this guy will add itself to a button, we need to do nothing
                    break;
                case Tag.DEFINEBUTTONSOUND:
                    ButtonSound.parse(p);  // this guy will add itself to a button, we need to do nothing
                    break;
                case Tag.DEFINEBITS:
                case Tag.DEFINEBITSJPEG2:
                case Tag.DEFINEBITSJPEG3:
                    p.addDef( JPEGBitmap.parse(p) );
                    break;
                case Tag.DEFINEBITSLOSSLESS:
                case Tag.DEFINEBITSLOSSLESS2:
                    p.addDef( LLBitmap.parse(p) );
                    break;
                case Tag.JPEGTABLES:
                    JPEGBitmap.parseJPegTables(p);
                    break;
                    /* Flash 5 tags         */
                case Tag.ENABLEDEBUGGER:
                    break;
                case Tag.EXPORTASSETS:
                    tFrame.addElement( ExportAssets.parse(p) );
                    break;
                case Tag.IMPORTASSETS:
                    tFrame.addElement( ImportAssets.parse(p) );
                    break;
                    /* Unknown tags parsed here   */
                default:
                    Log.log( "unknownTag", Util.b2h(code) );
                    tFrame.addElement( p.newUnknownTag() );
                    break;
            }
            p.skipLastTag();
        }
    }

    public SetBackgroundColor getBackgroundColor() {
        return bkgColor;
    }

    public void setBackgroundColor( SetBackgroundColor bkgColor ) {
        this.bkgColor = bkgColor;
    }

    protected void addGlobalCommand( GenericCommand cmd ) {
        if( gl_commands == null ) gl_commands = new IVVector();
        gl_commands.addElement( cmd );
    }

    /**
     * Find script instance by name
     */
    public Instance findInstance( String name ) {
        for( int i=0; i<timeline.getFrameCount(); i++ ) {
            Frame frame = timeline.getFrameAt(i);
            for( int j=0; j<frame.size(); j++ ) {
                FlashObject fo = frame.getFlashObjectAt(j);
                if( !(fo instanceof Instance) ) continue;
                Instance inst = (Instance) fo;
                if( inst.name != null && inst.name.equals( name ) ) return inst;
                if( inst.isScript() ) {
                    inst = inst.getScript().findInstance(name);
                    if( inst != null ) return inst;
                }
            }
        }
        return null;
    }

    /**
     * Process script in the given context
     */
    public void process( FlashFile file, Context context ) throws IVException {

        FakeContext fakeContext = null;
        Context localContext = null;

        // execute global commands (if any)
        if( gl_commands != null ) {
            fakeContext = new FakeContext(context);
            for( int i=0; i<gl_commands.size(); i++ ) {
                GenericCommand cmd = (GenericCommand) gl_commands.elementAt(i);
                try {
                    cmd.doCommand(file, localContext!=null?localContext:fakeContext, this, 0);
                    localContext = fakeContext.getContext();
                } catch( Exception e ) {
                    Log.log( new IVException(e, "errDoCmd", new Object[] {
                                file.getFullName(), this.getName(),
                                "0", cmd.getCommandName() } ));
                }
            }
        }

        if( localContext == null ) {
            localContext = new StandardContext();
        }
        localContext.setParent(context);

        // perform generator commands
        timeline.doCommand( file, localContext, this );

        // process inner scripts
        timeline.process( file, localContext );

        // apply context to the rest
        apply( localContext );
    }

    public boolean isProcessed() {
        return isProcessed;
    }

    public void setProcessed() {
        isProcessed = true;
    }

    public void apply( Context context ) {
        if( isConstant() || isProcessed() ) return;
        timeline.apply(context);
    }

    /**
     * Return true if the movie clip is constant to generator,
     * i.e. after processing by generator the movie clip will remain the same
     *
     * @return true if the movie clip is constant
     */
    public boolean isConstant() {
        return timeline.isConstant();
    }

    protected FlashItem copyInto( FlashItem item, ScriptCopier copier ) {
        super.copyInto( item, copier );
        ((Script)item).zero_frame = zero_frame!=null? zero_frame.getCopy(copier): null;
        ((Script)item).timeline = (Timeline) timeline.getCopy(copier);
        ((Script)item).isProcessed = isProcessed;
        if( gl_commands != null ) {
            IVVector v = new IVVector( gl_commands.size() );
            for( int i=0; i<gl_commands.size(); i++ ) {
                GenericCommand cmd = (GenericCommand) gl_commands.elementAt(i);
                v.addElement( cmd.getCopy(null) );
            }
            ((Script)item).gl_commands = v;
        }
        return item;
    }

    public FlashItem getCopy( ScriptCopier copier ) {
        return copyInto( new Script(), copier );
    }

    /**
     * Copy the movie clip
     *
     * @return copy of the movie clip
     */
    public Script copyScript() {
        return (Script) getCopy( new ScriptCopier() );
    }

    /**
     * Append given clip to the end of the movie clip
     * removing all hanging instances
     *
     * @param sc     movie clip to be appended
     */
    public void appendScript( Script sc ) {
        Timeline scTm = sc.getTimeline();

        Frame lastFrame = newFrame();
        removeAllInstances(lastFrame);
        lastFrame.append( scTm.getFrameAt(0) );

        for( int i=1; i<scTm.getFrameCount(); i++ ) {
            Frame frame = scTm.getFrameAt(i);
            timeline.addFrame(frame);
        }
    }

    /**
     * Traverse the script and for every hanging instance
     * (instance which was not removed) put "removeobject" in the given frame
     *
     * @param lastFrame frame to put "removeobjects" tags to
     */
    public void removeAllInstances( Frame lastFrame ) {
        IVVector layers = new IVVector();
        for( int i=0; i<timeline.getFrameCount(); i++ ) {
            Frame frame = timeline.getFrameAt(i);
            for( int k=0; k<frame.size(); k++ ) {
                FlashObject fo = frame.getFlashObjectAt(k);
                if( fo instanceof Instance ) {
                    Instance inst = (Instance) fo;
                    int layer = inst.depth;
                    layers.setElementAt(inst, layer);
                } else if( fo instanceof RemoveObject ) {
                    RemoveObject ro = (RemoveObject) fo;
                    int layer = ro.depth;
                    layers.setElementAt(null, layer);
                }
            }
        }
        for( int i=0; i<layers.size(); i++ ) {
            Instance inst = (Instance) layers.elementAt(i);
            if( inst == null ) continue;
            RemoveObject ro = new RemoveObject();
            ro.depth = i;
            lastFrame.addFlashObject( ro );
        }
    }

    /**
     * Calculate bounds of the movie clip
     *
     * @return bounds of the movie clip
     */
    public Rect getBounds() {
        Rect rect = new Rect(true);
        IVVector layers = new IVVector();
        for( int i=0; i<timeline.getFrameCount(); i++ ) {
            Frame frame = timeline.getFrameAt(i);
            for( int k=0; k<frame.size(); k++ ) {
                FlashObject fo = frame.getFlashObjectAt(k);
                if( fo instanceof Instance ) {
                    Instance inst = (Instance) fo;
                    int layer = inst.depth;
                    Rect bounds = null;
                    FlashDef def = inst.def;
                    if( def != null ) {
                        bounds = def.getBounds();
                        layers.setElementAt(bounds, layer);
                    } else if( inst.matrix != null ) {
                        bounds = (Rect) layers.elementAt(layer);
                    }
                    if( inst.matrix != null && bounds != null ) {
                        Rect trans = bounds.getTrans();
                        bounds = inst.matrix.transform(bounds);
                        trans = inst.matrix.transform(trans);
                        bounds.addTrans(trans);
                    }
                    rect.add(bounds);
                } else if( fo instanceof RemoveObject ) {
                    RemoveObject ro = (RemoveObject) fo;
                    int layer = ro.depth;
                    layers.setElementAt(null, layer);
                } else {
                    rect.add( fo.getBounds() );
                }
            }
        }
        return rect;
    }

    /**
     * Reserve specified number of layers beginning from given layer
     *
     * @param from   reserve layer beginning from this one (excluded)
     * @param num    number of layers to be reserved
     * @return 'from' layer
     */
    public int reserveLayers( int from, int num ) {
        for( int i=0; i<timeline.getFrameCount(); i++ ) {
            Frame frame = timeline.getFrameAt(i);
            for( int k=0; k<frame.size(); k++ ) {
                FlashObject fo = frame.getFlashObjectAt(k);
                if( fo instanceof Instance ) {
                    Instance inst = (Instance) fo;
                    if( inst.depth >= from ) inst.depth += num;
                    if( inst.clip >= from ) inst.clip += num;
                } else if( fo instanceof RemoveObject ) {
                    RemoveObject ro = (RemoveObject) fo;
                    if( ro.depth >= from ) ro.depth += num;
                }
            }
        }
        return from;
    }

    /**
     * Returns maximum script's depth (layer)
     *
     * @return maximum depth
     */
    public int getMaxDepth() {
        int max = 0;
        for( int i=0; i<timeline.getFrameCount(); i++ ) {
            Frame frame = timeline.getFrameAt(i);
            for( int k=0; k<frame.size(); k++ ) {
                FlashObject fo = frame.getFlashObjectAt(k);
                if( fo instanceof Instance ) {
                    Instance inst = (Instance) fo;
                    if( inst.depth > max ) max = inst.depth;
                }
            }
        }
        return max;
    }

    /**
     * Return number of frames in the movie
     *
     * @return number of frames
     */
    public int getFrameCount() {
        return timeline.getFrameCount();
    }

    /**
     * Return frame at given index
     *
     * @param frame  frame number
     * @return frame at given index
     */
    public Frame getFrameAt( int frame ) {
        return timeline.getFrameAt(frame);
    }

    /**
     * Create new frame and add it to the end of the timeline
     *
     * @return new frame
     */
    public Frame newFrame() {
        return timeline.newFrame();
    }

    /**
     * Return last frame of the script
     *
     * @return last frame
     */
    public Frame getLastFrame() {
        return timeline.getFrameAt( getFrameCount()-1 );
    }
}
