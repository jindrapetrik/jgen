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

package com.iv.flash.api.video;

import com.iv.flash.api.FlashItem;
import com.iv.flash.api.FlashObject;
import com.iv.flash.parser.DataMarker;
import com.iv.flash.parser.Parser;
import com.iv.flash.util.*;

import java.io.PrintStream;

/**
 * VideoFrame
 *
 * @author Dmitry Skavish
 */
public class VideoFrame extends FlashObject {

    private VideoStream stream;
    private int sequenceNumber;
    private DataMarker packet;

    public VideoFrame() {
    }

    public int getSequenceNumber() {
        return this.sequenceNumber;
    }

    public void setSequenceNumber( int sequenceNumber ) {
        this.sequenceNumber = sequenceNumber;
    }

    public VideoStream getStream() {
        return stream;
    }

    public void setStream( VideoStream stream ) {
        this.stream = stream;
    }

    public DataMarker getPacketData() {
        return this.packet;
    }

    public void setPacketData( DataMarker packet ) {
        this.packet = packet;
    }

    public static VideoFrame parse( Parser p ) {
        VideoFrame v = new VideoFrame();
        v.setStream((VideoStream) p.getDef(p.getUWord()));
        v.setSequenceNumber(p.getUWord());
        v.setPacketData(new DataMarker(p.getBuf(), p.getPos(), p.getTagEndPos()));
        return v;
    }

    public void write( FlashOutput fob ) {
        fob.writeTag(getTag(), packet.length() + 4);
        fob.writeDefID(stream);
        fob.writeWord(sequenceNumber);
        packet.write(fob);
    }

    public void collectDeps( DepsCollector dc ) {
        dc.addDep(stream);
    }

    public int getTag() {
        return Tag.VIDEOFRAME;
    }

    public void printContent( PrintStream out, String indent ) {
        out.println(indent + "VideoFrame: sequenceNumber=" + sequenceNumber);
        packet.printContent(out);
    }

    public boolean isConstant() {
        return true;
    }

    protected FlashItem copyInto( FlashItem item, ScriptCopier copier ) {
        super.copyInto(item, copier);
        ((VideoFrame) item).stream = (VideoStream) copier.copy(stream);
        ((VideoFrame) item).sequenceNumber = sequenceNumber;
        ((VideoFrame) item).packet = packet.getCopy();
        return item;
    }

}


