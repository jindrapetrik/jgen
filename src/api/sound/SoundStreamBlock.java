package com.iv.flash.api.sound;

import java.io.PrintStream;
import com.iv.flash.parser.*;
import com.iv.flash.util.*;
import com.iv.flash.api.*;

public class SoundStreamBlock extends FlashObject 
{
    public int sampleCount; // MP3StreamSoundData.SampleCount

    public int delaySeek;   // MP3SoundData.DelaySeek
    public DataMarker data; // MP3SoundData.MP3Frames

    public int getTag() 
    {
        return Tag.SOUNDSTREAMBLOCK;
    }

    public static SoundStreamBlock parse( Parser p ) 
    {
        SoundStreamBlock o = new SoundStreamBlock();

        o.sampleCount = p.getUWord();
        
        o.data = new DataMarker( p.getBuf(), p.getPos(), p.getTagEndPos() );       

        return o;
    }

    public void write( FlashOutput fob ) 
    {
        fob.writeTag( getTag(), 2 + 2 + data.length() );

        fob.writeWord( sampleCount );

        fob.writeWord( delaySeek );

        data.write(fob);
    }

    public boolean isConstant() 
    {
        return true;
    }

    protected FlashItem copyInto( FlashItem item, ScriptCopier copier ) 
    {
        super.copyInto( item, copier );
        
        ( (SoundStreamBlock) item ).sampleCount = sampleCount;
        ( (SoundStreamBlock) item ).data = data;

        return item;
    }
    public FlashItem getCopy( ScriptCopier copier ) 
    {
        return copyInto( new SoundStreamBlock(), copier );
    }
}
